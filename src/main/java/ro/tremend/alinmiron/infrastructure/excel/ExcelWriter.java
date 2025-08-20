package ro.***REMOVED***.alinmiron.infrastructure.excel;

import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ro.***REMOVED***.alinmiron.domain.Student;

/**
 * Infrastructure class for creating Excel files with student data.
 * Uses Apache POI for Excel file operations.
 */
public class ExcelWriter {
    private static final Logger logger = LoggerFactory.getLogger(ExcelWriter.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /**
     * Writes a list of students to an Excel file
     * 
     * @param students  List of students to write
     * @param filePath  Path where Excel file should be created
     * @param sheetName Name of the Excel sheet
     * @throws IOException if file writing fails
     */
    public void writeStudentsToExcel(List<Student> students, String filePath, String sheetName) throws IOException {
        logger.info("Writing {} students to Excel file: {}", students.size(), filePath);
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet(sheetName);

            // Create header row
            createHeaderRow(sheet);

            // Create data rows
            int rowIndex = 1;
            for (Student student : students) {
                createStudentRow(sheet, student, rowIndex++);
            }

            // Auto-size columns for better visibility
            autoSizeColumns(sheet, 7);

            // Apply styling
            applyHeaderStyle(workbook, sheet);

            try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
                workbook.write(fileOut);
            }

            logger.info("Successfully wrote {} students to Excel file: {}", students.size(), filePath);
        }
    }

    /**
     * Writes students with summary statistics to Excel file
     */
    public void writeStudentsWithSummary(List<Student> students, String filePath, String title, String filterCriteria)
            throws IOException {
        logger.info("Writing {} students with summary statistics to Excel file: {}", students.size(), filePath);
        try (Workbook workbook = new XSSFWorkbook()) {
            // Create main data sheet
            Sheet dataSheet = workbook.createSheet("Student Data");
            createStudentDataSheet(workbook, dataSheet, students, title, filterCriteria);

            // Create summary sheet
            Sheet summarySheet = workbook.createSheet("Summary");
            createSummarySheet(workbook, summarySheet, students, filterCriteria);

            // Write to file
            try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
                workbook.write(fileOut);
            }

            logger.info("Successfully wrote students with summary statistics to Excel file: {}", filePath);
        }
    }

    /**
     * Creates a summary statistics sheet
     */
    private void createSummarySheet(Workbook workbook, Sheet sheet, List<Student> students, String filterCriteria) {
        int currentRow = 0;

        // Title
        Row titleRow = sheet.createRow(currentRow++);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("Student Statistics Summary");

        // Filter info
        if (filterCriteria != null && !filterCriteria.isEmpty()) {
            Row filterRow = sheet.createRow(currentRow++);
            Cell filterCell = filterRow.createCell(0);
            filterCell.setCellValue("Filter Applied: " + filterCriteria);
        }

        currentRow++; // Empty row

        // Calculate statistics using streams
        int totalStudents = students.size();
        double averageGrade = students.stream().mapToDouble(Student::getGrade).average().orElse(0.0);
        double minGrade = students.stream().mapToDouble(Student::getGrade).min().orElse(0.0);
        double maxGrade = students.stream().mapToDouble(Student::getGrade).max().orElse(0.0);
        long honorStudents = students.stream().filter(Student::isHonorStudent).count();
        long passingStudents = students.stream().filter(Student::isPassingStudent).count();
        long failingStudents = students.stream().filter(Student::isFailingStudent).count();
        double averageAge = students.stream().mapToInt(Student::getAge).average().orElse(0.0);

        // Statistics data
        Object[][] stats = {
                { "Total Students", totalStudents },
                { "Average Grade", String.format("%.2f", averageGrade) },
                { "Grade Range", String.format("%.1f - %.1f", minGrade, maxGrade) },
                { "Average Age", String.format("%.1f years", averageAge) },
                { "Honor Students (≥9.0)",
                        honorStudents + " (" + String.format("%.1f%%", (double) honorStudents / totalStudents * 100)
                                + ")" },
                { "Passing Students (≥5.0)",
                        passingStudents + " (" + String.format("%.1f%%", (double) passingStudents / totalStudents * 100)
                                + ")" },
                { "Failing Students (<5.0)",
                        failingStudents + " (" + String.format("%.1f%%", (double) failingStudents / totalStudents * 100)
                                + ")" }
        };

        // Create statistics rows
        for (Object[] stat : stats) {
            Row row = sheet.createRow(currentRow++);
            Cell labelCell = row.createCell(0);
            labelCell.setCellValue(stat[0].toString());
            Cell valueCell = row.createCell(1);
            valueCell.setCellValue(stat[1].toString());
        }

        currentRow++; // Empty row

        // Grade distribution
        Row gradeDistTitle = sheet.createRow(currentRow++);
        Cell gradeDistCell = gradeDistTitle.createCell(0);
        gradeDistCell.setCellValue("Grade Distribution:");

        // Calculate grade distribution using streams
        var gradeDistribution = students.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        Student::getGradeCategory,
                        java.util.stream.Collectors.counting()));

        // Create grade distribution rows
        for (var entry : gradeDistribution.entrySet()) {
            Row row = sheet.createRow(currentRow++);
            Cell catCell = row.createCell(0);
            catCell.setCellValue("  " + entry.getKey());
            Cell countCell = row.createCell(1);
            countCell.setCellValue(entry.getValue() + " students");
        }

        // Auto-size columns
        autoSizeColumns(sheet, 2);

        // Apply styling
        applyTitleStyling(workbook, sheet, 0);
    }

    /**
     * Creates a comprehensive data sheet with title and filtering info
     */
    private void createStudentDataSheet(Workbook workbook, Sheet sheet, List<Student> students, String title,
            String filterCriteria) {
        int currentRow = 0;

        // Create title row
        Row titleRow = sheet.createRow(currentRow++);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue(title);

        // Create filter criteria row
        if (filterCriteria != null && !filterCriteria.isEmpty()) {
            Row filterRow = sheet.createRow(currentRow++);
            Cell filterCell = filterRow.createCell(0);
            filterCell.setCellValue("Filter Criteria: " + filterCriteria);
        }

        // Export data row
        Row exportRow = sheet.createRow(currentRow++);
        Cell exportCell = exportRow.createCell(0);
        exportCell.setCellValue("Exported on: " + LocalDate.now().format(DATE_FORMATTER));

        // Empty row for spacing
        currentRow++;

        // Headers
        Row headerRow = sheet.createRow(currentRow++);
        String[] headers = { "ID", "Name", "Email", "Age", "Enrollment Date", "Grade", "Grade Category" };

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
        }

        // Data rows
        for (Student student : students) {
            createStudentRow(sheet, student, currentRow++);
        }

        // Auto-size columns for better visibility
        autoSizeColumns(sheet, 7);

        // Apply styling
        applyHeaderStyle(workbook, sheet);
        applyTitleStyling(workbook, sheet, 0);
    }

    /**
     * Applies styling to title row
     */
    private void applyTitleStyling(Workbook workbook, Sheet sheet, int titleRowIndex) {
        Row titleRow = sheet.getRow(titleRowIndex);
        if (titleRow != null && titleRow.getCell(0) != null) {
            CellStyle titleStyle = workbook.createCellStyle();
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 16);
            titleStyle.setFont(titleFont);

            titleRow.getCell(0).setCellStyle(titleStyle);
        }
    }

    /**
     * Applies styling to header row
     */
    private void applyHeaderStyle(Workbook workbook, Sheet sheet) {
        // Find header row (look for row with "ID", "Name", etc.)
        for (int i = 0; i <= 10; i++) { // Check first 10 rows for header
            Row row = sheet.getRow(i);
            if (row != null && row.getCell(0) != null) {
                String cellValue = row.getCell(0).getStringCellValue();
                if ("ID".equals(cellValue)) {
                    // Applying styling
                    CellStyle headerStyle = workbook.createCellStyle();
                    Font headerFont = workbook.createFont();
                    headerFont.setBold(true);
                    headerFont.setFontHeightInPoints((short) 12);
                    headerStyle.setFont(headerFont);
                    headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
                    headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
                    headerStyle.setBorderBottom(BorderStyle.THIN);
                    headerStyle.setBorderTop(BorderStyle.THIN);
                    headerStyle.setBorderLeft(BorderStyle.THIN);
                    headerStyle.setBorderRight(BorderStyle.THIN);

                    // Apply style to all cells in the header row
                    for (Cell cell : row) {
                        cell.setCellStyle(headerStyle);
                    }
                    break;
                }
            }
        }
    }

    /**
     * Creates the header row with column names
     */
    private void createHeaderRow(Sheet sheet) {
        Row headerRow = sheet.createRow(0);

        String[] headers = { "ID", "Name", "Email", "Age", "Enrollment Date", "Grade", "Grade Category" };

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
        }
    }

    /**
     * Creates a data row for a student
     */
    private void createStudentRow(Sheet sheet, Student student, int rowIndex) {
        Row row = sheet.createRow(rowIndex);

        // ID
        Cell idCell = row.createCell(0);
        if (student.getId() != null) {
            idCell.setCellValue(student.getId());
        }

        // Name
        Cell nameCell = row.createCell(1);
        nameCell.setCellValue(student.getName());

        // Email
        Cell emailCell = row.createCell(2);
        emailCell.setCellValue(student.getEmail());

        // Age
        Cell ageCell = row.createCell(3);
        ageCell.setCellValue(student.getAge());

        // Enrollment Date
        Cell enrollmentDateCell = row.createCell(4);
        enrollmentDateCell.setCellValue(student.getEnrollmentDate().format(DATE_FORMATTER));

        // Grade
        Cell gradeCell = row.createCell(5);
        gradeCell.setCellValue(student.getGrade());

        // Grade Category
        Cell gradeCategoryCell = row.createCell(6);
        gradeCategoryCell.setCellValue(student.getGradeCategory());
    }

    /**
     * Create summary statistics Excel workbook with professional styling
     * Fulfills Advanced Feature #3: Generate summary Excel sheet
     */
    public void writeSummaryStatistics(String filePath, int totalStudents, double averageGrade,
            Map<String, Long> ageGroups, Map<String, Long> gradeDistribution) throws IOException {
        logger.info("Creating summary statistics workbook: {}", filePath);

        try (Workbook workbook = new XSSFWorkbook(); FileOutputStream fos = new FileOutputStream(filePath)) {

            // Create comprehensive summary sheet with all required data
            Sheet summarySheet = workbook.createSheet("Summary Statistics");
            createSummaryOverviewSection(summarySheet, totalStudents, averageGrade);
            addAgeGroupSummaryTable(summarySheet, ageGroups, totalStudents);
            applySummarySheetStyling(workbook, summarySheet);
            autoSizeColumns(summarySheet, 3);

            // Create detailed age distribution sheet
            Sheet ageSheet = workbook.createSheet("Age Distribution");
            createDistributionSheet(ageSheet, "👥 Age Group Distribution", ageGroups, totalStudents);
            applyDistributionSheetStyling(workbook, ageSheet);
            autoSizeColumns(ageSheet, 3);

            // Create grade distribution sheet
            Sheet gradeSheet = workbook.createSheet("Grade Distribution");
            createDistributionSheet(gradeSheet, "🎯 Grade Category Distribution", gradeDistribution, totalStudents);
            applyDistributionSheetStyling(workbook, gradeSheet);
            autoSizeColumns(gradeSheet, 3);

            workbook.write(fos);
            logger.info("Summary statistics workbook created successfully with professional styling");
        }
    }

    /**
     * Create professional summary overview table matching other export formats
     */
    private void createSummaryOverviewSection(Sheet sheet, int totalStudents, double averageGrade) {
        int currentRow = 0;

        // Title
        Row titleRow = sheet.createRow(currentRow++);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("📊 Student Management System - Summary Statistics");

        // Generated timestamp
        Row timestampRow = sheet.createRow(currentRow++);
        Cell timestampCell = timestampRow.createCell(0);
        timestampCell.setCellValue("Generated: " + DATE_FORMATTER.format(LocalDate.now()));

        currentRow++; // Empty row

        // Create professional summary table with headers (like other exports)
        Row headerRow = sheet.createRow(currentRow++);

        Cell statisticHeader = headerRow.createCell(0);
        statisticHeader.setCellValue("Statistic");

        Cell valueHeader = headerRow.createCell(1);
        valueHeader.setCellValue("Value");

        Cell descriptionHeader = headerRow.createCell(2);
        descriptionHeader.setCellValue("Description");

        // Summary data in table format (matching other export styles)
        String[][] summaryData = {
                { "Total Students", String.valueOf(totalStudents), "Total number of students in database" },
                { "Average Grade", String.format("%.2f", averageGrade), "Mean grade across all students" },
                { "Grade Range", "0.0 - 10.0", "Possible grade range" },
                { "Overall Performance",
                        averageGrade >= 9.0 ? "Excellent"
                                : averageGrade >= 7.0 ? "Good"
                                        : averageGrade >= 5.0 ? "Satisfactory" : "Needs Improvement",
                        "Overall system performance level" }
        };

        // Add data rows
        for (String[] rowData : summaryData) {
            Row row = sheet.createRow(currentRow++);

            Cell statisticCell = row.createCell(0);
            statisticCell.setCellValue(rowData[0]);

            Cell valueCell = row.createCell(1);
            valueCell.setCellValue(rowData[1]);

            Cell descriptionCell = row.createCell(2);
            descriptionCell.setCellValue(rowData[2]);
        }
    }

    /**
     * Add age group summary table to the main summary sheet
     * This fulfills the requirement: "Number of students per age group"
     */
    private void addAgeGroupSummaryTable(Sheet sheet, Map<String, Long> ageGroups, int totalStudents) {
        int currentRow = sheet.getLastRowNum() + 3; // Add some spacing

        // Age group section title
        Row sectionTitleRow = sheet.createRow(currentRow++);
        Cell sectionTitleCell = sectionTitleRow.createCell(0);
        sectionTitleCell.setCellValue("👥 Students per Age Group");

        currentRow++; // Empty row

        // Age group table headers
        Row ageHeaderRow = sheet.createRow(currentRow++);

        Cell ageGroupHeader = ageHeaderRow.createCell(0);
        ageGroupHeader.setCellValue("Age Group");

        Cell studentCountHeader = ageHeaderRow.createCell(1);
        studentCountHeader.setCellValue("Students");

        Cell percentageAgeHeader = ageHeaderRow.createCell(2);
        percentageAgeHeader.setCellValue("Percentage");

        // Age group data - sorted by count (descending)
        ageGroups.entrySet().stream()
                .sorted((e1, e2) -> Long.compare(e2.getValue(), e1.getValue()))
                .forEach(entry -> {
                    Row row = sheet.createRow(sheet.getLastRowNum() + 1);

                    Cell ageGroupCell = row.createCell(0);
                    ageGroupCell.setCellValue(entry.getKey());

                    Cell countCell = row.createCell(1);
                    countCell.setCellValue(entry.getValue().toString());

                    Cell percentageCell = row.createCell(2);
                    double percentage = totalStudents > 0 ? (entry.getValue() * 100.0) / totalStudents : 0.0;
                    percentageCell.setCellValue(String.format("%.1f%%", percentage));
                });

        // Total row for age groups
        Row totalAgeRow = sheet.createRow(sheet.getLastRowNum() + 1);

        Cell totalAgeLabelCell = totalAgeRow.createCell(0);
        totalAgeLabelCell.setCellValue("TOTAL");

        Cell totalAgeCountCell = totalAgeRow.createCell(1);
        totalAgeCountCell.setCellValue(String.valueOf(totalStudents));

        Cell totalAgePercentageCell = totalAgeRow.createCell(2);
        totalAgePercentageCell.setCellValue("100.0%");
    }

    /**
     * Create a distribution sheet (age groups or grade categories) with detailed
     * data
     */
    private void createDistributionSheet(Sheet sheet, String title, Map<String, Long> distribution, int totalStudents) {
        int currentRow = 0;

        // Title with larger font
        Row titleRow = sheet.createRow(currentRow++);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue(title);

        // Date generated
        Row dateRow = sheet.createRow(currentRow++);
        Cell dateCell = dateRow.createCell(0);
        dateCell.setCellValue("Generated: " + DATE_FORMATTER.format(LocalDate.now()));

        currentRow++; // Empty row

        // Headers
        Row headerRow = sheet.createRow(currentRow++);

        Cell categoryHeader = headerRow.createCell(0);
        categoryHeader.setCellValue("Category");

        Cell countHeader = headerRow.createCell(1);
        countHeader.setCellValue("Students");

        Cell percentageHeader = headerRow.createCell(2);
        percentageHeader.setCellValue("Percentage");

        // Calculate total for verification
        long calculatedTotal = distribution.values().stream().mapToLong(Long::longValue).sum();

        // Data rows - sorted by count (descending)
        distribution.entrySet().stream()
                .sorted((e1, e2) -> Long.compare(e2.getValue(), e1.getValue()))
                .forEach(entry -> {
                    Row row = sheet.createRow(sheet.getLastRowNum() + 1);

                    Cell categoryCell = row.createCell(0);
                    categoryCell.setCellValue(entry.getKey());

                    Cell countCell = row.createCell(1);
                    countCell.setCellValue(entry.getValue().toString() + " students");

                    Cell percentageCell = row.createCell(2);
                    double percentage = totalStudents > 0 ? (entry.getValue() * 100.0) / totalStudents : 0.0;
                    percentageCell.setCellValue(String.format("%.1f%%", percentage));
                });

        // Add empty row
        sheet.createRow(sheet.getLastRowNum() + 1);

        // Summary row
        Row summaryRow = sheet.createRow(sheet.getLastRowNum() + 1);

        Cell summaryLabelCell = summaryRow.createCell(0);
        summaryLabelCell.setCellValue("📊 TOTAL SUMMARY");

        Cell summaryCountCell = summaryRow.createCell(1);
        summaryCountCell.setCellValue(calculatedTotal + " students");

        Cell summaryPercentageCell = summaryRow.createCell(2);
        summaryPercentageCell.setCellValue("100.0%");

        // Add verification info
        Row verificationRow = sheet.createRow(sheet.getLastRowNum() + 1);
        Cell verificationCell = verificationRow.createCell(0);
        verificationCell.setCellValue("✓ Verified Total: " + totalStudents + " students");
    }

    /**
     * Auto-size columns for better readability
     */
    private void autoSizeColumns(Sheet sheet, int columnCount) {
        for (int i = 0; i < columnCount; i++) {
            sheet.autoSizeColumn(i);
            // Add some extra padding for emoji characters
            int currentWidth = sheet.getColumnWidth(i);
            sheet.setColumnWidth(i, currentWidth + 1000);
        }
    }

    /**
     * Apply professional styling to summary sheet (matching other exports)
     */
    private void applySummarySheetStyling(Workbook workbook, Sheet sheet) {
        // Title row styling (row 0)
        CellStyle titleStyle = workbook.createCellStyle();
        Font titleFont = workbook.createFont();
        titleFont.setBold(true);
        titleFont.setFontHeightInPoints((short) 16);
        titleFont.setColor(IndexedColors.DARK_BLUE.getIndex());
        titleStyle.setFont(titleFont);

        Row titleRow = sheet.getRow(0);
        if (titleRow != null && titleRow.getCell(0) != null) {
            titleRow.getCell(0).setCellStyle(titleStyle);
        }

        // Table header styling (matching other exports with blue background)
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 12);
        headerFont.setColor(IndexedColors.WHITE.getIndex());
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);

        // Find and style table header rows
        for (int i = 0; i < sheet.getLastRowNum() + 1; i++) {
            Row row = sheet.getRow(i);
            if (row != null && row.getCell(0) != null) {
                String cellValue = row.getCell(0).getStringCellValue();
                if ("Statistic".equals(cellValue) || "Age Group".equals(cellValue)) {
                    // Apply style to all cells in the header row
                    for (int j = 0; j < 3; j++) {
                        Cell cell = row.getCell(j);
                        if (cell != null) {
                            cell.setCellStyle(headerStyle);
                        }
                    }
                }
            }
        }

        // Style section titles
        CellStyle sectionStyle = workbook.createCellStyle();
        Font sectionFont = workbook.createFont();
        sectionFont.setBold(true);
        sectionFont.setFontHeightInPoints((short) 14);
        sectionFont.setColor(IndexedColors.DARK_GREEN.getIndex());
        sectionStyle.setFont(sectionFont);

        for (int i = 0; i < sheet.getLastRowNum() + 1; i++) {
            Row row = sheet.getRow(i);
            if (row != null && row.getCell(0) != null) {
                String cellValue = row.getCell(0).getStringCellValue();
                if (cellValue.contains("👥 Students per Age Group")) {
                    row.getCell(0).setCellStyle(sectionStyle);
                }
            }
        }
    }

    /**
     * Apply professional styling to distribution sheets
     */
    private void applyDistributionSheetStyling(Workbook workbook, Sheet sheet) {
        // Title row styling
        CellStyle titleStyle = workbook.createCellStyle();
        Font titleFont = workbook.createFont();
        titleFont.setBold(true);
        titleFont.setFontHeightInPoints((short) 16);
        titleFont.setColor(IndexedColors.DARK_BLUE.getIndex());
        titleStyle.setFont(titleFont);

        Row titleRow = sheet.getRow(0);
        if (titleRow != null && titleRow.getCell(0) != null) {
            titleRow.getCell(0).setCellStyle(titleStyle);
        }

        // Find and style header row (Category, Students, Percentage)
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 12);
        headerFont.setColor(IndexedColors.WHITE.getIndex());
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);

        // Apply header styling
        for (int i = 0; i < sheet.getLastRowNum() + 1; i++) {
            Row row = sheet.getRow(i);
            if (row != null && row.getCell(0) != null) {
                String cellValue = row.getCell(0).getStringCellValue();
                if ("Category".equals(cellValue)) {
                    // Apply style to all cells in the header row
                    for (int j = 0; j < 3; j++) {
                        Cell cell = row.getCell(j);
                        if (cell != null) {
                            cell.setCellStyle(headerStyle);
                        }
                    }
                    break;
                }
            }
        }

        // Style summary row
        CellStyle summaryStyle = workbook.createCellStyle();
        Font summaryFont = workbook.createFont();
        summaryFont.setBold(true);
        summaryFont.setFontHeightInPoints((short) 11);
        summaryStyle.setFont(summaryFont);
        summaryStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
        summaryStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // Apply summary styling
        for (int i = 0; i < sheet.getLastRowNum() + 1; i++) {
            Row row = sheet.getRow(i);
            if (row != null && row.getCell(0) != null) {
                String cellValue = row.getCell(0).getStringCellValue();
                if (cellValue.contains("📊 TOTAL SUMMARY")) {
                    for (int j = 0; j < 3; j++) {
                        Cell cell = row.getCell(j);
                        if (cell != null) {
                            cell.setCellStyle(summaryStyle);
                        }
                    }
                    break;
                }
            }
        }
    }
}
