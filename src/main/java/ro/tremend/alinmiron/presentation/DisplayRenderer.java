package ro.***REMOVED***.alinmiron.presentation;

import ro.***REMOVED***.alinmiron.domain.Student;
import ro.***REMOVED***.alinmiron.application.StudentStatistics;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Professional data display renderer with tables, statistics, and visual
 * elements.
 * Creates clean, readable presentations of student data and system information.
 */
public class DisplayRenderer {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /**
     * Display students in a professional table format
     */
    public static void displayStudentsTable(List<Student> students) {
        displayStudentsTable(students, "Students List");
    }

    /**
     * Display students table with custom title
     */
    public static void displayStudentsTable(List<Student> students, String title) {
        if (students == null || students.isEmpty()) {
            displayEmptyState("No students found", "Add some students to get started!");
            return;
        }

        ConsoleManager.printSectionHeader(title, ConsoleManager.BOLD + ConsoleManager.PRIMARY);

        // Table headers
        String[] headers = { "ID", "Name", "Email", "Age", "Grade", "Enrollment Date" };
        int[] widths = { 4, 25, 30, 5, 7, 12 };

        // Header row
        printTableHeader(headers, widths);

        // Data rows
        for (Student student : students) {
            printStudentRow(student, widths);
        }

        // Footer
        printTableFooter(widths);

        // Summary
        ConsoleManager.printSummary("📊 Total: ", students.size() + " students", ConsoleManager.MUTED,
                ConsoleManager.WHITE);
    }

    /**
     * Display single student details
     */
    public static void displayStudentDetails(Student student) {
        ConsoleManager.printSectionHeader("Student Details", ConsoleManager.BOLD + ConsoleManager.PRIMARY);

        // Create info box
        String[] lines = {
                "ID: " + student.getId(),
                "Name: " + student.getName(),
                "Email: " + student.getEmail(),
                "Age: " + student.getAge() + " years old",
                "Grade: " + String.format("%.2f", student.getGrade()) + "/10.0",
                "Enrollment Date: " + student.getEnrollmentDate().format(DATE_FORMATTER),
                "",
                "Status: " + getStudentStatus(student),
                "Years Enrolled: "
                        + java.time.Period.between(student.getEnrollmentDate(), java.time.LocalDate.now()).getYears(),
                "Grade Category: " + student.getGradeCategory()
        };

        ConsoleManager.printBox(lines, ConsoleManager.PRIMARY, ConsoleManager.WHITE);
    }

    /**
     * Display comprehensive statistics in elegant table format
     */
    public static void displayStatistics(StudentStatistics stats) {
        ConsoleManager.printSectionHeader("📊 Student Statistics Overview",
                ConsoleManager.BOLD + ConsoleManager.PRIMARY);

        // Main statistics table
        displayStatisticsTable(stats);
        ConsoleManager.addMediumSpacing();

        // Performance breakdown table
        displayPerformanceTable(stats);
    }

    /**
     * Display main statistics in table format
     */
    private static void displayStatisticsTable(StudentStatistics stats) {
        String[] headers = { "Metric", "Value", "Details" };
        int[] widths = { 20, 15, 25 };

        printGenericTableHeader(headers, widths);

        // Data rows with appropriate colors
        String[][] data = {
                { "👥 Total Students", String.valueOf(stats.getTotalStudents()), "All enrolled students" },
                { "📊 Average Grade", String.format("%.2f", stats.getAverageGrade()), "Overall academic performance" },
                { "⭐ Highest Grade", String.format("%.2f", stats.getMaxGrade()), "Best performing student" },
                { "📉 Lowest Grade", String.format("%.2f", stats.getMinGrade()), "Needs attention" },
                { "🎂 Average Age", String.format("%.1f years", stats.getAverageAge()), "Student demographic" }
        };

        for (String[] row : data) {
            // Color code the value column based on content
            String[] colors = { ConsoleManager.PRIMARY, ConsoleManager.BOLD + ConsoleManager.WHITE,
                    ConsoleManager.MUTED };
            printGenericTableRow(row, widths, colors);
        }

        printGenericTableFooter(widths);
    }

