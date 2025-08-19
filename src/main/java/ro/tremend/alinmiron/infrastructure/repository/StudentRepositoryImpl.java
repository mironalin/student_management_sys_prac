package ro.***REMOVED***.alinmiron.infrastructure.repository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ro.***REMOVED***.alinmiron.domain.Student;
import ro.***REMOVED***.alinmiron.domain.StudentRepository;
import ro.***REMOVED***.alinmiron.domain.exceptions.InvalidStudentDataException;
import ro.***REMOVED***.alinmiron.domain.exceptions.StudentNotFoundException;
import ro.***REMOVED***.alinmiron.infrastructure.database.DatabaseConnectionManager;

public class StudentRepositoryImpl implements StudentRepository {
    private static final Logger logger = LoggerFactory.getLogger(StudentRepositoryImpl.class);
    private final DatabaseConnectionManager connectionManager;

    public StudentRepositoryImpl() {
        this.connectionManager = DatabaseConnectionManager.getInstance();
    }

    // SQL Queries
    private static final String INSERT_STUDENT = "INSERT INTO students (name, email, age, enrollment_date, grade) VALUES (?, ?, ?, ?, ?)";
    private static final String UPDATE_STUDENT = "UPDATE students SET name = ?, email = ?, age = ?, enrollment_date = ?, grade = ? WHERE id = ?";
    private static final String FIND_BY_ID = "SELECT id, name, email, age, enrollment_date, grade FROM students WHERE id = ?";
    private static final String FIND_ALL = "SELECT id, name, email, age, enrollment_date, grade FROM students ORDER BY id";
    private static final String DELETE_BY_ID = "DELETE FROM students WHERE id = ?";
    private static final String EXISTS_BY_ID = "SELECT 1 FROM students WHERE id = ?";
    private static final String UPDATE_STUDENT_EMAIL_BY_ID = "UPDATE students SET email = ? WHERE id = ?";
    private static final String FIND_BY_NAME_CONTAINING = "SELECT id, name, email, age, enrollment_date, grade FROM students WHERE name LIKE ? ORDER BY name";
    private static final String FIND_BY_EMAIL = "SELECT id, name, email, age, enrollment_date, grade FROM students WHERE email = ?";
    private static final String FIND_BY_AGE_GREATER_THAN = "SELECT id, name, email, age, enrollment_date, grade FROM students WHERE age > ? ORDER BY age DESC";
    private static final String FIND_BY_GRADE_GREATER_THAN_EQUAL = "SELECT id, name, email, age, enrollment_date, grade FROM students WHERE grade >= ? ORDER BY grade DESC";
    private static final String FIND_ALL_WITH_PAGINATION = "SELECT id, name, email, age, enrollment_date, grade FROM students ORDER BY id LIMIT ? OFFSET ?";
    private static final String COUNT_ALL = "SELECT COUNT(*) FROM students";
    private static final String FIND_FAILING_STUDENTS = "SELECT id, name, email, age, enrollment_date, grade FROM students WHERE grade < 5.0 ORDER BY grade ASC";
    private static final String FIND_BY_NAME_AND_MIN_GRADE_AND_MAX_AGE = "SELECT id, name, email, age, enrollment_date, grade FROM students WHERE name LIKE ? AND grade >= ? AND age <= ? ORDER BY grade DESC, name";
    private static final String FIND_BY_MIN_GRADE_AND_MAX_AGE = "SELECT id, name, email, age, enrollment_date, grade FROM students WHERE grade >= ? AND age <= ? ORDER BY grade DESC";
    private static final String FIND_BY_NAME_AND_MIN_GRADE = "SELECT id, name, email, age, enrollment_date, grade FROM students WHERE name LIKE ? AND grade >= ? ORDER BY grade DESC, name";
    private static final String FIND_BY_NAME_AND_MAX_AGE = "SELECT id, name, email, age, enrollment_date, grade FROM students WHERE name LIKE ? AND age <= ? ORDER BY age DESC, name";

    @Override
    public Student save(Student student) {
        if (student.getId() == null) {
            return insert(student);
        } else {
            return update(student);
        }
    }

