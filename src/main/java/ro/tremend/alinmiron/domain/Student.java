package ro.***REMOVED***.alinmiron.domain;

import java.time.LocalDate;
import java.time.Period;

import org.apache.commons.validator.routines.EmailValidator;

import ro.***REMOVED***.alinmiron.domain.exceptions.InvalidStudentDataException;

/**
 * Student domain entity with embedded business rules.
 * Rich domain model approach. DDD.
 */
public class Student {
    private Integer id;
    private String name;
    private String email;
    private int age;
    private LocalDate enrollmentDate;
    private double grade;

    // Constructor for new students
    public Student(String name, String email, int age, LocalDate enrollmentDate, double grade) {
        validateName(name);
        validateEmail(email);
        validateAge(age);
        validateEnrollmentDate(enrollmentDate);
        validateGrade(grade);

        this.name = name;
        this.email = email;
        this.age = age;
        this.enrollmentDate = enrollmentDate;
        this.grade = grade;
    }

    // Constructor for existing students
    public Student(Integer id, String name, String email, int age, LocalDate enrollmentDate, double grade) {
        this(name, email, age, enrollmentDate, grade);
        this.id = id;
    }

    // Validation methods

    private void validateGrade(double grade) {
        if (grade < 0.0 || grade > 10.0) {
            throw new InvalidStudentDataException("Student grade must be between 0.0 and 10.0");
        }
    }

    private void validateEnrollmentDate(LocalDate enrollmentDate) {
        if (enrollmentDate == null) {
            throw new InvalidStudentDataException("Student enrollment date cannot be null");
        }
        if (enrollmentDate.isAfter(LocalDate.now())) {
            throw new InvalidStudentDataException("Student enrollment date cannot be in the future");
        }
    }

    private void validateAge(int age) {
        if (age <= 0) {
            throw new InvalidStudentDataException("Student age must be greater than 0");
        }
        if (age > 120) {
            throw new InvalidStudentDataException("Student age must be less than 120 years");
        }
    }

    private void validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new InvalidStudentDataException("Student email cannot be empty");
        }
        if (!EmailValidator.getInstance().isValid(email)) {
            throw new InvalidStudentDataException("Invalid email format");
        }
    }

    private void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidStudentDataException("Student name cannot be empty");
        }
        if (name.length() > 255) {
            throw new InvalidStudentDataException("Student name must be between 3 and 255 characters");
        }
    }

    // Business rules
    public void updateGrade(double newGrade) {
        validateGrade(newGrade);
        this.grade = newGrade;
    }

    public void updateEmail(String newEmail) {
        validateEmail(newEmail);
        this.email = newEmail;
    }

    public boolean isHonorStudent() {
        return grade >= 9.0;
    }

    public boolean isPassingStudent() {
        return grade >= 5.0;
    }

    public boolean isFailingStudent() {
        return grade < 5.0;
    }

    public int getYearsSinceEnrollment() {
        return Period.between(enrollmentDate, LocalDate.now()).getYears();
    }

    public String getGradeCategory() {
        if (grade >= 9.0) {
            return "Excellent";
        } else if (grade >= 8.0) {
            return "Very Good";
        } else if (grade >= 7.0) {
            return "Good";
        } else if (grade >= 6.0) {
            return "Average";
        } else if (grade >= 5.0) {
            return "Below Average";
        } else {
            return "Failing";
        }
    }

    // Getters and setters
    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public int getAge() {
        return age;
    }

    public LocalDate getEnrollmentDate() {
        return enrollmentDate;
    }

    public double getGrade() {
        return grade;
    }

    public void setGrade(double grade) {
        validateGrade(grade);
        this.grade = grade;
    }

    public void setEmail(String email) {
        validateEmail(email);
        this.email = email;
    }

    public void setName(String name) {
        validateName(name);
        this.name = name;
    }

    public void setAge(int age) {
        validateAge(age);
        this.age = age;
    }

    public void setEnrollmentDate(LocalDate enrollmentDate) {
        validateEnrollmentDate(enrollmentDate);
        this.enrollmentDate = enrollmentDate;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    // Equals method
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Student other = (Student) obj;
        return email.equals(other.email);
    }

    // Hashcode method
    @Override
    public int hashCode() {
        return email.hashCode();
    }

    // ToString method
    @Override
    public String toString() {
        return "Student [id=" + id + ", name=" + name + ", email=" + email + ", age=" + age + ", enrollmentDate="
                + enrollmentDate + ", grade=" + grade + "]";
    }
}
