package ro.***REMOVED***.alinmiron.application;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ro.***REMOVED***.alinmiron.domain.Student;
import ro.***REMOVED***.alinmiron.domain.StudentRepository;
import ro.***REMOVED***.alinmiron.domain.exceptions.InvalidStudentDataException;
import ro.***REMOVED***.alinmiron.domain.exceptions.StudentNotFoundException;

/**
 * Application service for Student management using hybrid approach:
 * - Repository methods for database efficiency
 * - Streams API for complex operations and requirements compliance
 */
public class StudentService {
    private static final Logger logger = LoggerFactory.getLogger(StudentService.class);
    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    // =====================================
    // BASIC CRUD OPERATIONS
    // =====================================

    public Student createStudent(String name, String email, int age, LocalDate enrollmentDate, double grade) {
        logger.info("Creating student: {} ({})", name, email);

        // ✅ Use repository method for email check (efficient database query)
        Optional<Student> existingStudent = studentRepository.findByEmail(email);

        if (existingStudent.isPresent()) {
            throw new InvalidStudentDataException("Student with email " + email + " already exists");
        }

        Student student = new Student(name, email, age, enrollmentDate, grade);
        Student savedStudent = studentRepository.save(student);

        logger.info("Student created successfully with ID: {}", savedStudent.getId());
        return savedStudent;
    }

    public Student findStudentById(Integer id) {
        logger.info("Finding student by ID: {}", id);

        // ✅ Direct repository method usage
        return studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
    }

    public Student findStudentByEmail(String email) {
        logger.info("Finding student by email: {}", email);

        // ✅ Direct repository method usage
        return studentRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Student not found with email: " + email));
    }

    public List<Student> getAllStudents() {
        logger.info("Retrieving all students");

        // ✅ Direct repository method, add Streams for sorting
        return studentRepository.findAll().stream()
                .sorted(Comparator.comparing(Student::getName))
                .collect(Collectors.toList());
    }

    public void updateStudentEmail(Integer id, String newEmail) {
        logger.info("Updating student with ID: {} to email: {}", id, newEmail);

        // ✅ Repository method to check existence
        Student existingStudent = findStudentById(id);

        if (existingStudent.getEmail().equals(newEmail)) {
            logger.info("Email is already set for student with ID: {}", id);
            return;
        }

        // ✅ Repository method to check email uniqueness
        Optional<Student> studentWithEmail = studentRepository.findByEmail(newEmail);
        if (studentWithEmail.isPresent() && !studentWithEmail.get().getId().equals(id)) {
            throw new InvalidStudentDataException("Email " + newEmail + " is already taken by another student");
        }

        // ✅ Direct repository method
        studentRepository.updateStudentEmailById(id, newEmail);
        logger.info("Student email updated successfully for student with ID: {}", id);
    }

    public Student updateStudent(Student student) {
        logger.info("Updating student: {} (ID: {})", student.getName(), student.getId());

        if (student.getId() == null) {
            throw new InvalidStudentDataException("Student ID is required for update operations");
        }

        // Verify student exists
        Student existingStudent = findStudentById(student.getId());

        // Check email uniqueness if email is being changed
        if (!existingStudent.getEmail().equals(student.getEmail())) {
            Optional<Student> studentWithEmail = studentRepository.findByEmail(student.getEmail());
            if (studentWithEmail.isPresent() && !studentWithEmail.get().getId().equals(student.getId())) {
                throw new InvalidStudentDataException(
                        "Email " + student.getEmail() + " is already taken by another student");
            }
        }

        // Use repository save method which handles updates when ID is present
        Student updatedStudent = studentRepository.save(student);

        logger.info("Successfully updated student: {} (ID: {})", updatedStudent.getName(), updatedStudent.getId());
        return updatedStudent;
    }

    public void deleteStudent(Integer id) {
        logger.info("Deleting student with ID: {}", id);

        // ✅ Repository method to check existence
        if (!studentRepository.existsById(id)) {
            throw new StudentNotFoundException(id);
        }

        // ✅ Direct repository method
        studentRepository.deleteById(id);
        logger.info("Student deleted successfully with ID: {}", id);
    }

    public List<Student> searchStudentsByName(String namePattern) {
        logger.info("Searching students by name pattern: {}", namePattern);

        if (namePattern == null || namePattern.trim().isEmpty()) {
            throw new InvalidStudentDataException("Name pattern cannot be empty");
        }

        // ✅ Repository method + Streams for additional sorting
        return studentRepository.findByNameContaining(namePattern.trim()).stream()
                .sorted(Comparator.comparing(Student::getName).thenComparing(Student::getGrade,
                        Comparator.reverseOrder()))
                .collect(Collectors.toList());
    }

