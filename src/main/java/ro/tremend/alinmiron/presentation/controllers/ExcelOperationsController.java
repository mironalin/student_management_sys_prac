package ro.***REMOVED***.alinmiron.presentation.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ro.***REMOVED***.alinmiron.application.ExcelService;
import ro.***REMOVED***.alinmiron.domain.Student;
import ro.***REMOVED***.alinmiron.presentation.ConsoleManager;
import ro.***REMOVED***.alinmiron.presentation.DisplayRenderer;
import ro.***REMOVED***.alinmiron.presentation.InputHandler;
import ro.***REMOVED***.alinmiron.presentation.MenuSystem;

import java.util.List;

/**
 * Excel Operations Controller - Handles all Excel import/export operations
 * with comprehensive validation and user feedback.
 */
public class ExcelOperationsController {

    private static final Logger logger = LoggerFactory.getLogger(ExcelOperationsController.class);

    private final ExcelService excelService;
    private final MenuSystem menuSystem;
    private final InputHandler inputHandler;

    public ExcelOperationsController(ExcelService excelService) {
        this.excelService = excelService;
        this.menuSystem = new MenuSystem();
        this.inputHandler = new InputHandler();

        logger.debug("Excel operations controller initialized");
    }

    /**
     * Show the Excel operations menu
     */
    public void showMenu() {
        menuSystem
                .clearItems()
                .addItem("a", "Export All Students", "Export complete student database",
                        this::exportAllStudents, "📤")
                .addItem("g", "Export Grade > X", "Export students with grade above threshold",
                        this::exportStudentsAboveGrade, "🎯")
                .addItem("f", "Export Filtered", "Export students matching criteria",
                        this::exportFilteredStudents, "🔽")
                .addItem("i", "Import Students", "Import students from Excel file",
                        this::importStudents, "📥")
                .addItem("p", "Preview Import", "Preview Excel file before importing",
                        this::previewImport, "👁️")
                .addItem("h", "Honor Students Export", "Export honor students only",
                        this::exportHonorStudents, "⭐")
                .addItem("s", "Summary Statistics Export", "Export comprehensive statistics to Excel",
                        this::exportSummaryStatistics, "📈")
                .addSeparator()
                .addExitItem("b", "Back to Main Menu");

        menuSystem.run();
    }

    /**
     * Export all students to Excel
     */
    private void exportAllStudents() {
        try {
            ConsoleManager.clearScreen();
            ConsoleManager.printCentered("📤 Export All Students", ConsoleManager.BOLD + ConsoleManager.PRIMARY);
            System.out.println();

            MenuSystem.displayInfo("This will export all students to an Excel file with comprehensive formatting.");

            if (!inputHandler.getConfirmation("Continue with export?")) {
                MenuSystem.displayInfo("Export cancelled.");
                ConsoleManager.waitForEnter();
                return;
            }

            // Show progress
            DisplayRenderer.displayLoadingState("Preparing export");

            // Export with summary
            String filePath = excelService.exportAllStudents();

            // Get student count for display
            // Note: We'd need to get this info from the service
            int studentCount = getStudentCount();

            ConsoleManager.clearScreen();
            MenuSystem.displaySuccess("Export completed successfully!");
            DisplayRenderer.displayExcelSummary("Export", filePath, studentCount);

            MenuSystem.displayInfo("File location: " + filePath);

            logger.info("All students exported to: {}", filePath);

        } catch (Exception e) {
            logger.error("Error exporting all students", e);
            MenuSystem.displayError("Export failed: " + e.getMessage());
        }

        ConsoleManager.waitForEnter();
    }

