package ro.***REMOVED***.alinmiron.infrastructure.excel;

import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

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
     * Auto-sizes columns for better readability
     */
    private void autoSizeColumns(Sheet sheet, int numberOfColumns) {
        for (int i = 0; i < numberOfColumns; i++) {
            sheet.autoSizeColumn(i);
            // Add a bit of extra width for padding
            sheet.setColumnWidth(i, sheet.getColumnWidth(i) + 256);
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
}
