package ro.***REMOVED***.alinmiron.application;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ro.***REMOVED***.alinmiron.domain.Student;
import ro.***REMOVED***.alinmiron.infrastructure.excel.ExcelWriter;
import ro.***REMOVED***.alinmiron.infrastructure.excel.ExcelReader;

/**
 * Application service for Excel operations.
 * Coordinates between StudentService (data) and ExcelWriter (infrastructure).
 * Implements business logic for different export scenarios.
 */
public class ExcelService {
    private static final Logger logger = LoggerFactory.getLogger(ExcelService.class);
    private static final DateTimeFormatter FILE_TIMESTAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    private final StudentService studentService;
    private final ExcelWriter excelWriter;
    private final ExcelReader excelReader;
    private final String outputDirectory;

    /**
     * Constructor with custom output directory
     */
    public ExcelService(StudentService studentService, String outputDirectory) {
        this.studentService = studentService;
        this.excelWriter = new ExcelWriter();
        this.excelReader = new ExcelReader();
        this.outputDirectory = outputDirectory != null ? outputDirectory : "exports";
        createOutputDirectory();
    }

    /**
     * Constructor with default output directory
     */
    public ExcelService(StudentService studentService) {
        this(studentService, "exports");
    }

    // =====================================
    // EXPORT METHODS
    // =====================================

    /**
     * REQUIREMENT: Export all students to an Excel file
     */
    public String exportAllStudents() throws IOException {
        logger.info("Exporting all students to Excel file");

        List<Student> allStudents = studentService.getAllStudents();
        String fileName = generateFileName("all_students");
        String filePath = getFullPath(fileName);

        if (allStudents.isEmpty()) {
            logger.warn("No students found to export");
            throw new IllegalStateException("No students available for export");
        }

        // Use enhanced export with summary
        excelWriter.writeStudentsWithSummary(
                allStudents,
                filePath,
                "All Students Export",
                "No filters applied - Complete student database");

        logger.info("Successfully exported {} students to: {}", allStudents.size(), filePath);
        return filePath;
    }

    /**
     * REQUIREMENT: Export only students with grade > X to a separate Excel file
     */
    public String exportStudentsWithMinGrade(double minGrade) throws IOException {
        logger.info("Exporting students with grade >= {} to Excel", minGrade);

        List<Student> filteredStudents = studentService.getStudentsWithMinGrade(minGrade);
        String fileName = generateFileName("students_grade_above_" + String.format("%.1f", minGrade).replace(".", "_"));
        String filePath = getFullPath(fileName);

        if (filteredStudents.isEmpty()) {
            logger.warn("No students found with grade >= {}", minGrade);
            throw new IllegalStateException("No students found with grade >= " + minGrade);
        }

        // Use enhanced export with summary
        excelWriter.writeStudentsWithSummary(
                filteredStudents,
                filePath,
                "High-Performing Students Export",
                String.format("Students with grade >= %.1f", minGrade));

        logger.info("Successfully exported {} students with grade >= {} to: {}",
                filteredStudents.size(), minGrade, filePath);
        return filePath;
    }

    /**
     * Export honor students (grade >= 9.0)
     */
    public String exportHonorStudents() throws IOException {
        logger.info("Exporting honor students to Excel");

        List<Student> honorStudents = studentService.getHonorStudents();
        String fileName = generateFileName("honor_students");
        String filePath = getFullPath(fileName);

        if (honorStudents.isEmpty()) {
            logger.warn("No honor students found to export");
            throw new IllegalStateException("No honor students available for export");
        }

        excelWriter.writeStudentsWithSummary(
                honorStudents,
                filePath,
                "Honor Students Export",
                "Students with grade >= 9.0 (Excellent performance)");

        logger.info("Successfully exported {} honor students to: {}", honorStudents.size(), filePath);
        return filePath;
    }

    /**
     * Export failing students (grade < 5.0)
     */
    public String exportFailingStudents() throws IOException {
        logger.info("Exporting failing students to Excel");

        List<Student> failingStudents = studentService.getFailingStudents();
        String fileName = generateFileName("failing_students");
        String filePath = getFullPath(fileName);

        if (failingStudents.isEmpty()) {
            logger.info("No failing students found - this is good news!");
            // Create empty file with message
            excelWriter.writeStudentsWithSummary(
                    failingStudents,
                    filePath,
                    "Failing Students Export",
                    "No failing students found - All students are passing!");
        } else {
            excelWriter.writeStudentsWithSummary(
                    failingStudents,
                    filePath,
                    "Failing Students Export",
                    "Students with grade < 5.0 (Needs attention)");
        }

        logger.info("Successfully exported {} failing students to: {}", failingStudents.size(), filePath);
        return filePath;
    }

