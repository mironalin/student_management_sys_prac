package ro.***REMOVED***.alinmiron;

import ro.***REMOVED***.alinmiron.infrastructure.database.DatabaseConnectionManager;
import org.flywaydb.core.Flyway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Student Management System - Main Application Entry Point
 */
public class App {

    private static final Logger logger = LoggerFactory.getLogger(App.class);

    public static void main(String[] args) {
        logger.info("=== Student Management System ===");

        // Test database connection
        logger.info("1. Testing database connection...");
        DatabaseConnectionManager dbManager = DatabaseConnectionManager.getInstance();

        if (dbManager.testConnection()) {
            logger.info("✅ Database connection successful!");
            logger.info("   Connected to: " + dbManager.getDatabaseUrl());
        } else {
            logger.error("❌ Database connection failed!");
            logger.error("   Please check the MySQL/MariaDB server and configuration in application.properties");
            return;
        }

        // Run Flyway migrations
        logger.info("\n2. Running database migrations...");
        try {
            Flyway flyway = Flyway.configure()
                    .dataSource(dbManager.getDatabaseUrl(),
                            System.getProperty("db.username", "root"),
                            System.getProperty("db.password", ""))
                    .locations("classpath:db/migration")
                    .baselineOnMigrate(true)
                    .load();

            int migrationsApplied = flyway.migrate().migrationsExecuted;
            logger.info("✅ Database migrations completed!");
            logger.info("   Migrations applied: " + migrationsApplied);

        } catch (Exception e) {
            logger.error("❌ Migration failed: " + e.getMessage());
            e.printStackTrace();
            return;
        }

        logger.info("\n🚀 Application initialized successfully!");
    }
}