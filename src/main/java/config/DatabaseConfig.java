package config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class DatabaseConfig {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseConfig.class);
    private static final String PROPERTIES_FILE = "db.properties";
    private static final String SCHEMA_FILE = "schema.sql";

    public static DataSource createDataSource() {
        Properties prop = loadProperties();

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(prop.getProperty("db.url"));
        config.setUsername(prop.getProperty("db.login"));
        config.setPassword(prop.getProperty("db.password"));
        config.setMaximumPoolSize(5);

        HikariDataSource dataSource = new HikariDataSource(config);
        initSchema(dataSource);
        logger.info("Database initialized, pool ready");
        return dataSource;
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();

        try (InputStream inputStream = DatabaseConfig.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (inputStream == null) {
                logger.warn("File {} not found, using default settings", PROPERTIES_FILE);
                return properties;
            }
            properties.load(inputStream);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load " + PROPERTIES_FILE, e);
        }
        return properties;
    }

    private static void initSchema(DataSource dataSource) {
        String sqlQuery = readSchemaScript();

        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(sqlQuery);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to initialize database schema", e);
        }
    }

    private static String readSchemaScript() {
        try (InputStream inputStream = DatabaseConfig.class.getClassLoader().getResourceAsStream(SCHEMA_FILE)) {
            if (inputStream == null) {
                throw new IllegalStateException("File " + SCHEMA_FILE + " not found in resources");
            }
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read " + SCHEMA_FILE, e);
        }
    }
}