    /**
     * Display performance breakdown in table format
     */
    private static void displayPerformanceTable(StudentStatistics stats) {
        ConsoleManager.printSubsectionHeader("🎯 Performance Breakdown",
                ConsoleManager.BOLD + ConsoleManager.SECONDARY);

        String[] headers = { "Category", "Count", "Percentage", "Grade Range" };
        int[] widths = { 20, 8, 12, 15 };

        printGenericTableHeader(headers, widths);

        // Calculate data
        double honorPercent = stats.getTotalStudents() > 0
                ? (double) stats.getHonorStudentsCount() / stats.getTotalStudents() * 100
                : 0.0;
        double passingPercent = stats.getTotalStudents() > 0
                ? (double) stats.getPassingStudentsCount() / stats.getTotalStudents() * 100
                : 0.0;
        double failingPercent = stats.getTotalStudents() > 0
                ? (double) stats.getFailingStudentsCount() / stats.getTotalStudents() * 100
                : 0.0;

        String[][] performanceData = {
                { "⭐ Honor Students", String.valueOf(stats.getHonorStudentsCount()),
                        String.format("%.1f%%", honorPercent), "9.0 - 10.0" },
                { "✅ Passing Students", String.valueOf(stats.getPassingStudentsCount()),
                        String.format("%.1f%%", passingPercent), "5.0 - 8.9" },
                { "⚠️ Needs Improvement", String.valueOf(stats.getFailingStudentsCount()),
                        String.format("%.1f%%", failingPercent), "0.0 - 4.9" }
        };

        String[][] rowColors = {
                { ConsoleManager.PRIMARY, ConsoleManager.SECONDARY, ConsoleManager.SECONDARY, ConsoleManager.WHITE },
                { ConsoleManager.PRIMARY, ConsoleManager.PRIMARY, ConsoleManager.PRIMARY, ConsoleManager.WHITE },
                { ConsoleManager.PRIMARY, ConsoleManager.ACCENT, ConsoleManager.ACCENT, ConsoleManager.WHITE }
        };

        for (int i = 0; i < performanceData.length; i++) {
            printGenericTableRow(performanceData[i], widths, rowColors[i]);
        }

        printGenericTableFooter(widths);
    }

    /**
     * Display percentage helper
     */
    private static void displayPercentage(int count, int total) {
        if (total > 0) {
            double percentage = (count * 100.0) / total;
            ConsoleManager.println(String.format(" (%.1f%%)", percentage), ConsoleManager.MUTED);
        } else {
            System.out.println();
        }
    }

    /**
     * Display search results with context
     */
    public static void displaySearchResults(List<Student> results, String searchTerm) {
        System.out.println();

        if (results.isEmpty()) {
            displayEmptyState("No results found", "Try adjusting your search criteria");
            return;
        }

        ConsoleManager.print("🔍 Search results for: ", ConsoleManager.MUTED);
        ConsoleManager.println("\"" + searchTerm + "\"", ConsoleManager.PRIMARY + ConsoleManager.BOLD);

        displayStudentsTable(results);
    }

    /**
     * Display empty state with helpful message
     */
    public static void displayEmptyState(String title, String message) {
        System.out.println();
        ConsoleManager.printCentered("─".repeat(50), ConsoleManager.MUTED);
        ConsoleManager.printCentered(title, ConsoleManager.MUTED + ConsoleManager.BOLD);
        ConsoleManager.printCentered(message, ConsoleManager.MUTED);
        ConsoleManager.printCentered("─".repeat(50), ConsoleManager.MUTED);
        System.out.println();
    }

    /**
     * Display loading state for operations
     */
    public static void displayLoadingState(String operation) {
        System.out.println();
        ConsoleManager.showLoading("Processing " + operation.toLowerCase(), 1000);
        System.out.println();
    }

    /**
     * Display operation result
     */
    public static void displayOperationResult(boolean success, String operation, String details) {
        System.out.println();

        if (success) {
            MenuSystem.displaySuccess(operation + " completed successfully!");
            if (details != null && !details.isEmpty()) {
                ConsoleManager.println("  " + details, ConsoleManager.MUTED);
            }
        } else {
            MenuSystem.displayError(operation + " failed!");
            if (details != null && !details.isEmpty()) {
                ConsoleManager.println("  " + details, ConsoleManager.MUTED);
            }
        }

        System.out.println();
    }

    /**
     * Display Excel operation summary
     */
    public static void displayExcelSummary(String operation, String filePath, int recordCount) {
        System.out.println();
        ConsoleManager.println("📊 Excel " + operation + " Summary", ConsoleManager.BOLD + ConsoleManager.SECONDARY);
        System.out.println();

        String[] summary = {
                "Operation: " + operation,
                "File: " + filePath,
                "Records: " + recordCount,
                "Status: Completed successfully"
        };

        ConsoleManager.printBox(summary, ConsoleManager.SECONDARY, ConsoleManager.WHITE);
    }

