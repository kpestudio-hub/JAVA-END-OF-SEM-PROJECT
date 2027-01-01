import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/*
 * Database.java
 * -------------
 * The ONE place that knows how to connect to MySQL/MariaDB. Both MySQLStore and
 * TestConnection use it, so the connection settings are never repeated.
 *
 * The defaults suit XAMPP on your own computer. To use different settings, create
 * these environment variables (IntelliJ: Run > Edit Configurations > Environment variables):
 *     MOMO_DB_URL, MOMO_DB_USER, MOMO_DB_PASSWORD
 */
public class Database {

    private static final String URL = setting("MOMO_DB_URL",
            "jdbc:mysql://localhost:3306/momo_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
    private static final String USER = setting("MOMO_DB_USER", "root");
    private static final String PASSWORD = setting("MOMO_DB_PASSWORD", "1234");

    private Database() {
    }

    // Reads an environment variable, or uses the default when it is not set.
    private static String setting(String name, String fallback) {
        String value = System.getenv(name);
        return value == null ? fallback : value;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