    // =====================================
    // STREAMS API REQUIREMENTS (Hybrid Approach)
    // =====================================

    /**
     * REQUIREMENT: Filter students older than a certain age using Streams API
     * HYBRID: Repository filters + Streams for additional processing
     */
    public List<Student> getStudentsOlderThan(int age) {
        logger.info("Getting students older than: {}", age);

        // ✅ Repository does DB filtering, Streams for sorting and processing
        List<Student> students = studentRepository.findByAgeGreaterThan(age).stream()
                .sorted(Comparator.comparing(Student::getAge).reversed()
                        .thenComparing(Student::getName))
                .collect(Collectors.toList());

        logger.info("Found {} students older than: {}", students.size(), age);
        return students;
    }

    /**
     * REQUIREMENT: Sort students by grade using Streams API
     * STREAMS: Complex sorting logic best handled by Streams
     */
    public List<Student> getStudentsSortedByGrade(boolean ascending) {
        logger.info("Sorting students by grade (ascending: {}) using Streams API", ascending);

        // ✅ Use Streams for complex sorting with multiple criteria
        Comparator<Student> gradeComparator = Comparator.comparing(Student::getGrade);
        if (!ascending) {
            gradeComparator = gradeComparator.reversed();
        }

        List<Student> result = studentRepository.findAll().stream()
                .sorted(gradeComparator
                        .thenComparing(Student::getName)
                        .thenComparing(Student::getId))
                .collect(Collectors.toList());

        logger.info("Sorted {} students by grade (ascending: {})", result.size(), ascending);
        return result;
    }

    /**
     * REQUIREMENT: Calculate average grade using Streams API
     * STREAMS: Mathematical operations perfect for Streams
     */
    public double calculateAverageGrade() {
        logger.info("Calculating average grade using Streams API");

        // ✅ Repository gets data, Streams for calculation
        double average = studentRepository.findAll().stream()
                .mapToDouble(Student::getGrade)
                .average()
                .orElse(0.0);

        logger.info("Average grade calculated: {:.2f}", average);
        return average;
    }

    // =====================================
    // BUSINESS OPERATIONS (Hybrid Approach)
    // =====================================

    /**
     * Honor students - Repository method + Streams for enhanced sorting
     */
    public List<Student> getHonorStudents() {
        logger.info("Retrieving honor students using repository method");

        // ✅ Repository filter + Streams for advanced sorting
        return studentRepository.findHonorStudents().stream()
                .sorted(Comparator.comparing(Student::getGrade).reversed()
                        .thenComparing(Student::getName))
                .collect(Collectors.toList());
    }

    /**
     * Failing students - Repository method direct usage
     */
    public List<Student> getFailingStudents() {
        logger.info("Retrieving failing students using repository method");
        // ✅ Repository already provides what we need
        return studentRepository.findFailingStudents();
    }

    /**
     * Passing students - Repository method direct usage
     */
    public List<Student> getPassingStudents() {
        logger.info("Retrieving passing students using repository method");
        // ✅ Repository already provides what we need
        return studentRepository.findPassingStudents();
    }

    /**
     * Students by grade threshold - Repository method + Streams for additional
     * filtering
     */
    public List<Student> getStudentsWithMinGrade(double minGrade) {
        logger.info("Finding students with grade >= {} using repository method", minGrade);

        // ✅ Repository does DB filtering, Streams for sorting
        return studentRepository.findByGradeGreaterThanEqual(minGrade).stream()
                .sorted(Comparator.comparing(Student::getGrade).reversed())
                .collect(Collectors.toList());
    }

    // =====================================
    // ADVANCED OPERATIONS (Streams for Complex Logic)
    // =====================================

    /**
     * Top N students - Repository + Streams for limiting and ranking
     */
    public List<Student> getTopStudentsByGrade(int topN) {
        logger.info("Getting top {} students by grade using Streams", topN);

        // ✅ Repository gets all, Streams for ranking and limiting
        return studentRepository.findAll().stream()
                .sorted(Comparator.comparing(Student::getGrade).reversed()
                        .thenComparing(Student::getName))
                .limit(topN)
                .collect(Collectors.toList());
    }