    /**
     * Print table header
     */
    private static void printTableHeader(String[] headers, int[] widths) {
        // Top border
        ConsoleManager.print("┌", ConsoleManager.MUTED);
        for (int i = 0; i < widths.length; i++) {
            ConsoleManager.print("─".repeat(widths[i]), ConsoleManager.MUTED);
            if (i < widths.length - 1) {
                ConsoleManager.print("┬", ConsoleManager.MUTED);
            }
        }
        ConsoleManager.println("┐", ConsoleManager.MUTED);

        // Header row
        ConsoleManager.print("│", ConsoleManager.MUTED);
        for (int i = 0; i < headers.length; i++) {
            String header = String.format("%-" + widths[i] + "s", headers[i]);
            if (header.length() > widths[i]) {
                header = header.substring(0, widths[i] - 1) + "…";
            }
            ConsoleManager.print(header, ConsoleManager.BOLD + ConsoleManager.PRIMARY);
            ConsoleManager.print("│", ConsoleManager.MUTED);
        }
        System.out.println();

        // Separator
        ConsoleManager.print("├", ConsoleManager.MUTED);
        for (int i = 0; i < widths.length; i++) {
            ConsoleManager.print("─".repeat(widths[i]), ConsoleManager.MUTED);
            if (i < widths.length - 1) {
                ConsoleManager.print("┼", ConsoleManager.MUTED);
            }
        }
        ConsoleManager.println("┤", ConsoleManager.MUTED);
    }

    /**
     * Print student data row
     */
    private static void printStudentRow(Student student, int[] widths) {
        String[] values = {
                String.valueOf(student.getId()),
                student.getName(),
                student.getEmail(),
                String.valueOf(student.getAge()),
                String.format("%.2f", student.getGrade()),
                student.getEnrollmentDate().format(DATE_FORMATTER)
        };

        ConsoleManager.print("│", ConsoleManager.MUTED);
        for (int i = 0; i < values.length; i++) {
            String value = String.format("%-" + widths[i] + "s", values[i]);
            if (value.length() > widths[i]) {
                value = value.substring(0, widths[i] - 1) + "…";
            }

            // Color coding for grades
            String style = ConsoleManager.WHITE;
            if (i == 4) { // Grade column
                double grade = student.getGrade();
                if (grade >= 9.0) {
                    style = ConsoleManager.SECONDARY; // Green for honor students
                } else if (grade < 5.0) {
                    style = ConsoleManager.DANGER; // Red for failing
                } else {
                    style = ConsoleManager.PRIMARY; // Blue for passing
                }
            }

            ConsoleManager.print(value, style);
            ConsoleManager.print("│", ConsoleManager.MUTED);
        }
        System.out.println();
    }

    /**
     * Print table footer
     */
    private static void printTableFooter(int[] widths) {
        ConsoleManager.print("└", ConsoleManager.MUTED);
        for (int i = 0; i < widths.length; i++) {
            ConsoleManager.print("─".repeat(widths[i]), ConsoleManager.MUTED);
            if (i < widths.length - 1) {
                ConsoleManager.print("┴", ConsoleManager.MUTED);
            }
        }
        ConsoleManager.println("┘", ConsoleManager.MUTED);
    }

    /**
     * Get student status with visual indicator
     */
    private static String getStudentStatus(Student student) {
        if (student.isHonorStudent()) {
            return ConsoleManager.SECONDARY + "⭐ Honor Student" + ConsoleManager.RESET;
        } else if (student.isFailingStudent()) {
            return ConsoleManager.DANGER + "⚠️ Needs Improvement" + ConsoleManager.RESET;
        } else {
            return ConsoleManager.PRIMARY + "✅ Good Standing" + ConsoleManager.RESET;
        }
    }

    // ===== ENHANCED TABLE FORMATTING UTILITIES =====