    /**
     * Export students with grade above threshold (Intermediate Feature #3)
     * Direct implementation of "export only students with grade > X" requirement
     */
    private void exportStudentsAboveGrade() {
        try {
            ConsoleManager.clearScreen();
            ConsoleManager.printCentered("🎯 Export Students with Grade > X",
                    ConsoleManager.BOLD + ConsoleManager.PRIMARY);
            System.out.println();

            MenuSystem.displayInfo("Export students whose grade exceeds a specified threshold.");

            // Show grade range info
            String[] gradeInfo = {
                    "📊 Grade System: 0.0 - 10.0",
                    "🎯 Common Thresholds:",
                    "  • 9.0+ : Excellent students",
                    "  • 8.0+ : Very good students",
                    "  • 7.0+ : Good students",
                    "  • 6.0+ : Above average students",
                    "  • 5.0+ : Passing students"
            };

            ConsoleManager.printBox(gradeInfo, ConsoleManager.SECONDARY, ConsoleManager.WHITE);
            ConsoleManager.addSmallSpacing();

            double gradeThreshold = inputHandler.getDouble("Enter minimum grade threshold (0.0 - 10.0)", 0.0, 10.0);

            // Show what this threshold means
            String performanceLevel;
            String emoji;
            if (gradeThreshold >= 9.0) {
                performanceLevel = "Excellent";
                emoji = "⭐";
            } else if (gradeThreshold >= 8.0) {
                performanceLevel = "Very Good";
                emoji = "🌟";
            } else if (gradeThreshold >= 7.0) {
                performanceLevel = "Good";
                emoji = "✅";
            } else if (gradeThreshold >= 6.0) {
                performanceLevel = "Above Average";
                emoji = "📈";
            } else {
                performanceLevel = "Passing";
                emoji = "✔️";
            }

            MenuSystem.displayInfo(String.format("%s Exporting students with %s performance (grade > %.1f)",
                    emoji, performanceLevel, gradeThreshold));

            if (!inputHandler.getConfirmation("Continue with export?")) {
                MenuSystem.displayInfo("Export cancelled.");
                ConsoleManager.waitForEnter();
                return;
            }

            DisplayRenderer.displayLoadingState("Filtering students by grade threshold");

            String filePath = excelService.exportStudentsWithMinGrade(gradeThreshold);

            ConsoleManager.clearScreen();
            MenuSystem.displaySuccess("Grade-filtered export completed successfully!");

            String[] resultInfo = {
                    "📄 File Location: " + filePath,
                    "🎯 Filter Applied: Grade > " + gradeThreshold,
                    "📊 Performance Level: " + performanceLevel,
                    "💡 File contains only students meeting the grade criteria"
            };

            ConsoleManager.printBox(resultInfo, ConsoleManager.PRIMARY, ConsoleManager.WHITE);

            logger.info("Students with grade > {} exported to: {}", gradeThreshold, filePath);

        } catch (Exception e) {
            logger.error("Error exporting students above grade threshold", e);
            MenuSystem.displayError("Grade export failed: " + e.getMessage());
        }

        ConsoleManager.waitForEnter();
    }

    /**
     * Export filtered students based on criteria
     */
    private void exportFilteredStudents() {
        try {
            ConsoleManager.clearScreen();
            ConsoleManager.printCentered("🔽 Export Filtered Students", ConsoleManager.BOLD + ConsoleManager.PRIMARY);
            System.out.println();

            String[] filterTypes = {
                    "Grade Above Threshold",
                    "Grade Below Threshold",
                    "Age Range",
                    "Grade Category"
            };

            String filterType = inputHandler.getChoice("Select filter type:", filterTypes);
            String filePath = null;

            switch (filterType) {
                case "Grade Above Threshold":
                    double minGrade = inputHandler.getDouble("Minimum grade threshold", 0.0, 10.0);
                    filePath = excelService.exportStudentsWithMinGrade(minGrade);
                    break;

                case "Grade Below Threshold":
                    double maxGrade = inputHandler.getDouble("Maximum grade threshold", 0.0, 10.0);
                    filePath = excelService.exportStudentsWithMaxGrade(maxGrade);
                    break;

                case "Age Range":
                    int minAge = inputHandler.getInteger("Minimum age", 16, 100);
                    int maxAge = inputHandler.getInteger("Maximum age", minAge, 100);
                    filePath = excelService.exportStudentsByAgeRange(minAge, maxAge);
                    break;

                case "Grade Category":
                    String[] categories = { "Excellent", "Good", "Satisfactory", "Needs Improvement" };
                    String category = inputHandler.getChoice("Select grade category:", categories);
                    filePath = excelService.exportStudentsByGradeCategory(category);
                    break;
            }

            if (filePath != null) {
                ConsoleManager.clearScreen();
                MenuSystem.displaySuccess("Filtered export completed!");
                MenuSystem.displayInfo("File location: " + filePath);

                logger.info("Filtered students exported to: {}", filePath);
            }

        } catch (Exception e) {
            logger.error("Error in filtered export", e);
            MenuSystem.displayError("Filtered export failed: " + e.getMessage());
        }

        ConsoleManager.waitForEnter();
    }

