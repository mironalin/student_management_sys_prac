package ro.***REMOVED***.alinmiron.infrastructure.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Manages database connections and configuration.
 * Reads configuration from application.properties and provides connection
 * factory methods.
 */
public class DatabaseConnectionManager {

    private static final String PROPERTIES_FILE = "application.properties";
    private static DatabaseConnectionManager instance;
    private Properties properties;

    private DatabaseConnectionManager() {
        loadProperties();
    }

    /**
     * Singleton instance getter
     */
    public static synchronized DatabaseConnectionManager getInstance() {
        if (instance == null) {
            instance = new DatabaseConnectionManager();
        }
        return instance;
    }

    /**
     * Load database configuration from application.properties
     */
    private void loadProperties() {
        properties = new Properties();
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (inputStream == null) {
                throw new RuntimeException("Cannot find " + PROPERTIES_FILE + " file");
            }
            properties.load(inputStream);
        } catch (IOException e) {
            throw new RuntimeException("Error loading database properties", e);
        }
    }

    /**
     * Creates a new database connection
     * 
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public Connection getConnection() throws SQLException {
        String url = properties.getProperty("db.url");
        String username = properties.getProperty("db.username");
        String password = properties.getProperty("db.password");
        String driver = properties.getProperty("db.driver");

        if (url == null || username == null || driver == null) {
            throw new SQLException("Database configuration incomplete. Check application.properties");
        }

        try {
            Class.forName(driver);
            return DriverManager.getConnection(url, username, password != null ? password : "");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Database driver not found: " + driver, e);
        }
    }

    /**
     * Tests database connectivity
     * 
     * @return true if connection successful
     */
    public boolean testConnection() {
        try (Connection connection = getConnection()) {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            System.err.println("Database connection test failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Gets database URL from configuration
     */
    public String getDatabaseUrl() {
        return properties.getProperty("db.url");
    }
}