    /**
     * Print generic table header (matching student table style)
     */
    private static void printGenericTableHeader(String[] headers, int[] widths) {
        // Top border
        ConsoleManager.print("┌", ConsoleManager.MUTED);
        for (int i = 0; i < widths.length; i++) {
            ConsoleManager.print("─".repeat(widths[i]), ConsoleManager.MUTED);
            if (i < widths.length - 1) {
                ConsoleManager.print("┬", ConsoleManager.MUTED);
            }
        }
        ConsoleManager.println("┐", ConsoleManager.MUTED);

        // Header row with proper emoji handling
        ConsoleManager.print("│", ConsoleManager.MUTED);
        for (int i = 0; i < headers.length; i++) {
            String header = headers[i];

            // Calculate actual display width accounting for emojis
            int actualWidth = ConsoleManager.getDisplayWidth(header);
            int paddingNeeded = widths[i] - actualWidth;

            // Truncate if too long
            if (actualWidth > widths[i]) {
                while (ConsoleManager.getDisplayWidth(header) > widths[i] - 1 && header.length() > 0) {
                    header = header.substring(0, header.length() - 1);
                }
                header = header + "…";
                paddingNeeded = widths[i] - ConsoleManager.getDisplayWidth(header);
            }

            ConsoleManager.print(header, ConsoleManager.BOLD + ConsoleManager.PRIMARY);

            // Add padding spaces (ensure we don't add negative padding)
            for (int j = 0; j < Math.max(0, paddingNeeded); j++) {
                System.out.print(" ");
            }

            ConsoleManager.print("│", ConsoleManager.MUTED);
        }
        System.out.println();

        // Separator
        ConsoleManager.print("├", ConsoleManager.MUTED);
        for (int i = 0; i < widths.length; i++) {
            ConsoleManager.print("─".repeat(widths[i]), ConsoleManager.MUTED);
            if (i < widths.length - 1) {
                ConsoleManager.print("┼", ConsoleManager.MUTED);
            }
        }
        ConsoleManager.println("┤", ConsoleManager.MUTED);
    }

    /**
     * Print generic table row (matching student table style with proper emoji
     * handling)
     */
    private static void printGenericTableRow(String[] values, int[] widths, String[] colors) {
        ConsoleManager.print("│", ConsoleManager.MUTED);
        for (int i = 0; i < values.length; i++) {
            String value = values[i];

            // Calculate actual display width accounting for emojis
            int actualWidth = ConsoleManager.getDisplayWidth(value);
            int paddingNeeded = widths[i] - actualWidth;

            // Truncate if too long
            if (actualWidth > widths[i]) {
                // Keep truncating until it fits
                while (ConsoleManager.getDisplayWidth(value) > widths[i] - 1 && value.length() > 0) {
                    value = value.substring(0, value.length() - 1);
                }
                value = value + "…";
                paddingNeeded = widths[i] - ConsoleManager.getDisplayWidth(value);
            }

            String style = (colors != null && i < colors.length) ? colors[i] : ConsoleManager.WHITE;
            ConsoleManager.print(value, style);

            // Add padding spaces (ensure we don't add negative padding)
            for (int j = 0; j < Math.max(0, paddingNeeded); j++) {
                System.out.print(" ");
            }

            ConsoleManager.print("│", ConsoleManager.MUTED);
        }
        System.out.println();
    }

    /**
     * Print generic table footer (matching student table style)
     */
    private static void printGenericTableFooter(int[] widths) {
        ConsoleManager.print("└", ConsoleManager.MUTED);
        for (int i = 0; i < widths.length; i++) {
            ConsoleManager.print("─".repeat(widths[i]), ConsoleManager.MUTED);
            if (i < widths.length - 1) {
                ConsoleManager.print("┴", ConsoleManager.MUTED);
            }
        }
        ConsoleManager.println("┘", ConsoleManager.MUTED);
    }

