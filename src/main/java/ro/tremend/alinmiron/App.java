package ro.***REMOVED***.alinmiron;

import ro.***REMOVED***.alinmiron.infrastructure.database.DatabaseConnectionManager;
import org.flywaydb.core.Flyway;

/**
 * Student Management System - Main Application Entry Point
 */
public class App {
    public static void main(String[] args) {
        System.out.println("=== Student Management System ===");

        // Test database connection
        System.out.println("1. Testing database connection...");
        DatabaseConnectionManager dbManager = DatabaseConnectionManager.getInstance();

        if (dbManager.testConnection()) {
            System.out.println("✅ Database connection successful!");
            System.out.println("   Connected to: " + dbManager.getDatabaseUrl());
        } else {
            System.err.println("❌ Database connection failed!");
            System.err.println("   Please check the MySQL/MariaDB server and configuration in application.properties");
            return;
        }

        // Run Flyway migrations
        System.out.println("\n2. Running database migrations...");
        try {
            Flyway flyway = Flyway.configure()
                    .dataSource(dbManager.getDatabaseUrl(),
                            System.getProperty("db.username", "root"),
                            System.getProperty("db.password", ""))
                    .locations("classpath:db/migration")
                    .baselineOnMigrate(true)
                    .load();

            int migrationsApplied = flyway.migrate().migrationsExecuted;
            System.out.println("✅ Database migrations completed!");
            System.out.println("   Migrations applied: " + migrationsApplied);

        } catch (Exception e) {
            System.err.println("❌ Migration failed: " + e.getMessage());
            e.printStackTrace();
            return;
        }

        System.out.println("\n🚀 Application initialized successfully!");
    }
}