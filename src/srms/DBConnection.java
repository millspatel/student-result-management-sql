package srms;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Reads connection settings from db.properties (kept out of Git)
 * and opens JDBC connections.
 */
public final class DBConnection {

    private static final String CONFIG_FILE = "db.properties";
    private static final Properties PROPS = load();

    private DBConnection() {
    }

    private static Properties load() {
        Properties props = new Properties();
        try (InputStream in = new FileInputStream(CONFIG_FILE)) {
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Could not read " + CONFIG_FILE + ". Copy db.properties.example to db.properties and fill it in.", e);
        }
        return props;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                PROPS.getProperty("db.url"),
                PROPS.getProperty("db.user"),
                PROPS.getProperty("db.password"));
    }
}
