package ro.***REMOVED***.alinmiron;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ro.***REMOVED***.alinmiron.infrastructure.database.DatabaseConnectionManager;
import ro.***REMOVED***.alinmiron.infrastructure.repository.StudentRepositoryImpl;
import ro.***REMOVED***.alinmiron.application.StudentService;
import ro.***REMOVED***.alinmiron.application.ExcelService;
import ro.***REMOVED***.alinmiron.domain.StudentRepository;
import ro.***REMOVED***.alinmiron.presentation.*;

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
     * Display animated welcome screen
     */
    private static void displayWelcome() {
        ConsoleManager.clearScreen();
        ConsoleManager.hideCursor();

        // Animated welcome sequence
        String[] welcomeLines = {
                "╔══════════════════════════════════════════════════════════════╗",
                "║                                                              ║",
                "║                  STUDENT MANAGEMENT SYSTEM                   ║",
                "║                                                              ║",
                "╚══════════════════════════════════════════════════════════════╝"
        };

        // Type out welcome message with animation
        for (String line : welcomeLines) {
            ConsoleManager.printCentered(line, ConsoleManager.PRIMARY + ConsoleManager.BOLD);
        }

        System.out.println();
        ConsoleManager.typeText("Loading application...", ConsoleManager.SECONDARY, 50);

        ConsoleManager.showCursor();

        // Brief pause for effect
        sleep(1500);
    }

    /**
     * Initialize all system components with enhanced progress feedback
     */
    private static SystemComponents initializeSystem() {
        try {
            ConsoleManager.clearScreen();

            // Fast, simple loading
            ConsoleManager.showEnhancedLoading("System Initialization", new String[] {}, 1000);

            // Database initialization
            DatabaseConnectionManager.getInstance();
            ConsoleManager.setDatabaseStatus("Connected");

            // Service initialization
            StudentRepository studentRepository = new StudentRepositoryImpl();
            StudentService studentService = new StudentService(studentRepository);
            ExcelService excelService = new ExcelService(studentService, "exports");

            logger.info("✅ System initialized successfully");

            // System initialization complete
            ConsoleManager.clearScreen();
            ConsoleManager.fadeInText("✅ Initialization Complete", ConsoleManager.SECONDARY + ConsoleManager.BOLD, 8);

            System.out.println();
            MenuSystem.displaySuccess("All components initialized successfully!");
            MenuSystem.displayInfo("Database: Connected and operational");
            MenuSystem.displayInfo("Services: Student management and Excel operations ready");
            MenuSystem.displayInfo("Interface: Terminal interface ready");

            sleep(1500);

            return new SystemComponents(studentService, excelService);

        } catch (Exception e) {
            logger.error("System initialization failed", e);
            ConsoleManager.setDatabaseStatus("Error");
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
     * Sleep utility for animations
     */
    private static void sleep(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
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