    private Student update(Student student) {
        logger.debug("Updating student with ID: {}", student.getId());

        try (Connection conn = connectionManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(UPDATE_STUDENT)) {

            setStudentParameters(stmt, student);
            stmt.setInt(6, student.getId());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new StudentNotFoundException(student.getId());
            }

            logger.info("Student updated successfully with ID: {}", student.getId());
            return student;

        } catch (SQLException e) {
            logger.error("Error updating student: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to update student", e);
        }
    }

    private Student insert(Student student) {
        logger.debug("Inserting new student: {}", student.getEmail());

        try (Connection conn = connectionManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(INSERT_STUDENT, Statement.RETURN_GENERATED_KEYS)) {
            setStudentParameters(stmt, student);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Failed to insert student: 0 rows affected");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    student.setId(generatedKeys.getInt(1));
                    logger.info("Student inserted successfully with ID: {}", student.getId());
                    return student;
                } else {
                    throw new SQLException("Failed to create student, no ID returned");
                }
            }
        } catch (SQLException e) {
            logger.error("Error inserting student: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to insert student", e);
        }
    }

    private void setStudentParameters(PreparedStatement stmt, Student student) throws SQLException {
        stmt.setString(1, student.getName());
        stmt.setString(2, student.getEmail());
        stmt.setInt(3, student.getAge());
        stmt.setDate(4, Date.valueOf(student.getEnrollmentDate()));
        stmt.setDouble(5, student.getGrade());
    }

    @Override
    public Optional<Student> findById(Integer id) {
        logger.debug("Finding student by ID: {}", id);

        try (Connection conn = connectionManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(FIND_BY_ID)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Student student = mapResultSetToStudent(rs);
                    logger.debug("Found student: {}", student.getEmail());
                    return Optional.of(student);
                }
            }

            logger.debug("No student found with ID: {}", id);
            return Optional.empty();
        } catch (SQLException e) {
            logger.error("Error finding student by ID: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to find student by ID", e);
        }
    }

    private Student mapResultSetToStudent(ResultSet rs) throws SQLException {
        Integer id = rs.getInt("id");
        String name = rs.getString("name");
        String email = rs.getString("email");
        Integer age = rs.getInt("age");
        LocalDate enrollmentDate = rs.getDate("enrollment_date").toLocalDate();
        Double grade = rs.getDouble("grade");

        return new Student(id, name, email, age, enrollmentDate, grade);
    }

    @Override
    public List<Student> findAll() {
        logger.debug("Finding all students");

        try (Connection conn = connectionManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(FIND_ALL);
                ResultSet rs = stmt.executeQuery()) {
            List<Student> students = new ArrayList<>();
            while (rs.next()) {
                students.add(mapResultSetToStudent(rs));
            }

            logger.debug("Found {} students", students.size());
            return students;
        } catch (SQLException e) {
            logger.error("Error finding all students: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to find all students", e);
        }
    }

    @Override
    public void deleteById(Integer id) {
        logger.debug("Deleting student by ID: {}", id);

        try (Connection conn = connectionManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(DELETE_BY_ID)) {
            stmt.setInt(1, id);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new StudentNotFoundException(id);
            }
        } catch (SQLException e) {
            logger.error("Error deleting student by ID: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to delete student by ID", e);
        }
    }

    @Override
    public boolean existsById(Integer id) {
        logger.debug("Checking if student exists by ID: {}", id);

        try (Connection conn = connectionManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(EXISTS_BY_ID)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                boolean exists = rs.next();
                logger.debug("Student with ID {} exists: {}", id, exists);
                return exists;
            }
        } catch (SQLException e) {
            logger.error("Error checking if student exists by ID: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to check if student exists by ID", e);
        }
    }

    @Override
    public void updateStudentEmailById(Integer id, String email) {
        logger.debug("Updating student email by ID: {} to {}", id, email);

        // Validate email format using domain validation (don't save the temp student!)
        try {
            new Student("temp", email, 20, LocalDate.now().minusYears(1), 5.0);
        } catch (InvalidStudentDataException e) {
            logger.error("Invalid email format: {}", email);
            throw e;
        }

        try (Connection conn = connectionManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(UPDATE_STUDENT_EMAIL_BY_ID)) {
            stmt.setString(1, email);
            stmt.setInt(2, id);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new StudentNotFoundException(id);
            }

            logger.info("Student email updated successfully for ID: {}", id);
        } catch (SQLException e) {
            logger.error("Error updating student email by ID: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to update student email by ID", e);
        }
    }

    @Override
    public void saveAll(List<Student> students) {
        logger.debug("Batch saving {} students", students.size());

        try (Connection conn = connectionManager.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement stmt = conn.prepareStatement(INSERT_STUDENT)) {
                for (Student student : students) {
                    setStudentParameters(stmt, student);
                    stmt.addBatch();
                }

                int[] rowsAffected = stmt.executeBatch();
                conn.commit();

                logger.info("Batch saved {} students", rowsAffected.length);
            } catch (SQLException e) {
                conn.rollback();
                logger.error("Error batch saving students: {}", e.getMessage(), e);
                throw new RuntimeException("Failed to batch save students", e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            logger.error("Error establishing connection for batch save: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to establish connection for batch save", e);
        }
    }

    @Override
    public List<Student> findByNameContaining(String namePattern) {
        logger.debug("Finding students by name containing: {}", namePattern);

        try (Connection conn = connectionManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(FIND_BY_NAME_CONTAINING)) {
            stmt.setString(1, "%" + namePattern + "%");

            try (ResultSet rs = stmt.executeQuery()) {
                List<Student> students = new ArrayList<>();
                while (rs.next()) {
                    students.add(mapResultSetToStudent(rs));
                }

                logger.info("Found {} students by name containing: {}", students.size(), namePattern);
                return students;
            }
        } catch (SQLException e) {
            logger.error("Error finding students by name containing: {}", namePattern, e);
            throw new RuntimeException("Failed to find students by name containing", e);
        }
    }

    @Override
    public Optional<Student> findByEmail(String email) {
        logger.debug("Finding student by email: {}", email);

        try (Connection conn = connectionManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(FIND_BY_EMAIL)) {
            stmt.setString(1, email);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Student student = mapResultSetToStudent(rs);
                    logger.debug("Found student with email: {}", student.getEmail());
                    return Optional.of(student);
                }
            }

            logger.debug("No student found with email: {}", email);
            return Optional.empty();
        } catch (SQLException e) {
            logger.error("Error finding student by email: {}", email, e);
            throw new RuntimeException("Failed to find student by email", e);
        }
    }

    @Override
    public List<Student> findByAgeGreaterThan(int age) {
        logger.debug("Finding students older than: {}", age);

        try (Connection conn = connectionManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(FIND_BY_AGE_GREATER_THAN)) {
            stmt.setInt(1, age);

            try (ResultSet rs = stmt.executeQuery()) {
                List<Student> students = new ArrayList<>();
                while (rs.next()) {
                    students.add(mapResultSetToStudent(rs));
                }

                logger.info("Found {} students older than: {}", students.size(), age);
                return students;
            }
        } catch (SQLException e) {
            logger.error("Error finding students older than: {}", age, e);
            throw new RuntimeException("Failed to find students older than", e);
        }
    }

    @Override
    public List<Student> findByGradeGreaterThanEqual(double minGrade) {
        logger.debug("Finding students with grade >= {}", minGrade);

        try (Connection conn = connectionManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(FIND_BY_GRADE_GREATER_THAN_EQUAL)) {
            stmt.setDouble(1, minGrade);

            try (ResultSet rs = stmt.executeQuery()) {
                List<Student> students = new ArrayList<>();
                while (rs.next()) {
                    students.add(mapResultSetToStudent(rs));
                }

                logger.info("Found {} students with grade >= {}", students.size(), minGrade);
                return students;
            }
        } catch (SQLException e) {
            logger.error("Error finding students with grade >= {}", minGrade, e);
            throw new RuntimeException("Failed to find students with grade >= " + minGrade, e);
        }
    }

    @Override
    public List<Student> findAll(int offset, int limit) {
        logger.debug("Finding students with pagination: offset={}, limit={}", offset, limit);

        try (Connection conn = connectionManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(FIND_ALL_WITH_PAGINATION)) {
            stmt.setInt(1, limit);
            stmt.setInt(2, offset);

            try (ResultSet rs = stmt.executeQuery()) {
                List<Student> students = new ArrayList<>();
                while (rs.next()) {
                    students.add(mapResultSetToStudent(rs));
                }

                logger.info("Found {} students with pagination: offset={}, limit={}", students.size(), offset, limit);
                return students;
            }
        } catch (SQLException e) {
            logger.error("Error finding students with pagination: offset={}, limit={}", offset, limit, e);
            throw new RuntimeException("Failed to find students with pagination", e);
        }
    }

    @Override
    public long count() {
        logger.debug("Counting total number of students");

        try (Connection conn = connectionManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(COUNT_ALL)) {
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    long count = rs.getLong(1);
                    logger.info("Found {} students", count);
                    return count;
                }

                logger.warn("No students found");
                return 0;
            }
        } catch (SQLException e) {
            logger.error("Error counting all students", e);
            throw new RuntimeException("Failed to count all students", e);
        }
    }

    @Override
    public List<Student> findHonorStudents() {
        logger.debug("Finding honor students (grade >= 9.0)");
        return findByGradeGreaterThanEqual(9.0);
    }

    @Override
    public List<Student> findPassingStudents() {
        logger.debug("Finding passing students (grade >= 5.0)");
        return findByGradeGreaterThanEqual(5.0);
    }

    @Override
    public List<Student> findFailingStudents() {
        logger.debug("Finding failing students (grade < 5.0)");

        try (Connection conn = connectionManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(FIND_FAILING_STUDENTS);
                ResultSet rs = stmt.executeQuery()) {
            List<Student> students = new ArrayList<>();

            while (rs.next()) {
                students.add(mapResultSetToStudent(rs));
            }

            logger.info("Found {} failing students", students.size());
            return students;
        } catch (SQLException e) {
            logger.error("Error finding failing students", e);
            throw new RuntimeException("Failed to find failing students", e);
        }
    }

    @Override
    public List<Student> findByNameAndMinGradeAndMaxAge(String namePattern, double minGrade, int maxAge) {
        logger.debug("Finding students by name='{}', minGrade={}, maxAge={}", namePattern, minGrade, maxAge);

        try (Connection conn = connectionManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(FIND_BY_NAME_AND_MIN_GRADE_AND_MAX_AGE)) {
            stmt.setString(1, "%" + namePattern + "%");
            stmt.setDouble(2, minGrade);
            stmt.setInt(3, maxAge);

            try (ResultSet rs = stmt.executeQuery()) {
                List<Student> students = new ArrayList<>();
                while (rs.next()) {
                    students.add(mapResultSetToStudent(rs));
                }

                logger.info("Found {} students by name='{}', minGrade={}, maxAge={}", students.size(), namePattern,
                        minGrade, maxAge);
                return students;
            }
        } catch (SQLException e) {
            logger.error("Error finding students by name='{}', minGrade={}, maxAge={}", namePattern, minGrade, maxAge,
                    e);
            throw new RuntimeException("Failed to find students by name=" + namePattern + ", minGrade=" + minGrade
                    + ", maxAge=" + maxAge, e);
        }
    }

    @Override
    public List<Student> findByMinGradeAndMaxAge(double minGrade, int maxAge) {
        logger.debug("Finding students by minGrade={}, maxAge={}", minGrade, maxAge);

        try (Connection conn = connectionManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(FIND_BY_MIN_GRADE_AND_MAX_AGE)) {
            stmt.setDouble(1, minGrade);
            stmt.setInt(2, maxAge);

            try (ResultSet rs = stmt.executeQuery()) {
                List<Student> students = new ArrayList<>();
                while (rs.next()) {
                    students.add(mapResultSetToStudent(rs));
                }

                logger.info("Found {} students by minGrade={}, maxAge={}", students.size(), minGrade, maxAge);
                return students;
            }
        } catch (SQLException e) {
            logger.error("Error finding students by minGrade={}, maxAge={}", minGrade, maxAge, e);
            throw new RuntimeException("Failed to find students by minGrade=" + minGrade + ", maxAge=" + maxAge, e);
        }
    }

    @Override
    public List<Student> findByNameAndMinGrade(String namePattern, double minGrade) {
        logger.debug("Finding students by name='{}', minGrade={}", namePattern, minGrade);

        try (Connection conn = connectionManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(FIND_BY_NAME_AND_MIN_GRADE)) {
            stmt.setString(1, "%" + namePattern + "%");
            stmt.setDouble(2, minGrade);

            try (ResultSet rs = stmt.executeQuery()) {
                List<Student> students = new ArrayList<>();
                while (rs.next()) {
                    students.add(mapResultSetToStudent(rs));
                }

                logger.info("Found {} students by name='{}', minGrade={}", students.size(), namePattern, minGrade);
                return students;
            }
        } catch (SQLException e) {
            logger.error("Error finding students by name='{}', minGrade={}", namePattern, minGrade, e);
            throw new RuntimeException("Failed to find students by name=" + namePattern + ", minGrade=" + minGrade, e);
        }
    }

    @Override
    public List<Student> findByNameAndMaxAge(String namePattern, int maxAge) {
        logger.debug("Finding students by name='{}', maxAge={}", namePattern, maxAge);

        try (Connection conn = connectionManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(FIND_BY_NAME_AND_MAX_AGE)) {
            stmt.setString(1, "%" + namePattern + "%");
            stmt.setInt(2, maxAge);

            try (ResultSet rs = stmt.executeQuery()) {
                List<Student> students = new ArrayList<>();
                while (rs.next()) {
                    students.add(mapResultSetToStudent(rs));
                }

                logger.info("Found {} students by name='{}', maxAge={}", students.size(), namePattern, maxAge);
                return students;
            }
        } catch (SQLException e) {
            logger.error("Error finding students by name='{}', maxAge={}", namePattern, maxAge, e);
            throw new RuntimeException("Failed to find students by name=" + namePattern + ", maxAge=" + maxAge, e);
        }
    }
}
