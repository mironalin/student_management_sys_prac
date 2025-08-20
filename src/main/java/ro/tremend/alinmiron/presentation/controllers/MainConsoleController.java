package ro.***REMOVED***.alinmiron.presentation.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ro.***REMOVED***.alinmiron.application.StudentService;
import ro.***REMOVED***.alinmiron.presentation.ConsoleManager;
import ro.***REMOVED***.alinmiron.presentation.MenuSystem;
import ro.***REMOVED***.alinmiron.application.ExcelService;

/**
 * Main console controller for the Student Management System.
 * Handles main dashboard navigation and coordinates between different modules.
 */
public class MainConsoleController {

    private static final Logger logger = LoggerFactory.getLogger(MainConsoleController.class);

    private final MenuSystem menuSystem;

    // Module controllers
    private final StudentManagementController studentController;
    private final ReportsController reportsController;
    private final ExcelOperationsController excelController;

    public MainConsoleController(StudentService studentService, ExcelService excelService) {
        this.menuSystem = new MenuSystem();

        // Initialize module controllers
        this.studentController = new StudentManagementController(studentService);
        this.reportsController = new ReportsController(studentService);
        this.excelController = new ExcelOperationsController(excelService);

        logger.info("Main console controller initialized");
    }

    /**
     * Start the main application interface
     */
    public void start() {
        logger.info("Starting main console application");

        // Initialize status
        ConsoleManager.setCurrentLocation("Main Dashboard");
        ConsoleManager.setDatabaseStatus("Connected");

        // Setup main menu
        setupMainMenu();

        // Run menu loop with persistent header
        menuSystem.run();

        // Clean shutdown when menu exits
        shutdown();
    }

    /**
     * Perform clean shutdown of the application
     */
    private void shutdown() {
        logger.info("Shutting down application");

        // Clean up resources
        try {
            ConsoleManager.cleanup();
            logger.info("Resources cleaned up successfully");
        } catch (Exception e) {
            logger.warn("Error during cleanup: " + e.getMessage());
        }

        // Force application termination
        System.exit(0);
    }

    /**
     * Setup the main dashboard menu
     */
    private void setupMainMenu() {
        menuSystem
                .clearItems()
                .addItem("s", "Student Management", "Add, view, update, and delete students",
                        this::showStudentMenu, "👥")
                .addItem("r", "Reports & Statistics", "View comprehensive student statistics",
                        this::showReportsMenu, "📊")
                .addItem("e", "Excel Operations", "Import and export student data",
                        this::showExcelMenu, "📄")
                .addItem("a", "Advanced Search", "Multi-criteria student search",
                        this::showAdvancedSearch, "🔍")
                .addSeparator()
                .addItem("h", "Help & About", "System information and help",
                        this::showHelp, "❓")
                .addExitItem("q", "Quit Application");
    }

    /**
     * Show student management submenu
     */
    private void showStudentMenu() {
        logger.debug("Entering student management module");
        ConsoleManager.setCurrentLocation("Student Management");
        studentController.showMenu();
        ConsoleManager.setCurrentLocation("Main Dashboard");
    }

    /**
     * Show reports and statistics submenu
     */
    private void showReportsMenu() {
        logger.debug("Entering reports module");
        ConsoleManager.setCurrentLocation("Reports & Statistics");
        reportsController.showMenu();
        ConsoleManager.setCurrentLocation("Main Dashboard");
    }

    /**
     * Show Excel operations submenu
     */
    private void showExcelMenu() {
        logger.debug("Entering Excel operations module");
        ConsoleManager.setCurrentLocation("Excel Operations");
        excelController.showMenu();
        ConsoleManager.setCurrentLocation("Main Dashboard");
    }

    /**
     * Show advanced search interface
     */
    private void showAdvancedSearch() {
        logger.debug("Opening advanced search");
        ConsoleManager.setCurrentLocation("Advanced Search");
        studentController.showAdvancedSearch();
        ConsoleManager.setCurrentLocation("Main Dashboard");
    }

    /**
     * Display system help and information
     */
    private void showHelp() {
        ConsoleManager.clearScreen();

        String[] helpInfo = {
                "🎓 Student Management System v1.0",
                "",
                "A terminal application for managing student data",
                "with Excel integration and comprehensive reporting.",
                "",
                "📋 Features:",
                "• Complete CRUD operations for student management",
                "• Advanced search and filtering capabilities",
                "• Excel import/export with data validation",
                "• Real-time statistics and performance analytics",
                "• Professional interface with animations",
                "",
                "🛠️ Technology Stack:",
                "• Java 21 with Maven",
                "• MySQL database with JDBC",
                "• Apache POI for Excel operations",
                "• Domain-Driven Design architecture",
                "",
                "💡 Navigation Tips:",
                "• Use the letter keys shown in [brackets]",
                "• All inputs include validation and help",
                "• Use 'b' to go back or 'q' to quit",
        };

        ConsoleManager.printBox(helpInfo, ConsoleManager.PRIMARY, ConsoleManager.WHITE);
        ConsoleManager.waitForEnter();
    }
}
