package ro.***REMOVED***.alinmiron.presentation.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ro.***REMOVED***.alinmiron.application.StudentService;
import ro.***REMOVED***.alinmiron.application.StudentStatistics;
import ro.***REMOVED***.alinmiron.domain.Student;
import ro.***REMOVED***.alinmiron.presentation.ConsoleManager;
import ro.***REMOVED***.alinmiron.presentation.DisplayRenderer;
import ro.***REMOVED***.alinmiron.presentation.InputHandler;
import ro.***REMOVED***.alinmiron.presentation.MenuSystem;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Reports Controller - Handles all statistics and reporting operations
 * with comprehensive data analysis and visual presentation.
 */
public class ReportsController {

    private static final Logger logger = LoggerFactory.getLogger(ReportsController.class);

    private final StudentService studentService;
    private final MenuSystem menuSystem;
    private final InputHandler inputHandler;

    public ReportsController(StudentService studentService) {
        this.studentService = studentService;
        this.menuSystem = new MenuSystem();
        this.inputHandler = new InputHandler();

        logger.debug("Reports controller initialized");
    }

    /**
     * Show the reports and statistics menu
     */
    public void showMenu() {
        menuSystem
                .clearItems()
                .addItem("o", "Overview Statistics", "General system statistics",
                        this::showOverviewStats, "📈")
                .addItem("p", "Performance Analysis", "Grade distribution and performance",
                        this::showPerformanceStats, "🎯")
                .addItem("a", "Age Demographics", "Student age group analysis",
                        this::showAgeStats, "👥")
                .addItem("t", "Top Performers", "Honor students and high achievers",
                        this::showTopPerformers, "⭐")
                .addItem("f", "Filter Reports", "Custom filtered reports",
                        this::showFilteredReports, "🔽")
                .addSeparator()
                .addExitItem("b", "Back to Main Menu");

        menuSystem.run();
    }

    /**
     * Show comprehensive overview statistics
     */
    private void showOverviewStats() {
        try {
            ConsoleManager.clearScreen();
            DisplayRenderer.displayLoadingState("Calculating statistics");

            StudentStatistics stats = studentService.calculateStatistics();

            ConsoleManager.clearScreen();
            DisplayRenderer.displayStatistics(stats);

            logger.debug("Overview statistics displayed");

        } catch (Exception e) {
            logger.error("Error displaying overview statistics", e);
            MenuSystem.displayError("Failed to load statistics: " + e.getMessage());
        }

        ConsoleManager.waitForEnter();
    }

    /**
     * Show detailed performance analysis
     */
    private void showPerformanceStats() {
        try {
            ConsoleManager.clearScreen();
            DisplayRenderer.displayLoadingState("Analyzing performance data");

            List<Student> allStudents = studentService.getAllStudents();

            if (allStudents.isEmpty()) {
                DisplayRenderer.displayEmptyState("No performance data",
                        "Add some students to see performance analysis");
                ConsoleManager.waitForEnter();
                return;
            }

            ConsoleManager.clearScreen();
            DisplayRenderer.displayPerformanceAnalysisTable(allStudents);

            logger.debug("Performance analysis displayed");

        } catch (Exception e) {
            logger.error("Error in performance analysis", e);
            MenuSystem.displayError("Failed to analyze performance: " + e.getMessage());
        }

        ConsoleManager.waitForEnter();
    }

    /**
     * Show age demographics analysis
     */
    private void showAgeStats() {
        try {
            ConsoleManager.clearScreen();
            DisplayRenderer.displayLoadingState("Analyzing age demographics");

            List<Student> allStudents = studentService.getAllStudents();

            if (allStudents.isEmpty()) {
                DisplayRenderer.displayEmptyState("No demographic data", "Add some students to see age analysis");
                ConsoleManager.waitForEnter();
                return;
            }

            ConsoleManager.clearScreen();
            DisplayRenderer.displayAgeDemographicsTable(allStudents);

            logger.debug("Age demographics displayed");

        } catch (Exception e) {
            logger.error("Error in age demographics", e);
            MenuSystem.displayError("Failed to analyze demographics: " + e.getMessage());
        }

        ConsoleManager.waitForEnter();
    }

