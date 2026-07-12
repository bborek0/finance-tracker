package config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnectionManager {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseConnectionManager.class);
    private static final Properties prop = new Properties();
    private static Connection dbConnection;

    static {
        try (InputStream inputStream = DatabaseConnectionManager.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (inputStream == null) {
                throw new RuntimeException("Error. Config file not found.");
            }
            prop.load(inputStream);
        }
        catch (IOException e) {
            throw new RuntimeException("Error. Failed to load config for database");
        }
        try {
            dbConnection = connect();
            logger.info("Succesfully connected to database.");
        } catch (SQLException e) {
            throw new RuntimeException("Error. Failed to connect to database.", e);
        }
    }

    private static Connection connect() throws SQLException {
        return DriverManager.getConnection(
                prop.getProperty("db.url"),
                prop.getProperty("db.login"),
                prop.getProperty("db.password")
        );
    }

    public static synchronized Connection getConnection() throws SQLException {
        if (dbConnection == null || dbConnection.isClosed() || !dbConnection.isValid(3)) {
            logger.warn("Connection lost or closed. Reconnecting to database.");
            dbConnection = connect();
        }
        return dbConnection;
    }
}