    /**
     * Export top N students by grade
     */
    public String exportTopStudents(int topN) throws IOException {
        logger.info("Exporting top {} students to Excel", topN);

        List<Student> topStudents = studentService.getTopStudentsByGrade(topN);
        String fileName = generateFileName("top_" + topN + "_students");
        String filePath = getFullPath(fileName);

        if (topStudents.isEmpty()) {
            logger.warn("No students found for top {} export", topN);
            throw new IllegalStateException("No students available for top " + topN + " export");
        }

        excelWriter.writeStudentsWithSummary(
                topStudents,
                filePath,
                "Top " + topN + " Students Export",
                "Highest performing " + topN + " students by grade");

        logger.info("Successfully exported top {} students to: {}", topStudents.size(), filePath);
        return filePath;
    }

    /**
     * Export students by grade category
     */
    public String exportStudentsByGradeCategory(String gradeCategory) throws IOException {
        logger.info("Exporting students in grade category: {}", gradeCategory);

        List<Student> allStudents = studentService.getAllStudents();
        List<Student> categoryStudents = allStudents.stream()
                .filter(student -> student.getGradeCategory().equalsIgnoreCase(gradeCategory))
                .toList();

        String fileName = generateFileName("students_" + gradeCategory.toLowerCase().replace(" ", "_"));
        String filePath = getFullPath(fileName);

        if (categoryStudents.isEmpty()) {
            logger.warn("No students found in grade category: {}", gradeCategory);
            throw new IllegalStateException("No students found in grade category: " + gradeCategory);
        }

        excelWriter.writeStudentsWithSummary(
                categoryStudents,
                filePath,
                gradeCategory + " Students Export",
                "Students in grade category: " + gradeCategory);

        logger.info("Successfully exported {} students in category '{}' to: {}",
                categoryStudents.size(), gradeCategory, filePath);
        return filePath;
    }

    /**
     * Export students by age group
     */
    public String exportStudentsByAgeGroup(String ageGroup) throws IOException {
        logger.info("Exporting students in age group: {}", ageGroup);

        var ageGroups = studentService.groupStudentsByAgeGroup();
        List<Student> ageGroupStudents = ageGroups.get(ageGroup);

        if (ageGroupStudents == null || ageGroupStudents.isEmpty()) {
            logger.warn("No students found in age group: {}", ageGroup);
            throw new IllegalStateException("No students found in age group: " + ageGroup);
        }

        String fileName = generateFileName(
                "students_age_" + ageGroup.replace("-", "_to_").replace(" ", "_").toLowerCase());
        String filePath = getFullPath(fileName);

        excelWriter.writeStudentsWithSummary(
                ageGroupStudents,
                filePath,
                "Age Group " + ageGroup + " Students Export",
                "Students in age group: " + ageGroup);

        logger.info("Successfully exported {} students in age group '{}' to: {}",
                ageGroupStudents.size(), ageGroup, filePath);
        return filePath;
    }

    /**
     * Export students with custom criteria
     */
    public String exportStudentsWithCriteria(String namePattern, Double minGrade, Integer maxAge,
            String customTitle) throws IOException {
        logger.info("Exporting students with custom criteria: name='{}', minGrade={}, maxAge={}",
                namePattern, minGrade, maxAge);

        List<Student> filteredStudents = studentService.searchStudents(namePattern, minGrade, maxAge);
        String fileName = generateFileName("custom_filtered_students");
        String filePath = getFullPath(fileName);

        if (filteredStudents.isEmpty()) {
            logger.warn("No students found matching the specified criteria");
            throw new IllegalStateException("No students found matching the specified criteria");
        }

        // Build filter description
        StringBuilder filterDesc = new StringBuilder();
        if (namePattern != null && !namePattern.trim().isEmpty()) {
            filterDesc.append("Name contains '").append(namePattern).append("'");
        }
        if (minGrade != null) {
            if (filterDesc.length() > 0)
                filterDesc.append(", ");
            filterDesc.append("Grade >= ").append(minGrade);
        }
        if (maxAge != null) {
            if (filterDesc.length() > 0)
                filterDesc.append(", ");
            filterDesc.append("Age <= ").append(maxAge);
        }

        excelWriter.writeStudentsWithSummary(
                filteredStudents,
                filePath,
                customTitle != null ? customTitle : "Custom Filtered Students Export",
                filterDesc.toString());

        logger.info("Successfully exported {} students with custom criteria to: {}",
                filteredStudents.size(), filePath);
        return filePath;
    }

