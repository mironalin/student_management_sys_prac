package ro.***REMOVED***.alinmiron.domain;

import java.util.List;
import java.util.Optional;

/**
 * Domain repository contract for Student persistence.
 */
public interface StudentRepository {

    // CRUD operations
    Student save(Student student);

    Optional<Student> findById(Integer id);

    List<Student> findAll();

    void deleteById(Integer id);

    boolean existsById(Integer id);

    void updateStudentEmailById(Integer id, String email);

    // Bulk operations for Excel import
    void saveAll(List<Student> students);

    // Domain specific queries
    List<Student> findByNameContaining(String namePattern);

    Optional<Student> findByEmail(String email);

    List<Student> findByAgeGreaterThan(int age);

    List<Student> findByGradeGreaterThanEqual(double minGrade);

    // Pagination
    List<Student> findAll(int offset, int limit);

    long count();

    // Business queries
    List<Student> findHonorStudents();

    List<Student> findPassingStudents();

    List<Student> findFailingStudents();

    // Multi-criteria search
    List<Student> findByNameAndMinGradeAndMaxAge(String namePattern, double minGrade, int maxAge);

    List<Student> findByMinGradeAndMaxAge(double minGrade, int maxAge);

    List<Student> findByNameAndMinGrade(String namePattern, double minGrade);

    List<Student> findByNameAndMaxAge(String namePattern, int maxAge);
}