    /**
     * Top N honor students - Repository filter + Streams processing
     */
    public List<Student> getTopHonorStudents(int topN) {
        logger.info("Getting top {} honor students using hybrid approach", topN);

        // ✅ Repository filters honor students, Streams for ranking and limiting
        return studentRepository.findHonorStudents().stream()
                .sorted(Comparator.comparing(Student::getGrade).reversed())
                .limit(topN)
                .collect(Collectors.toList());
    }

    /**
     * Grade distribution - Streams for grouping operations
     */
    public Map<String, List<Student>> groupStudentsByGradeCategory() {
        logger.info("Grouping students by grade category using Streams API");

        // ✅ Repository gets data, Streams for complex grouping
        Map<String, List<Student>> grouped = studentRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        Student::getGradeCategory,
                        Collectors.toList()));

        logger.info("Grouped students into {} categories", grouped.size());
        return grouped;
    }

    /**
     * Age distribution - Streams for complex grouping logic
     */
    public Map<String, List<Student>> groupStudentsByAgeGroup() {
        logger.info("Grouping students by age group using Streams API");

        // ✅ Repository gets data, Streams for complex age grouping logic
        Map<String, List<Student>> grouped = studentRepository.findAll().stream()
                .collect(Collectors.groupingBy(student -> {
                    int age = student.getAge();
                    if (age < 18)
                        return "Under 18";
                    if (age < 25)
                        return "18-24";
                    if (age < 35)
                        return "25-34";
                    if (age < 50)
                        return "35-49";
                    return "50+";
                }));

        logger.info("Grouped students into {} age groups", grouped.size());
        return grouped;
    }

    // =====================================
    // STATISTICAL OPERATIONS (Streams for Math)
    // =====================================

    /**
     * Comprehensive statistics using Streams API
     */
    public StudentStatistics calculateStatistics() {
        logger.info("Calculating comprehensive statistics using Streams API");

        // ✅ Repository gets data, Streams for mathematical operations
        List<Student> allStudents = studentRepository.findAll();

        if (allStudents.isEmpty()) {
            return new StudentStatistics(0, 0.0, 0.0, 0.0, 0, 0, 0, 0.0);
        }

        // Multiple Stream operations for different statistics
        var gradeStats = allStudents.stream()
                .mapToDouble(Student::getGrade)
                .summaryStatistics();

        double averageAge = allStudents.stream()
                .mapToInt(Student::getAge)
                .average()
                .orElse(0.0);

        // Use domain methods with Streams for business logic
        int honorCount = (int) allStudents.stream()
                .filter(Student::isHonorStudent)
                .count();

        int passingCount = (int) allStudents.stream()
                .filter(Student::isPassingStudent)
                .count();

        int failingCount = (int) allStudents.stream()
                .filter(Student::isFailingStudent)
                .count();

        return new StudentStatistics(
                allStudents.size(),
                gradeStats.getAverage(),
                gradeStats.getMin(),
                gradeStats.getMax(),
                honorCount,
                passingCount,
                failingCount,
                averageAge);
    }

    /**
     * Grade distribution statistics - Streams for counting and percentages
     */
    public Map<String, Long> getGradeDistribution() {
        logger.info("Calculating grade distribution using Streams API");

        // ✅ Repository gets data, Streams for grouping and counting
        return studentRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        Student::getGradeCategory,
                        Collectors.counting()));
    }

    // =====================================
    // PAGINATION (Repository + Streams)
    // =====================================

    /**
     * Pagination using repository method
     */
    public List<Student> getStudents(int page, int size) {
        logger.info("Retrieving students with pagination using repository: page={}, size={}", page, size);

        if (page < 0 || size <= 0) {
            throw new InvalidStudentDataException("Invalid pagination parameters: page must be >= 0, size must be > 0");
        }

        int offset = page * size;
        // ✅ Repository handles pagination efficiently at DB level
        return studentRepository.findAll(offset, size);
    }

    /**
     * Total count using repository method
     */
    public long getTotalStudentCount() {
        // ✅ Direct repository method for count
        return studentRepository.count();
    }

    /**
     * Pagination with custom sorting using Streams
     */
    public List<Student> getStudentsSorted(int page, int size, String sortBy, boolean ascending) {
        logger.info("Paginated students with custom sorting using Streams");

        if (page < 0 || size <= 0) {
            throw new InvalidStudentDataException("Invalid pagination parameters");
        }

        // ✅ Repository gets all, Streams for custom sorting and pagination
        Comparator<Student> comparator = getComparator(sortBy, ascending);

        return studentRepository.findAll().stream()
                .sorted(comparator)
                .skip((long) page * size)
                .limit(size)
                .collect(Collectors.toList());
    }

    // =====================================
    // UTILITY METHODS
    // =====================================

    private Comparator<Student> getComparator(String sortBy, boolean ascending) {
        Comparator<Student> comparator = switch (sortBy.toLowerCase()) {
            case "name" -> Comparator.comparing(Student::getName);
            case "email" -> Comparator.comparing(Student::getEmail);
            case "age" -> Comparator.comparing(Student::getAge);
            case "grade" -> Comparator.comparing(Student::getGrade);
            case "enrollment" -> Comparator.comparing(Student::getEnrollmentDate);
            default -> Comparator.comparing(Student::getId);
        };

        return ascending ? comparator : comparator.reversed();
    }

    /**
     * Bulk student creation using repository batch method
     */
    public void createStudents(List<Student> students) {
        logger.info("Bulk creating {} students", students.size());

        // Validate all students first using Streams
        students.stream().forEach(student -> {
            if (studentRepository.findByEmail(student.getEmail()).isPresent()) {
                throw new InvalidStudentDataException("Duplicate email: " + student.getEmail());
            }
        });

        // ✅ Repository bulk method for efficient batch insert
        studentRepository.saveAll(students);
        logger.info("Successfully created {} students", students.size());
    }

    /**
     * Get students with pagination support
     */
    public List<Student> getStudentsPaginated(int offset, int limit) {
        logger.debug("Getting students paginated: offset={}, limit={}", offset, limit);

        if (offset < 0) {
            throw new IllegalArgumentException("Offset cannot be negative");
        }
        if (limit <= 0) {
            throw new IllegalArgumentException("Limit must be positive");
        }

        // ✅ Repository pagination method for efficient database queries
        return studentRepository.findAll(offset, limit);
    }

    // ===== MULTI-CRITERIA SEARCH METHODS =====

    /**
     * Find students by multiple criteria (flexible search)
     * Supports combinations of name pattern, grade ranges, and age limits
     */
    public List<Student> findStudentsByCriteria(String namePattern, Double minGrade, Double maxGrade,
            Integer minAge, Integer maxAge) {
        logger.debug("Multi-criteria search: name={}, minGrade={}, maxGrade={}, minAge={}, maxAge={}",
                namePattern, minGrade, maxGrade, minAge, maxAge);

        // Determine which repository method to use based on provided criteria
        boolean hasName = namePattern != null && !namePattern.trim().isEmpty();
        boolean hasMinGrade = minGrade != null;
        boolean hasMaxAge = maxAge != null;

        List<Student> results;

        if (hasName && hasMinGrade && hasMaxAge) {
            // ✅ Repository method for full criteria
            results = studentRepository.findByNameAndMinGradeAndMaxAge(namePattern.trim(), minGrade, maxAge);
        } else if (hasMinGrade && hasMaxAge) {
            // ✅ Repository method for grade + age
            results = studentRepository.findByMinGradeAndMaxAge(minGrade, maxAge);
        } else if (hasName && hasMinGrade) {
            // ✅ Repository method for name + grade
            results = studentRepository.findByNameAndMinGrade(namePattern.trim(), minGrade);
        } else if (hasName && hasMaxAge) {
            // ✅ Repository method for name + age
            results = studentRepository.findByNameAndMaxAge(namePattern.trim(), maxAge);
        } else if (hasName) {
            // ✅ Repository method for name only
            results = studentRepository.findByNameContaining(namePattern.trim());
        } else if (hasMinGrade) {
            // ✅ Repository method for grade only
            results = studentRepository.findByGradeGreaterThanEqual(minGrade);
        } else {
            // No criteria provided - return all students
            logger.warn("No search criteria provided, returning all students");
            results = studentRepository.findAll();
        }

        // ✅ Apply additional Streams filtering for maxGrade and minAge (not directly
        // supported by repository)
        if (maxGrade != null || minAge != null) {
            results = results.stream()
                    .filter(student -> maxGrade == null || student.getGrade() <= maxGrade)
                    .filter(student -> minAge == null || student.getAge() >= minAge)
                    .sorted(Comparator.comparing(Student::getName))
                    .collect(Collectors.toList());
        }

        logger.info("Multi-criteria search found {} students", results.size());
        return results;
    }

    /**
     * Find students with simplified criteria interface
     */
    public List<Student> searchStudents(String namePattern, Double minGrade, Integer maxAge) {
        return findStudentsByCriteria(namePattern, minGrade, null, null, maxAge);
    }
}
