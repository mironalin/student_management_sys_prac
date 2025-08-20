package ro.***REMOVED***.alinmiron.infrastructure.excel;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ro.***REMOVED***.alinmiron.domain.Student;
import ro.***REMOVED***.alinmiron.domain.exceptions.InvalidStudentDataException;

/**
 * Infrastructure class for reading Excel files and parsing student data.
 * Uses Apache POI for Excel file operations.
 */
public class ExcelReader {
    private static final Logger logger = LoggerFactory.getLogger(ExcelReader.class);
    private static final DateTimeFormatter[] SUPPORTED_DATE_FORMATS = {
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("dd-MM-yyyy"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("MM/dd/yyyy")
    };

    /**
     * Reads students from an Excel file
     * 
     * @param filePath Path to the Excel file
     * @return ImportResult containing successful imports and validation errors
     * @throws IOException if file reading fails
     */
    public ImportResult readStudentsFromExcel(String filePath) throws IOException {
        logger.info("Reading students from Excel file: {}", filePath);

        ImportResult result = new ImportResult();

        try (FileInputStream fis = new FileInputStream(filePath);
                Workbook workbook = new XSSFWorkbook(fis)) {

            // Try to find the main data sheet
            Sheet sheet = findDataSheet(workbook);
            if (sheet == null) {
                result.addError(0, "No valid data sheet found in Excel file");
                return result;
            }

            logger.info("Processing sheet: {}", sheet.getSheetName());

            // Find and parse header row
            Map<String, Integer> columnMapping = findHeaderRow(sheet);
            if (columnMapping.isEmpty()) {
                result.addError(0, "No valid header row found in Excel file");
                return result;
            }

            // Process data rows
            processDataRows(sheet, columnMapping, result);

        } catch (Exception e) {
            logger.error("Error reading Excel file: {}", filePath, e);
            result.addError(0, "Failed to read Excel file: " + e.getMessage());
        }

        logger.info("Excel import completed. Successful: {}, Errors: {}",
                result.getSuccessfulStudents().size(), result.getErrors().size());

        return result;
    }

    /**
     * Finds the main data sheet (looks for "Student Data" first, then first sheet)
     */
    private Sheet findDataSheet(Workbook workbook) {
        // Try to find "Student Data" sheet first (from our exports)
        Sheet dataSheet = workbook.getSheet("Student Data");
        if (dataSheet != null) {
            return dataSheet;
        }

        // Try first sheet
        if (workbook.getNumberOfSheets() > 0) {
            return workbook.getSheetAt(0);
        }

        return null;
    }

    /**
     * Finds the header row and creates column mapping
     */
    private Map<String, Integer> findHeaderRow(Sheet sheet) {
        DataFormatter dataFormatter = new DataFormatter();

        // Check first 10 rows for header
        for (int rowIndex = 0; rowIndex <= Math.min(10, sheet.getLastRowNum()); rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            if (row == null)
                continue;

            Map<String, Integer> mapping = new HashMap<>();
            boolean foundValidHeader = false;

            for (Cell cell : row) {
                String cellValue = dataFormatter.formatCellValue(cell).trim().toLowerCase();

                // Map known column headers (flexible matching)
                if (cellValue.contains("name") && !cellValue.contains("file")) {
                    mapping.put("name", cell.getColumnIndex());
                    foundValidHeader = true;
                } else if (cellValue.contains("email")) {
                    mapping.put("email", cell.getColumnIndex());
                    foundValidHeader = true;
                } else if (cellValue.contains("age")) {
                    mapping.put("age", cell.getColumnIndex());
                    foundValidHeader = true;
                } else if (cellValue.contains("grade") && !cellValue.contains("category")) {
                    mapping.put("grade", cell.getColumnIndex());
                    foundValidHeader = true;
                } else if (cellValue.contains("enrollment") || cellValue.contains("date")) {
                    mapping.put("enrollmentDate", cell.getColumnIndex());
                    foundValidHeader = true;
                }
            }

            // We need at least name, email, age, and grade to proceed
            if (foundValidHeader && mapping.containsKey("name") && mapping.containsKey("email")) {
                logger.info("Found header row at index {} with columns: {}", rowIndex, mapping.keySet());
                return mapping;
            }
        }

        logger.warn("No valid header row found in Excel file");
        return new HashMap<>();
    }

    /**
     * Processes data rows and converts them to Student objects
     */
    private void processDataRows(Sheet sheet, Map<String, Integer> columnMapping, ImportResult result) {
        DataFormatter dataFormatter = new DataFormatter();

        // Find where data starts (after header row)
        int startRow = findDataStartRow(sheet, columnMapping);

        for (int rowIndex = startRow; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            if (row == null || isEmptyRow(row)) {
                continue; // Skip empty rows
            }

            try {
                Student student = parseStudentFromRow(row, columnMapping, dataFormatter);
                if (student != null) {
                    result.addSuccessfulStudent(student);
                    logger.debug("Successfully parsed student: {}", student.getEmail());
                }
            } catch (Exception e) {
                String error = "Row " + (rowIndex + 1) + ": " + e.getMessage();
                result.addError(rowIndex + 1, error);
                logger.debug("Error parsing row {}: {}", rowIndex + 1, e.getMessage());
            }
        }
    }

    /**
     * Finds where data rows start (after header)
     */
    private int findDataStartRow(Sheet sheet, Map<String, Integer> columnMapping) {
        DataFormatter dataFormatter = new DataFormatter();
        // Find the header row first
        for (int rowIndex = 0; rowIndex <= Math.min(10, sheet.getLastRowNum()); rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            if (row != null) {
                // Check if this looks like the header row
                for (Cell cell : row) {
                    String cellValue = dataFormatter.formatCellValue(cell).trim().toLowerCase();
                    if (cellValue.contains("name") || cellValue.contains("email")) {
                        return rowIndex + 1; // Data starts after header
                    }
                }
            }
        }
        return 1; // Default to row 1 if header not found clearly
    }

    /**
     * Checks if a row is empty or only contains whitespace
     */
    private boolean isEmptyRow(Row row) {
        DataFormatter dataFormatter = new DataFormatter();
        for (Cell cell : row) {
            if (cell != null) {
                String cellValue = dataFormatter.formatCellValue(cell).trim();
                if (!cellValue.isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Parses a single row into a Student object
     */
    private Student parseStudentFromRow(Row row, Map<String, Integer> columnMapping, DataFormatter dataFormatter) {
        // Extract required fields
        String name = getCellValueAsString(row, columnMapping, "name", dataFormatter);
        String email = getCellValueAsString(row, columnMapping, "email", dataFormatter);

        // Validate required fields
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidStudentDataException("Name is required");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new InvalidStudentDataException("Email is required");
        }

        // Parse age
        int age;
        try {
            String ageStr = getCellValueAsString(row, columnMapping, "age", dataFormatter);
            age = Integer.parseInt(ageStr.trim());
        } catch (Exception e) {
            throw new InvalidStudentDataException("Invalid age format");
        }

        // Parse grade
        double grade;
        try {
            String gradeStr = getCellValueAsString(row, columnMapping, "grade", dataFormatter);
            grade = Double.parseDouble(gradeStr.trim());
        } catch (Exception e) {
            throw new InvalidStudentDataException("Invalid grade format");
        }

        // Parse enrollment date (optional, default to current date if not provided)
        LocalDate enrollmentDate = LocalDate.now();
        if (columnMapping.containsKey("enrollmentDate")) {
            String dateStr = getCellValueAsString(row, columnMapping, "enrollmentDate", dataFormatter);
            if (dateStr != null && !dateStr.trim().isEmpty()) {
                enrollmentDate = parseDate(dateStr.trim());
            }
        }

        // Create and return student (ID will be set when saved to database)
        return new Student(name.trim(), email.trim(), age, enrollmentDate, grade);
    }

    /**
     * Gets cell value as string with null safety
     */
    private String getCellValueAsString(Row row, Map<String, Integer> columnMapping, String column,
            DataFormatter dataFormatter) {
        Integer columnIndex = columnMapping.get(column);
        if (columnIndex == null) {
            return null;
        }

        Cell cell = row.getCell(columnIndex);
        if (cell == null) {
            return null;
        }

        return dataFormatter.formatCellValue(cell);
    }

    /**
     * Parses date from string using multiple supported formats
     */
    private LocalDate parseDate(String dateStr) {
        for (DateTimeFormatter formatter : SUPPORTED_DATE_FORMATS) {
            try {
                return LocalDate.parse(dateStr, formatter);
            } catch (DateTimeParseException e) {
                // Try next format
            }
        }

        // If no format worked, throw exception
        throw new InvalidStudentDataException("Invalid date format: " + dateStr +
                ". Supported formats: dd/MM/yyyy, dd-MM-yyyy, yyyy-MM-dd, MM/dd/yyyy");
    }

    /**
     * Import result container
     */
    public static class ImportResult {
        private final List<Student> successfulStudents = new ArrayList<>();
        private final List<ImportError> errors = new ArrayList<>();

        public void addSuccessfulStudent(Student student) {
            successfulStudents.add(student);
        }

        public void addError(int rowNumber, String message) {
            errors.add(new ImportError(rowNumber, message));
        }

        public List<Student> getSuccessfulStudents() {
            return new ArrayList<>(successfulStudents);
        }

        public List<ImportError> getErrors() {
            return new ArrayList<>(errors);
        }

        public boolean hasErrors() {
            return !errors.isEmpty();
        }

        public boolean isSuccessful() {
            return !successfulStudents.isEmpty();
        }

        public String getSummary() {
            return String.format("Import Summary: %d successful, %d errors",
                    successfulStudents.size(), errors.size());
        }
    }

    /**
     * Import error container
     */
    public static class ImportError {
        private final int rowNumber;
        private final String message;

        public ImportError(int rowNumber, String message) {
            this.rowNumber = rowNumber;
            this.message = message;
        }

        public int getRowNumber() {
            return rowNumber;
        }

        public String getMessage() {
            return message;
        }

        @Override
        public String toString() {
            return String.format("Row %d: %s", rowNumber, message);
        }
    }
}