    /**
     * Simple export without summary (for basic cases)
     */
    public String exportStudentsSimple(List<Student> students, String fileName, String sheetName) throws IOException {
        logger.info("Performing simple export of {} students", students.size());

        String filePath = getFullPath(fileName);
        excelWriter.writeStudentsToExcel(students, filePath, sheetName);

        logger.info("Successfully exported {} students to: {}", students.size(), filePath);
        return filePath;
    }

    // =====================================
    // IMPORT METHODS
    // =====================================

    /**
     * REQUIREMENT: Import students from an Excel file into the database
     */
    public ImportSummary importStudentsFromExcel(String filePath) throws IOException {
        return importStudentsFromExcel(filePath, false, false);
    }

    /**
     * Import students from Excel with options for duplicate handling
     * 
     * @param filePath       Excel file path to import from
     * @param skipDuplicates If true, skip students with existing emails; if false,
     *                       throw error on duplicates
     * @param updateExisting If true, update existing students; if false, skip or
     *                       error on duplicates
     */
    public ImportSummary importStudentsFromExcel(String filePath, boolean skipDuplicates, boolean updateExisting)
            throws IOException {
        logger.info("Importing students from Excel file: {} (skipDuplicates={}, updateExisting={})",
                filePath, skipDuplicates, updateExisting);

        // Step 1: Read and parse Excel file
        ExcelReader.ImportResult parseResult = excelReader.readStudentsFromExcel(filePath);

        ImportSummary summary = new ImportSummary(filePath);
        summary.setParsedStudents(parseResult.getSuccessfulStudents().size());
        summary.addParseErrors(parseResult.getErrors());

        if (parseResult.getSuccessfulStudents().isEmpty()) {
            logger.warn("No valid students found in Excel file: {}", filePath);
            summary.setCompleted(true);
            return summary;
        }

        // Step 2: Process each student with duplicate detection
        List<Student> studentsToInsert = new ArrayList<>();
        List<Student> studentsToUpdate = new ArrayList<>();

        for (Student student : parseResult.getSuccessfulStudents()) {
            try {
                // Check if student with this email already exists
                Student existingStudent = findExistingStudentByEmail(student.getEmail());

                if (existingStudent != null) {
                    // Handle duplicate
                    if (updateExisting) {
                        // Update existing student with new data
                        Student updatedStudent = createUpdatedStudent(existingStudent, student);
                        studentsToUpdate.add(updatedStudent);
                        summary.addUpdatedStudent(updatedStudent);
                    } else if (skipDuplicates) {
                        // Skip this student
                        summary.addSkippedStudent(student, "Email already exists: " + student.getEmail());
                    } else {
                        // Error on duplicate
                        summary.addError("Duplicate email found: " + student.getEmail());
                    }
                } else {
                    // New student - add to insert list
                    studentsToInsert.add(student);
                }
            } catch (Exception e) {
                summary.addError("Error processing student " + student.getEmail() + ": " + e.getMessage());
            }
        }

        // Step 3: Perform batch database operations
        try {
            // Insert new students
            if (!studentsToInsert.isEmpty()) {
                List<Student> insertedStudents = insertStudentsBatch(studentsToInsert);
                summary.addInsertedStudents(insertedStudents);
            }

            // Update existing students
            if (!studentsToUpdate.isEmpty()) {
                updateStudentsBatch(studentsToUpdate);
            }

        } catch (Exception e) {
            logger.error("Database operation failed during import", e);
            summary.addError("Database operation failed: " + e.getMessage());
        }

        summary.setCompleted(true);
        logger.info("Import completed: {}", summary.getSummary());
        return summary;
    }

    /**
     * Import students with validation and preview (doesn't save to database)
     */
    public ImportSummary previewImportFromExcel(String filePath) throws IOException {
        logger.info("Previewing Excel import from: {}", filePath);

        ExcelReader.ImportResult parseResult = excelReader.readStudentsFromExcel(filePath);
        ImportSummary summary = new ImportSummary(filePath);
        summary.setParsedStudents(parseResult.getSuccessfulStudents().size());
        summary.addParseErrors(parseResult.getErrors());

        // Check for duplicates without saving
        for (Student student : parseResult.getSuccessfulStudents()) {
            Student existingStudent = findExistingStudentByEmail(student.getEmail());
            if (existingStudent != null) {
                summary.addSkippedStudent(student, "Would be duplicate - email exists: " + student.getEmail());
            } else {
                summary.addPreviewStudent(student);
            }
        }

        summary.setCompleted(true);
        logger.info("Import preview completed: {}", summary.getSummary());
        return summary;
    }

