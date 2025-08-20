package ro.***REMOVED***.alinmiron.application;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ro.***REMOVED***.alinmiron.domain.Student;
import ro.***REMOVED***.alinmiron.infrastructure.excel.ExcelWriter;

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
    private final String outputDirectory;

    /**
     * Constructor with custom output directory
     */
    public ExcelService(StudentService studentService, String outputDirectory) {
        this.studentService = studentService;
        this.excelWriter = new ExcelWriter();
        this.outputDirectory = outputDirectory != null ? outputDirectory : "exports";
        createOutputDirectory();
    }

    /**
     * Constructor with default output directory
     */
    public ExcelService(StudentService studentService) {
        this(studentService, "exports");
    }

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
