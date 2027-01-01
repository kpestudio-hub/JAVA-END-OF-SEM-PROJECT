import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * MySQL/MariaDB implementation of AccountStore.
 *
 * The database stores:
 *  - one row per wallet in momo_accounts;
 *  - each account's visible history lines in momo_history.
 *
 * The existing MoMoService calls save(sender, receiver) for transfers.
 * This class saves both account balances and both histories in one SQL
 * transaction so a partial transfer is not committed.
 */
public class MySQLStore implements AccountStore {

    public MySQLStore() throws SQLException {
        initializeSchema();
    }

    // All connection settings live in Database.java.
    private Connection connect() throws SQLException {
        return Database.getConnection();
    }

    private void initializeSchema() throws SQLException {
        String accountsSql = """
                CREATE TABLE IF NOT EXISTS momo_accounts (
                    phone VARCHAR(20) PRIMARY KEY,
                    full_name VARCHAR(100) NOT NULL,
                    pin_hash CHAR(64) NOT NULL,
                    balance DECIMAL(14,2) NOT NULL DEFAULT 0.00,
                    failed_attempts INT NOT NULL DEFAULT 0,
                    is_locked BOOLEAN NOT NULL DEFAULT FALSE,
                    role VARCHAR(10) NOT NULL DEFAULT 'CUSTOMER',
                    commission DECIMAL(14,2) NOT NULL DEFAULT 0.00,
                    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                        ON UPDATE CURRENT_TIMESTAMP
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                """;

        String historySql = """
                CREATE TABLE IF NOT EXISTS momo_history (
                    history_id BIGINT PRIMARY KEY AUTO_INCREMENT,
                    account_phone VARCHAR(20) NOT NULL,
                    record_text VARCHAR(500) NOT NULL,
                    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    CONSTRAINT fk_momo_history_account
                        FOREIGN KEY (account_phone)
                        REFERENCES momo_accounts(phone)
                        ON DELETE CASCADE,
                    INDEX idx_momo_history_account (account_phone, history_id)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                """;

        try (Connection connection = connect();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(accountsSql);
            statement.executeUpdate(historySql);

            // A database made by an older version has no role/commission columns yet.
            // Add them, so existing accounts keep working (they all become CUSTOMERS).
            if (!columnExists(connection, "momo_accounts", "role")) {
                statement.executeUpdate(
                        "ALTER TABLE momo_accounts ADD COLUMN role VARCHAR(10) NOT NULL DEFAULT 'CUSTOMER'");
            }
            if (!columnExists(connection, "momo_accounts", "commission")) {
                statement.executeUpdate(
                        "ALTER TABLE momo_accounts ADD COLUMN commission DECIMAL(14,2) NOT NULL DEFAULT 0.00");
            }
        }
    }

    // Asks the database whether a column already exists in a table.
    private boolean columnExists(Connection connection, String table, String column) throws SQLException {
        try (ResultSet columns = connection.getMetaData()
                .getColumns(connection.getCatalog(), null, table, column)) {
            return columns.next();
        }
    }

    @Override
    public List<Account> loadAll() {
        List<Account> accounts = new ArrayList<>();

        String sql = """
                SELECT phone, full_name, pin_hash, balance,
                       failed_attempts, is_locked, role, commission
                FROM momo_accounts
                ORDER BY created_at, phone
                """;

        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {

            while (rows.next()) {
                String phone = rows.getString("phone");
                ArrayList<String> history = loadHistory(connection, phone);

                // Account.restore builds a plain Account, an AgentAccount or an AdminAccount
                // depending on the saved role.
                Account account = Account.restore(
                        rows.getString("role"),
                        rows.getString("full_name"),
                        phone,
                        rows.getString("pin_hash"),
                        rows.getBigDecimal("balance").doubleValue(),
                        rows.getInt("failed_attempts"),
                        rows.getBoolean("is_locked"),
                        history,
                        rows.getBigDecimal("commission").doubleValue()
                );
                accounts.add(account);
            }

            return accounts;
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load MoMo accounts: " + e.getMessage(), e);
        }
    }

    private ArrayList<String> loadHistory(Connection connection, String phone)
            throws SQLException {
        ArrayList<String> history = new ArrayList<>();

        String sql = """
                SELECT record_text
                FROM momo_history
                WHERE account_phone = ?
                ORDER BY history_id
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, phone);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    history.add(rows.getString("record_text"));
                }
            }
        }
        return history;
    }

    @Override
    public void save(Account... accounts) {
        if (accounts == null || accounts.length == 0) {
            return;
        }

        String upsertAccount = """
                INSERT INTO momo_accounts
                    (phone, full_name, pin_hash, balance, failed_attempts, is_locked, role, commission)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    full_name = VALUES(full_name),
                    pin_hash = VALUES(pin_hash),
                    balance = VALUES(balance),
                    failed_attempts = VALUES(failed_attempts),
                    is_locked = VALUES(is_locked),
                    role = VALUES(role),
                    commission = VALUES(commission)
                """;

        String deleteHistory = "DELETE FROM momo_history WHERE account_phone = ?";
        String insertHistory = """
                INSERT INTO momo_history (account_phone, record_text)
                VALUES (?, ?)
                """;

        try (Connection connection = connect()) {
            connection.setAutoCommit(false);

            try (PreparedStatement accountStatement =
                         connection.prepareStatement(upsertAccount);
                 PreparedStatement deleteStatement =
                         connection.prepareStatement(deleteHistory);
                 PreparedStatement historyStatement =
                         connection.prepareStatement(insertHistory)) {

                for (Account account : accounts) {
                    accountStatement.setString(1, account.getPhone());
                    accountStatement.setString(2, account.getName());
                    accountStatement.setString(3, account.getPinHash());
                    accountStatement.setBigDecimal(4, BigDecimal.valueOf(account.getBalance()));
                    accountStatement.setInt(5, account.getFailedAttempts());
                    accountStatement.setBoolean(6, account.isLocked());
                    accountStatement.setString(7, account.getRole());
                    accountStatement.setBigDecimal(8, BigDecimal.valueOf(account.getCommission()));
                    accountStatement.executeUpdate();

                    // The current Account model stores history as a list of text
                    // records. Replace that account's rows to keep it in sync.
                    deleteStatement.setString(1, account.getPhone());
                    deleteStatement.executeUpdate();

                    for (String record : account.getHistory()) {
                        historyStatement.setString(1, account.getPhone());
                        historyStatement.setString(2, record);
                        historyStatement.addBatch();
                    }
                }

                historyStatement.executeBatch();
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not save MoMo data: " + e.getMessage(), e);
        }
    }
}