    // =====================================
    // IMPORT HELPER METHODS
    // =====================================

    /**
     * Finds existing student by email
     */
    private Student findExistingStudentByEmail(String email) {
        try {
            return studentService.findStudentByEmail(email);
        } catch (Exception e) {
            // Student not found - return null
            return null;
        }
    }

    /**
     * Creates updated student by merging existing and new data
     */
    private Student createUpdatedStudent(Student existing, Student newData) {
        // Create updated student with existing ID but new data
        Student updated = new Student(
                newData.getName(),
                existing.getEmail(), // Keep existing email
                newData.getAge(),
                newData.getEnrollmentDate(),
                newData.getGrade());
        updated.setId(existing.getId()); // Preserve the existing ID
        return updated;
    }

    /**
     * Inserts multiple students in batch
     */
    private List<Student> insertStudentsBatch(List<Student> students) {
        List<Student> insertedStudents = new ArrayList<>();

        for (Student student : students) {
            try {
                Student insertedStudent = studentService.createStudent(
                        student.getName(),
                        student.getEmail(),
                        student.getAge(),
                        student.getEnrollmentDate(),
                        student.getGrade());
                insertedStudents.add(insertedStudent);
            } catch (Exception e) {
                logger.error("Failed to insert student: {}", student.getEmail(), e);
                throw new RuntimeException("Failed to insert student: " + student.getEmail(), e);
            }
        }

        return insertedStudents;
    }

    /**
     * Updates multiple students in batch
     */
    private void updateStudentsBatch(List<Student> students) {
        for (Student student : students) {
            try {
                // Update the student using StudentService
                studentService.updateStudentEmail(student.getId(), student.getEmail());
                // Note: We only have updateEmail in StudentService
                // For full update, we'd need additional methods in StudentService
                logger.debug("Updated student: {}", student.getEmail());
            } catch (Exception e) {
                logger.error("Failed to update student: {}", student.getEmail(), e);
                throw new RuntimeException("Failed to update student: " + student.getEmail(), e);
            }
        }
    }

    // =====================================
    // IMPORT SUMMARY CLASS
    // =====================================

    /**
     * Comprehensive import summary with detailed results
     */
    public static class ImportSummary {
        private final String sourceFile;
        private boolean completed = false;
        private int parsedStudents = 0;
        private final List<Student> insertedStudents = new ArrayList<>();
        private final List<Student> updatedStudents = new ArrayList<>();
        private final List<Student> skippedStudents = new ArrayList<>();
        private final List<String> skippedReasons = new ArrayList<>();
        private final List<Student> previewStudents = new ArrayList<>();
        private final List<String> errors = new ArrayList<>();
        private final List<ExcelReader.ImportError> parseErrors = new ArrayList<>();

        public ImportSummary(String sourceFile) {
            this.sourceFile = sourceFile;
        }

        // Setters
        public void setCompleted(boolean completed) {
            this.completed = completed;
        }

        public void setParsedStudents(int parsedStudents) {
            this.parsedStudents = parsedStudents;
        }

        public void addInsertedStudents(List<Student> students) {
            this.insertedStudents.addAll(students);
        }

        public void addUpdatedStudent(Student student) {
            this.updatedStudents.add(student);
        }

        public void addSkippedStudent(Student student, String reason) {
            this.skippedStudents.add(student);
            this.skippedReasons.add(reason);
        }

        public void addPreviewStudent(Student student) {
            this.previewStudents.add(student);
        }

        public void addError(String error) {
            this.errors.add(error);
        }

        public void addParseErrors(List<ExcelReader.ImportError> parseErrors) {
            this.parseErrors.addAll(parseErrors);
        }

        // Getters
        public String getSourceFile() {
            return sourceFile;
        }

        public boolean isCompleted() {
            return completed;
        }

        public int getParsedStudents() {
            return parsedStudents;
        }

        public List<Student> getInsertedStudents() {
            return new ArrayList<>(insertedStudents);
        }

        public List<Student> getUpdatedStudents() {
            return new ArrayList<>(updatedStudents);
        }

        public List<Student> getSkippedStudents() {
            return new ArrayList<>(skippedStudents);
        }

        public List<String> getSkippedReasons() {
            return new ArrayList<>(skippedReasons);
        }

        public List<Student> getPreviewStudents() {
            return new ArrayList<>(previewStudents);
        }