    /**
     * Display age demographics in table format
     */
    public static void displayAgeDemographicsTable(List<Student> students) {
        ConsoleManager.printSectionHeader("👥 Age Demographics Analysis", ConsoleManager.BOLD + ConsoleManager.PRIMARY);

        if (students.isEmpty()) {
            displayEmptyState("No demographic data", "Add some students to see age analysis");
            return;
        }

        // Calculate age groups
        long teens = students.stream().filter(s -> s.getAge() < 20).count();
        long twenties = students.stream().filter(s -> s.getAge() >= 20 && s.getAge() < 30).count();
        long thirties = students.stream().filter(s -> s.getAge() >= 30 && s.getAge() < 40).count();
        long older = students.stream().filter(s -> s.getAge() >= 40).count();
        double avgAge = students.stream().mapToInt(Student::getAge).average().orElse(0);

        String[] headers = { "Age Group", "Count", "Percentage", "Description" };
        int[] widths = { 15, 8, 12, 25 };

        printGenericTableHeader(headers, widths);

        // Data rows
        String[][] ageData = {
                { "👶 Under 20", String.valueOf(teens),
                        String.format("%.1f%%", students.size() > 0 ? (double) teens / students.size() * 100 : 0),
                        "Traditional college age" },
                { "👤 20-29", String.valueOf(twenties),
                        String.format("%.1f%%", students.size() > 0 ? (double) twenties / students.size() * 100 : 0),
                        "Young professionals" },
                { "👨 30-39", String.valueOf(thirties),
                        String.format("%.1f%%", students.size() > 0 ? (double) thirties / students.size() * 100 : 0),
                        "Career changers" },
                { "👴 40+", String.valueOf(older),
                        String.format("%.1f%%", students.size() > 0 ? (double) older / students.size() * 100 : 0),
                        "Lifelong learners" }
        };

        String[] rowColors = { ConsoleManager.PRIMARY, ConsoleManager.WHITE, ConsoleManager.ACCENT,
                ConsoleManager.MUTED };

        for (String[] row : ageData) {
            printGenericTableRow(row, widths, rowColors);
        }

        printGenericTableFooter(widths);

        // Summary info below table
        ConsoleManager.printSummary("📊 Average Age: ", String.format("%.1f years", avgAge),
                ConsoleManager.PRIMARY, ConsoleManager.BOLD + ConsoleManager.WHITE);
    }

    /**
     * Display performance analysis in enhanced table format
     */
    public static void displayPerformanceAnalysisTable(List<Student> students) {
        ConsoleManager.printSectionHeader("📈 Detailed Performance Analysis",
                ConsoleManager.BOLD + ConsoleManager.PRIMARY);

        if (students.isEmpty()) {
            displayEmptyState("No performance data", "Add some students to see performance analysis");
            return;
        }

        // Calculate grade distribution
        long excellent = students.stream().filter(s -> s.getGrade() >= 9.0).count();
        long good = students.stream().filter(s -> s.getGrade() >= 7.0 && s.getGrade() < 9.0).count();
        long satisfactory = students.stream().filter(s -> s.getGrade() >= 5.0 && s.getGrade() < 7.0).count();
        long failing = students.stream().filter(s -> s.getGrade() < 5.0).count();

        double avgGrade = students.stream().mapToDouble(Student::getGrade).average().orElse(0);
        double maxGrade = students.stream().mapToDouble(Student::getGrade).max().orElse(0);
        double minGrade = students.stream().mapToDouble(Student::getGrade).min().orElse(0);

        String[] headers = { "Performance Level", "Count", "Percentage", "Grade Range", "Status" };
        int[] widths = { 18, 8, 12, 12, 20 };

        printGenericTableHeader(headers, widths);

        // Performance data
        String[][] performanceData = {
                { "⭐ Excellent", String.valueOf(excellent),
                        String.format("%.1f%%", students.size() > 0 ? (double) excellent / students.size() * 100 : 0),
                        "9.0 - 10.0", "Outstanding achievement" },
                { "✅ Good", String.valueOf(good),
                        String.format("%.1f%%", students.size() > 0 ? (double) good / students.size() * 100 : 0),
                        "7.0 - 8.9", "Above average" },
                { "✔️ Satisfactory", String.valueOf(satisfactory),
                        String.format("%.1f%%",
                                students.size() > 0 ? (double) satisfactory / students.size() * 100 : 0),
                        "5.0 - 6.9", "Meeting standards" },
                { "⚠️ Needs Work", String.valueOf(failing),
                        String.format("%.1f%%", students.size() > 0 ? (double) failing / students.size() * 100 : 0),
                        "0.0 - 4.9", "Requires attention" }
        };

        String[][] rowColors = {
                { ConsoleManager.PRIMARY, ConsoleManager.SECONDARY, ConsoleManager.SECONDARY, ConsoleManager.WHITE,
                        ConsoleManager.MUTED },
                { ConsoleManager.PRIMARY, ConsoleManager.PRIMARY, ConsoleManager.PRIMARY, ConsoleManager.WHITE,
                        ConsoleManager.MUTED },
                { ConsoleManager.PRIMARY, ConsoleManager.ACCENT, ConsoleManager.ACCENT, ConsoleManager.WHITE,
                        ConsoleManager.MUTED },
                { ConsoleManager.PRIMARY, ConsoleManager.DANGER, ConsoleManager.DANGER, ConsoleManager.WHITE,
                        ConsoleManager.MUTED }
        };

        for (int i = 0; i < performanceData.length; i++) {
            printGenericTableRow(performanceData[i], widths, rowColors[i]);
        }

        printGenericTableFooter(widths);

        // Summary statistics below table
        ConsoleManager.printSummary("📊 Overall Statistics: ",
                String.format("Average: %.1f | Range: %.1f - %.1f", avgGrade, minGrade, maxGrade),
                ConsoleManager.PRIMARY, ConsoleManager.BOLD + ConsoleManager.WHITE);

        // Performance indicator
        ConsoleManager.addSmallSpacing();
        if (avgGrade >= 8.0) {
            MenuSystem.displaySuccess("🎉 Overall performance is excellent! Keep up the great work!");
        } else if (avgGrade >= 6.0) {
            MenuSystem.displayInfo("👍 Overall performance is good. There's room for improvement.");
        } else {
            MenuSystem.displayWarning("⚠️ Overall performance needs attention. Consider additional support.");
        }
    }

