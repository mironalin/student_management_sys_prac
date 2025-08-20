package ro.***REMOVED***.alinmiron;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ro.***REMOVED***.alinmiron.infrastructure.database.DatabaseConnectionManager;
import ro.***REMOVED***.alinmiron.infrastructure.repository.StudentRepositoryImpl;
import ro.***REMOVED***.alinmiron.application.StudentService;
import ro.***REMOVED***.alinmiron.application.ExcelService;
import ro.***REMOVED***.alinmiron.domain.StudentRepository;
import ro.***REMOVED***.alinmiron.presentation.*;
import ro.***REMOVED***.alinmiron.presentation.controllers.MainConsoleController;

/**
 * Student Management System - Main Entry Point
 * 
 * A comprehensive application for managing student data with
 * an elegant terminal interface.
 * 
 * Features:
 * - Menu-driven navigation
 * - Data presentation with visual formatting
 * - Complete CRUD operations for student management
 * - Excel import/export capabilities with validation
 * - Real-time statistics and analytics
 * - Modular controller architecture
 */
public class App {

    private static final Logger logger = LoggerFactory.getLogger(App.class);

    public static void main(String[] args) {
        try {
            // Display welcome screen
            displayWelcome();

            // Initialize system components
            SystemComponents components = initializeSystem();
            if (components == null) {
                displayError("Failed to initialize system. Please check your database configuration.");
                return;
            }

            // Start main console application
            MainConsoleController mainController = new MainConsoleController(
                    components.studentService,
                    components.excelService);

            mainController.start();

        } catch (Exception e) {
            logger.error("Fatal application error", e);
            displayError("A fatal error occurred: " + e.getMessage());
            displayInfo("Please check the logs for more details.");
        }
    }

    /**
     * Display welcome screen (fast, no animations)
     */
    private static void displayWelcome() {
        ConsoleManager.clearScreen();

        // Simple welcome display
        String[] welcomeLines = {
                "╔══════════════════════════════════════════════════════════════╗",
                "║                                                              ║",
                "║                  STUDENT MANAGEMENT SYSTEM                   ║",
                "║                                                              ║",
                "╚══════════════════════════════════════════════════════════════╝"
        };

        // Display welcome message instantly
        for (String line : welcomeLines) {
            ConsoleManager.printCentered(line, ConsoleManager.PRIMARY + ConsoleManager.BOLD);
        }

        System.out.println();
        ConsoleManager.printCentered("Loading application...", ConsoleManager.SECONDARY);
        System.out.println();
    }

    /**
     * Initialize all system components (fast initialization)
     */
    private static SystemComponents initializeSystem() {
        try {
            // Initialize terminal and console manager first
            ConsoleManager.initializeTerminal();

            // Database initialization (only step that might take time)
            ConsoleManager.print("🔗 Connecting to database...", ConsoleManager.MUTED);
            DatabaseConnectionManager.getInstance();
            ConsoleManager.setDatabaseStatus("Connected");
            System.out.println(" ✅");

            // Service initialization (instant)
            ConsoleManager.print("⚙️  Initializing services...", ConsoleManager.MUTED);
            StudentRepository studentRepository = new StudentRepositoryImpl();
            StudentService studentService = new StudentService(studentRepository);
            ExcelService excelService = new ExcelService(studentService, "exports");
            System.out.println(" ✅");

            logger.info("System initialized successfully");

            // Clear and show ready message
            ConsoleManager.clearScreen();
            System.out.println();
            MenuSystem.displaySuccess("🎓 Student Management System Ready!");
            MenuSystem.displayInfo("Database: Connected • Services: Loaded • Interface: Active");
            System.out.println();

            return new SystemComponents(studentService, excelService);

        } catch (Exception e) {
            logger.error("System initialization failed", e);
            ConsoleManager.setDatabaseStatus("Error");
            System.out.println(" ❌");
            return null;
        }
    }

    /**
     * Display error message with professional styling
     */
    private static void displayError(String message) {
        ConsoleManager.clearScreen();
        MenuSystem.displayError(message);
    }

    /**
     * Display info message with professional styling
     */
    private static void displayInfo(String message) {
        MenuSystem.displayInfo(message);
    }

    /**
     * Container for initialized system components
     */
    private static class SystemComponents {
        final StudentService studentService;
        final ExcelService excelService;

        SystemComponents(StudentService studentService, ExcelService excelService) {
            this.studentService = studentService;
            this.excelService = excelService;
        }
    }
}