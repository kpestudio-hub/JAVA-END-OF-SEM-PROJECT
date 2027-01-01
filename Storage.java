import java.sql.SQLException;

/**
 * Creates the application's configured persistent store.
 *
 * This project is configured to use MySQL/MariaDB through MySQL Connector/J.
 * Connection settings can be supplied as environment variables:
 * MOMO_DB_URL, MOMO_DB_USER and MOMO_DB_PASSWORD.
 */
public final class Storage {
    private Storage() {
    }

    public static AccountStore open() {
        try {
            MySQLStore store = new MySQLStore();
            System.out.println("Saving data in: MySQL database");
            return store;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Could not connect to the MoMo MySQL database. " +
                    "Check that XAMPP MySQL/MariaDB is running, that momo_db exists, " +
                    "and that MOMO_DB_URL, MOMO_DB_USER and MOMO_DB_PASSWORD are correct. " +
                    "Database error: " + e.getMessage(), e
            );
        }
    }
}