    /**
     * Display top performers with ranking table
     */
    public static void displayTopPerformersTable(List<Student> topStudents, List<Student> honorStudents) {
        ConsoleManager.printSectionHeader("⭐ Top Performers Ranking", ConsoleManager.BOLD + ConsoleManager.SECONDARY);

        if (honorStudents.isEmpty() && topStudents.isEmpty()) {
            displayEmptyState("No performance data", "Add some students to see top performers");
            return;
        }

        // Honor students section
        if (!honorStudents.isEmpty()) {
            ConsoleManager.printCentered("🏆 Honor Students (Grade ≥ 9.0)",
                    ConsoleManager.BOLD + ConsoleManager.SECONDARY);
            System.out.println();

            String[] headers = { "Rank", "Name", "Grade", "Age", "Email" };
            int[] widths = { 6, 25, 8, 5, 35 };

            printGenericTableHeader(headers, widths);

            // Sort honor students by grade (descending)
            honorStudents.sort((s1, s2) -> Double.compare(s2.getGrade(), s1.getGrade()));

            String[] rowColors = { ConsoleManager.ACCENT, ConsoleManager.WHITE, ConsoleManager.SECONDARY,
                    ConsoleManager.WHITE, ConsoleManager.MUTED };

            for (int i = 0; i < honorStudents.size(); i++) {
                Student student = honorStudents.get(i);
                String[] row = {
                        String.format("#%d", i + 1),
                        student.getName(),
                        String.format("%.2f", student.getGrade()),
                        String.valueOf(student.getAge()),
                        student.getEmail()
                };
                printGenericTableRow(row, widths, rowColors);
            }

            printGenericTableFooter(widths);
            System.out.println();
        }

        // Top 10 performers section
        if (!topStudents.isEmpty()) {
            ConsoleManager.printCentered("🎯 Top 10 Students by Grade", ConsoleManager.BOLD + ConsoleManager.PRIMARY);
            System.out.println();

            String[] headers = { "Rank", "Name", "Grade", "Age", "Performance Level" };
            int[] widths = { 6, 25, 8, 5, 20 };

            printGenericTableHeader(headers, widths);

            for (int i = 0; i < topStudents.size(); i++) {
                Student student = topStudents.get(i);
                String performanceLevel;
                String gradeColor;

                if (student.getGrade() >= 9.0) {
                    performanceLevel = "⭐ Excellent";
                    gradeColor = ConsoleManager.SECONDARY;
                } else if (student.getGrade() >= 7.0) {
                    performanceLevel = "✅ Good";
                    gradeColor = ConsoleManager.PRIMARY;
                } else {
                    performanceLevel = "✔️ Satisfactory";
                    gradeColor = ConsoleManager.ACCENT;
                }

                String[] row = {
                        String.format("#%d", i + 1),
                        student.getName(),
                        String.format("%.2f", student.getGrade()),
                        String.valueOf(student.getAge()),
                        performanceLevel
                };

                String[] rowColors = { ConsoleManager.ACCENT, ConsoleManager.WHITE, gradeColor,
                        ConsoleManager.WHITE, gradeColor };

                printGenericTableRow(row, widths, rowColors);
            }

            printGenericTableFooter(widths);
        }
    }
}
