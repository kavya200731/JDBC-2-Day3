package jdbc.crud;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

final class JdbcConfig {
    private JdbcConfig() {
    }

    static Connection connect(String database) throws SQLException {
        String user = System.getenv("MYSQL_USER");
        String password = System.getenv("MYSQL_PASSWORD");
        if (user == null || user.isBlank() || password == null) {
            throw new IllegalStateException(
                    "Set the MYSQL_USER and MYSQL_PASSWORD environment variables before running.");
        }

        String host = settingOrDefault("MYSQL_HOST", "localhost");
        String port = settingOrDefault("MYSQL_PORT", "3306");
        String url = "jdbc:mysql://" + host + ":" + port + "/" + database
                + "?serverTimezone=UTC";

        Properties properties = new Properties();
        properties.setProperty("user", user);
        properties.setProperty("password", password);
        return DriverManager.getConnection(url, properties);
    }

    private static String settingOrDefault(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