    /**
     * Show top performing students
     */
    private void showTopPerformers() {
        try {
            ConsoleManager.clearScreen();
            DisplayRenderer.displayLoadingState("Finding top performers");

            List<Student> topStudents = studentService.getTopStudentsByGrade(10);
            List<Student> honorStudents = studentService.getHonorStudents();

            ConsoleManager.clearScreen();
            DisplayRenderer.displayTopPerformersTable(topStudents, honorStudents);

            logger.debug("Top performers displayed");

        } catch (Exception e) {
            logger.error("Error displaying top performers", e);
            MenuSystem.displayError("Failed to load top performers: " + e.getMessage());
        }

        ConsoleManager.waitForEnter();
    }

    /**
     * Show custom filtered reports with enhanced menu
     */
    private void showFilteredReports() {
        try {
            ConsoleManager.clearScreen();
            ConsoleManager.printCentered("🔽 Custom Filtered Reports", ConsoleManager.BOLD + ConsoleManager.PRIMARY);
            System.out.println();

            // Display report options in a nice table format
            ConsoleManager.printBox(new String[] {
                    "📊 Available Report Types:",
                    "",
                    "1. 📈 Students by Grade Range   - Filter students by academic performance",
                    "2. 🎂 Students by Age Range     - Filter students by age demographics",
                    "3. 📅 Recent Enrollments        - Show recently enrolled students",
                    "4. 📊 Performance Trends        - Detailed performance analysis"
            }, ConsoleManager.PRIMARY, ConsoleManager.WHITE);

            System.out.println();

            String[] reportTypes = {
                    "Students by Grade Range",
                    "Students by Age Range",
                    "Recent Enrollments",
                    "Performance Trends"
            };

            String reportType = inputHandler.getChoice("Select report type:", reportTypes);

            switch (reportType) {
                case "Students by Grade Range":
                    showGradeRangeReport();
                    break;
                case "Students by Age Range":
                    showAgeRangeReport();
                    break;
                case "Recent Enrollments":
                    showRecentEnrollments();
                    break;
                case "Performance Trends":
                    DisplayRenderer.displayPerformanceAnalysisTable(studentService.getAllStudents());
                    break;
            }

        } catch (Exception e) {
            logger.error("Error in filtered reports", e);
            MenuSystem.displayError("Failed to generate report: " + e.getMessage());
        }

        ConsoleManager.waitForEnter();
    }

    /**
     * Show grade distribution analysis
     */
    private void showGradeDistribution(List<Student> students) {
        ConsoleManager.println("📊 Grade Distribution", ConsoleManager.BOLD + ConsoleManager.SECONDARY);

        long excellent = students.stream().filter(s -> s.getGrade() >= 9.0).count();
        long good = students.stream().filter(s -> s.getGrade() >= 7.0 && s.getGrade() < 9.0).count();
        long satisfactory = students.stream().filter(s -> s.getGrade() >= 5.0 && s.getGrade() < 7.0).count();
        long failing = students.stream().filter(s -> s.getGrade() < 5.0).count();

        ConsoleManager.println(String.format("  ⭐ Excellent (9.0-10.0): %d students", excellent),
                ConsoleManager.SECONDARY);
        ConsoleManager.println(String.format("  ✅ Good (7.0-8.9): %d students", good), ConsoleManager.PRIMARY);
        ConsoleManager.println(String.format("  ✔️ Satisfactory (5.0-6.9): %d students", satisfactory),
                ConsoleManager.ACCENT);
        ConsoleManager.println(String.format("  ⚠️ Needs Improvement (<5.0): %d students", failing),
                ConsoleManager.DANGER);
    }

    /**
     * Show age group distribution
     */
    private void showAgeGroupDistribution(List<Student> students) {
        ConsoleManager.println("👥 Age Group Distribution", ConsoleManager.BOLD + ConsoleManager.SECONDARY);

        long teens = students.stream().filter(s -> s.getAge() < 20).count();
        long twenties = students.stream().filter(s -> s.getAge() >= 20 && s.getAge() < 30).count();
        long thirties = students.stream().filter(s -> s.getAge() >= 30 && s.getAge() < 40).count();
        long older = students.stream().filter(s -> s.getAge() >= 40).count();

        ConsoleManager.println(String.format("  👶 Under 20: %d students", teens), ConsoleManager.PRIMARY);
        ConsoleManager.println(String.format("  👤 20-29: %d students", twenties), ConsoleManager.PRIMARY);
        ConsoleManager.println(String.format("  👨 30-39: %d students", thirties), ConsoleManager.PRIMARY);
        ConsoleManager.println(String.format("  👴 40+: %d students", older), ConsoleManager.PRIMARY);

        if (!students.isEmpty()) {
            double avgAge = students.stream().mapToInt(Student::getAge).average().orElse(0);
            ConsoleManager.println(String.format("\n  📊 Average Age: %.1f years", avgAge), ConsoleManager.MUTED);
        }
    }