    /**
     * Import students from Excel file
     */
    private void importStudents() {
        try {
            ConsoleManager.clearScreen();
            ConsoleManager.printCentered("📥 Import Students", ConsoleManager.BOLD + ConsoleManager.PRIMARY);
            System.out.println();

            MenuSystem.displayInfo("Import students from an Excel file (.xlsx format).");
            inputHandler.displayHelp("Excel file should have columns: Name, Email, Age, Enrollment Date, Grade");

            String filePath = inputHandler.getExcelImportPath("Enter Excel file path for import");

            String[] importOptions = {
                    "Import New Only (Skip Duplicates)",
                    "Update Existing Students",
                    "Preview Only (No Changes)"
            };

            String importMode = inputHandler.getChoice("Select import mode:", importOptions);

            DisplayRenderer.displayLoadingState("Processing Excel file");

            ExcelService.ImportSummary summary;

            switch (importMode) {
                case "Import New Only (Skip Duplicates)":
                    summary = excelService.importStudentsFromExcel(filePath, true, false);
                    break;
                case "Update Existing Students":
                    summary = excelService.importStudentsFromExcel(filePath, false, true);
                    break;
                case "Preview Only (No Changes)":
                    summary = excelService.previewImportFromExcel(filePath);
                    break;
                default:
                    summary = excelService.importStudentsFromExcel(filePath);
                    break;
            }

            // Display import results
            displayImportSummary(summary, importMode.equals("Preview Only (No Changes)"));

            logger.info("Import completed: {} from {}", importMode, filePath);

        } catch (Exception e) {
            logger.error("Error importing students", e);
            MenuSystem.displayError("Import failed: " + e.getMessage());
        }

        ConsoleManager.waitForEnter();
    }

    /**
     * Preview Excel import without making changes
     */
    private void previewImport() {
        try {
            ConsoleManager.clearScreen();
            ConsoleManager.printCentered("👁️ Preview Import", ConsoleManager.BOLD + ConsoleManager.PRIMARY);
            System.out.println();

            MenuSystem.displayInfo("Preview what would be imported from an Excel file.");

            String filePath = inputHandler.getExcelImportPath("Enter Excel file path for preview");

            DisplayRenderer.displayLoadingState("Analyzing Excel file");

            ExcelService.ImportSummary summary = excelService.previewImportFromExcel(filePath);

            displayImportSummary(summary, true);

            if (summary.isSuccessful() && !summary.getPreviewStudents().isEmpty()) {
                System.out.println();
                if (inputHandler.getConfirmation("Would you like to proceed with the actual import?")) {
                    // Redirect to import with the same file
                    performActualImport(filePath);
                }
            }

        } catch (Exception e) {
            logger.error("Error previewing import", e);
            MenuSystem.displayError("Preview failed: " + e.getMessage());
        }

        ConsoleManager.waitForEnter();
    }

    /**
     * Export honor students only
     */
    private void exportHonorStudents() {
        try {
            ConsoleManager.clearScreen();
            ConsoleManager.printCentered("⭐ Export Honor Students", ConsoleManager.BOLD + ConsoleManager.SECONDARY);
            System.out.println();

            MenuSystem.displayInfo("Export students with grades ≥ 9.0 (Honor Students).");

            if (!inputHandler.getConfirmation("Continue with honor students export?")) {
                MenuSystem.displayInfo("Export cancelled.");
                ConsoleManager.waitForEnter();
                return;
            }

            DisplayRenderer.displayLoadingState("Preparing honor students export");

            String filePath = excelService.exportHonorStudents();

            ConsoleManager.clearScreen();
            MenuSystem.displaySuccess("Honor students exported successfully!");
            MenuSystem.displayInfo("File location: " + filePath);

            logger.info("Honor students exported to: {}", filePath);

        } catch (Exception e) {
            logger.error("Error exporting honor students", e);
            MenuSystem.displayError("Honor students export failed: " + e.getMessage());
        }

        ConsoleManager.waitForEnter();
    }

    /**
     * Export comprehensive summary statistics to Excel
     * Fulfills Advanced Feature #3 requirement
     */
    private void exportSummaryStatistics() {
        try {
            ConsoleManager.clearScreen();
            ConsoleManager.printCentered("📈 Export Summary Statistics", ConsoleManager.BOLD + ConsoleManager.PRIMARY);
            System.out.println();

            MenuSystem.displayInfo("Export comprehensive summary statistics to Excel:");
            String[] summaryFeatures = {
                    "📊 Total number of students",
                    "📈 Average grade across all students",
                    "👥 Number of students per age group",
                    "🎯 Grade distribution analysis",
                    "📋 Performance insights and trends"
            };

            ConsoleManager.printBox(summaryFeatures, ConsoleManager.SECONDARY, ConsoleManager.WHITE);

            if (!inputHandler.getConfirmation("Continue with summary statistics export?")) {
                MenuSystem.displayInfo("Export cancelled.");
                ConsoleManager.waitForEnter();
                return;
            }

            DisplayRenderer.displayLoadingState("Generating comprehensive statistics");

            String filePath = excelService.exportSummaryStatistics();

            ConsoleManager.clearScreen();
            MenuSystem.displaySuccess("Summary statistics exported successfully!");

            String[] resultInfo = {
                    "📄 File Location: " + filePath,
                    "📊 Contents: Multi-sheet workbook with detailed statistics",
                    "🎯 Sheets: Summary Overview, Age Distribution, Grade Distribution",
                    "💡 Use Excel to view charts and detailed breakdowns"
            };

            ConsoleManager.printBox(resultInfo, ConsoleManager.PRIMARY, ConsoleManager.WHITE);

            logger.info("Summary statistics exported to: {}", filePath);

        } catch (Exception e) {
            logger.error("Error exporting summary statistics", e);
            MenuSystem.displayError("Summary export failed: " + e.getMessage());
        }

        ConsoleManager.waitForEnter();
    }