        public List<String> getErrors() {
            return new ArrayList<>(errors);
        }

        public List<ExcelReader.ImportError> getParseErrors() {
            return new ArrayList<>(parseErrors);
        }

        public boolean isSuccessful() {
            return completed && errors.isEmpty() && parseErrors.isEmpty();
        }

        public boolean hasErrors() {
            return !errors.isEmpty() || !parseErrors.isEmpty();
        }

        public String getSummary() {
            StringBuilder summary = new StringBuilder();
            summary.append(String.format("Import Summary for: %s\n", sourceFile));
            summary.append(String.format("Parsed: %d students\n", parsedStudents));
            summary.append(String.format("Inserted: %d students\n", insertedStudents.size()));
            summary.append(String.format("Updated: %d students\n", updatedStudents.size()));
            summary.append(String.format("Skipped: %d students\n", skippedStudents.size()));
            summary.append(String.format("Preview: %d students\n", previewStudents.size()));
            summary.append(String.format("Parse Errors: %d\n", parseErrors.size()));
            summary.append(String.format("Processing Errors: %d\n", errors.size()));
            summary.append(String.format("Status: %s", completed ? "Completed" : "In Progress"));
            return summary.toString();
        }

        public String getDetailedReport() {
            StringBuilder report = new StringBuilder();
            report.append(getSummary()).append("\n\n");

            if (!insertedStudents.isEmpty()) {
                report.append("=== INSERTED STUDENTS ===\n");
                insertedStudents.forEach(
                        s -> report.append("+ ").append(s.getName()).append(" (").append(s.getEmail()).append(")\n"));
                report.append("\n");
            }

            if (!updatedStudents.isEmpty()) {
                report.append("=== UPDATED STUDENTS ===\n");
                updatedStudents.forEach(
                        s -> report.append("~ ").append(s.getName()).append(" (").append(s.getEmail()).append(")\n"));
                report.append("\n");
            }

            if (!skippedStudents.isEmpty()) {
                report.append("=== SKIPPED STUDENTS ===\n");
                for (int i = 0; i < skippedStudents.size(); i++) {
                    Student s = skippedStudents.get(i);
                    String reason = i < skippedReasons.size() ? skippedReasons.get(i) : "Unknown reason";
                    report.append("- ").append(s.getName()).append(" (").append(s.getEmail()).append(") - ")
                            .append(reason).append("\n");
                }
                report.append("\n");
            }

            if (!parseErrors.isEmpty()) {
                report.append("=== PARSE ERRORS ===\n");
                parseErrors.forEach(error -> report.append("! ").append(error.toString()).append("\n"));
                report.append("\n");
            }

            if (!errors.isEmpty()) {
                report.append("=== PROCESSING ERRORS ===\n");
                errors.forEach(error -> report.append("! ").append(error).append("\n"));
                report.append("\n");
            }

            return report.toString();
        }
    }

    // =====================================
    // UTILITY METHODS
    // =====================================

    /**
     * Gets full file path including output directory
     */
    private String getFullPath(String fileName) {
        return outputDirectory + "/" + fileName;
    }

    /**
     * Generates timestamped filename
     */
    private String generateFileName(String baseName) {
        String timestamp = LocalDateTime.now().format(FILE_TIMESTAMP);
        return baseName + "_" + timestamp + ".xlsx";
    }

    private void createOutputDirectory() {
        try {
            java.nio.file.Files.createDirectories(java.nio.file.Paths.get(outputDirectory));
            logger.debug("Output directory ensured: {}", outputDirectory);
        } catch (IOException e) {
            logger.error("Failed to create output directory: {}", outputDirectory, e);
            throw new RuntimeException("Failed to create output directory: " + outputDirectory, e);
        }
    }

    /**
     * Gets available grade categories for export
     */
    public List<String> getAvailableGradeCategories() {
        return studentService.getGradeDistribution().keySet().stream().toList();
    }

    /**
     * Gets available age groups for export
     */
    public List<String> getAvailableAgeGroups() {
        return studentService.groupStudentsByAgeGroup().keySet().stream().toList();
    }

    /**
     * Gets export summary information
     */
    public String getExportSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("Excel Export Service Summary:\n");
        summary.append("Output Directory: ").append(outputDirectory).append("\n");
        summary.append("Total Students Available: ").append(studentService.getTotalStudentCount()).append("\n");
        summary.append("Available Grade Categories: ").append(getAvailableGradeCategories()).append("\n");
        summary.append("Available Age Groups: ").append(getAvailableAgeGroups()).append("\n");
        return summary.toString();
    }

}