    /**
     * Show performance trends
     */
    private void showPerformanceTrends(List<Student> students) {
        ConsoleManager.println("📈 Performance Trends", ConsoleManager.BOLD + ConsoleManager.SECONDARY);

        if (students.isEmpty()) {
            ConsoleManager.println("  No data available", ConsoleManager.MUTED);
            return;
        }

        double avgGrade = students.stream().mapToDouble(Student::getGrade).average().orElse(0);
        double maxGrade = students.stream().mapToDouble(Student::getGrade).max().orElse(0);
        double minGrade = students.stream().mapToDouble(Student::getGrade).min().orElse(0);

        ConsoleManager.println(String.format("  📊 Average Grade: %.2f", avgGrade), ConsoleManager.WHITE);
        ConsoleManager.println(String.format("  ⬆️ Highest Grade: %.2f", maxGrade), ConsoleManager.SECONDARY);
        ConsoleManager.println(String.format("  ⬇️ Lowest Grade: %.2f", minGrade), ConsoleManager.DANGER);

        // Performance indicators
        if (avgGrade >= 8.0) {
            MenuSystem.displaySuccess("Overall performance is excellent!");
        } else if (avgGrade >= 6.0) {
            MenuSystem.displayInfo("Overall performance is good.");
        } else {
            MenuSystem.displayWarning("Overall performance needs improvement.");
        }
    }

    /**
     * Show students in a specific grade range
     */
    private void showGradeRangeReport() {
        double minGrade = inputHandler.getDouble("Minimum grade", 0.0, 10.0);
        double maxGrade = inputHandler.getDouble("Maximum grade", minGrade, 10.0);

        try {
            List<Student> students = studentService.getAllStudents().stream()
                    .filter(s -> s.getGrade() >= minGrade && s.getGrade() <= maxGrade)
                    .collect(Collectors.toList());

            ConsoleManager.clearScreen();
            String title = String.format("Students with grades %.1f - %.1f", minGrade, maxGrade);
            DisplayRenderer.displayStudentsTable(students, title);

        } catch (Exception e) {
            MenuSystem.displayError("Failed to generate grade range report: " + e.getMessage());
        }
    }

    /**
     * Show students in a specific age range
     */
    private void showAgeRangeReport() {
        int minAge = inputHandler.getInteger("Minimum age", 16, 100);
        int maxAge = inputHandler.getInteger("Maximum age", minAge, 100);

        try {
            List<Student> students = studentService.getAllStudents().stream()
                    .filter(s -> s.getAge() >= minAge && s.getAge() <= maxAge)
                    .collect(Collectors.toList());

            ConsoleManager.clearScreen();
            String title = String.format("Students aged %d - %d", minAge, maxAge);
            DisplayRenderer.displayStudentsTable(students, title);

        } catch (Exception e) {
            MenuSystem.displayError("Failed to generate age range report: " + e.getMessage());
        }
    }

    /**
     * Show recently enrolled students
     */
    private void showRecentEnrollments() {
        int days = inputHandler.getInteger("Show enrollments from last N days", 1, 365);

        try {
            java.time.LocalDate cutoffDate = java.time.LocalDate.now().minusDays(days);
            List<Student> students = studentService.getAllStudents().stream()
                    .filter(s -> s.getEnrollmentDate().isAfter(cutoffDate))
                    .collect(Collectors.toList());

            ConsoleManager.clearScreen();
            String title = String.format("Students enrolled in last %d days", days);
            DisplayRenderer.displayStudentsTable(students, title);

        } catch (Exception e) {
            MenuSystem.displayError("Failed to generate recent enrollments report: " + e.getMessage());
        }
    }
}