    /**
     * Display comprehensive import summary
     */
    private void displayImportSummary(ExcelService.ImportSummary summary, boolean isPreview) {
        ConsoleManager.clearScreen();

        String title = isPreview ? "📋 Import Preview Results" : "📊 Import Results";
        ConsoleManager.printCentered(title, ConsoleManager.BOLD + ConsoleManager.PRIMARY);
        System.out.println();

        if (summary.hasErrors()) {
            MenuSystem.displayError("Import completed with errors:");
            for (String error : summary.getErrors()) {
                ConsoleManager.println("  • " + error, ConsoleManager.DANGER);
            }
            System.out.println();
        }

        if (summary.isSuccessful()) {
            if (isPreview) {
                MenuSystem.displaySuccess("Preview completed successfully!");
            } else {
                MenuSystem.displaySuccess("Import completed successfully!");
            }
        }

        // Display detailed summary
        String[] summaryLines = {
                "Source File: " + summary.getSourceFile(),
                "Students Parsed: " + summary.getParsedStudents(),
                isPreview ? "Students to Import: " + summary.getPreviewStudents().size()
                        : "Students Inserted: " + summary.getInsertedStudents().size(),
                isPreview ? "Potential Updates: " + summary.getUpdatedStudents().size()
                        : "Students Updated: " + summary.getUpdatedStudents().size(),
                "Students Skipped: " + summary.getSkippedStudents().size(),
                "Parse Errors: " + summary.getParseErrors().size()
        };

        ConsoleManager.printBox(summaryLines, ConsoleManager.PRIMARY, ConsoleManager.WHITE);

        // Show sample data if preview
        if (isPreview && !summary.getPreviewStudents().isEmpty()) {
            System.out.println();
            MenuSystem.displayInfo("Sample students to be imported:");
            List<Student> sampleStudents = summary.getPreviewStudents().subList(0,
                    Math.min(5, summary.getPreviewStudents().size()));
            DisplayRenderer.displayStudentsTable(sampleStudents, "Preview Sample");
        }

        // Show errors if any
        if (!summary.getParseErrors().isEmpty()) {
            System.out.println();
            MenuSystem.displayWarning("Parse errors found:");
            for (int i = 0; i < Math.min(5, summary.getParseErrors().size()); i++) {
                ConsoleManager.println("  • " + summary.getParseErrors().get(i).toString(), ConsoleManager.ACCENT);
            }
            if (summary.getParseErrors().size() > 5) {
                ConsoleManager.println("  ... and " + (summary.getParseErrors().size() - 5) + " more errors",
                        ConsoleManager.MUTED);
            }
        }
    }

    /**
     * Perform actual import after preview
     */
    private void performActualImport(String filePath) {
        try {
            String[] importOptions = {
                    "Import New Only (Skip Duplicates)",
                    "Update Existing Students"
            };

            String importMode = inputHandler.getChoice("Select import mode:", importOptions);

            DisplayRenderer.displayLoadingState("Importing students");

            ExcelService.ImportSummary summary;
            if (importMode.equals("Import New Only (Skip Duplicates)")) {
                summary = excelService.importStudentsFromExcel(filePath, true, false);
            } else {
                summary = excelService.importStudentsFromExcel(filePath, false, true);
            }

            displayImportSummary(summary, false);

        } catch (Exception e) {
            logger.error("Error in actual import", e);
            MenuSystem.displayError("Import failed: " + e.getMessage());
        }
    }

    /**
     * Get student count for display
     */
    private int getStudentCount() {
        try {
            // Get count from ExcelService which can get it from StudentService
            return excelService.getStudentService().getAllStudents().size();
        } catch (Exception e) {
            logger.warn("Could not retrieve student count", e);
            return 0;
        }
    }
}
