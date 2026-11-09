package lostfound;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {

    private static final String CONFIG_PATH = "config/db.properties";

    // Opens a new connection each time it is called.
    // The caller is responsible for closing it (use try-with-resources).
    public static Connection getConnection() throws SQLException {
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream(CONFIG_PATH)) {
            props.load(in);
        } catch (IOException e) {
            throw new SQLException("Cannot read " + CONFIG_PATH
                    + ". Copy config/db.properties.example to config/db.properties"
                    + " and fill in your password.", e);
        }

        return DriverManager.getConnection(
                props.getProperty("db.url"),
                props.getProperty("db.user"),
                props.getProperty("db.password"));
    }
}