import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Central MySQL connection settings.
 * You can override defaults with environment variables:
 * ATM_DB_URL, ATM_DB_USER, ATM_DB_PASSWORD.
 */
public final class DBConnection {
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/atm_db?useSSL=false&serverTimezone=UTC";
    private static final String DEFAULT_USER = "root";

    private DBConnection() { }

    public static Connection getConnection() throws SQLException {
        String url = System.getenv("ATM_DB_URL");
        String user = System.getenv("ATM_DB_USER");
        String password = System.getenv("ATM_DB_PASSWORD");

        if (url == null || url.trim().isEmpty()) url = DEFAULT_URL;
        if (user == null || user.trim().isEmpty()) user = DEFAULT_USER;
        if (password == null) password = "";

        return DriverManager.getConnection(url, user, password);
    }
}
