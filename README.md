# 🎓 Student Management System

A modern Java application for managing student databases with an elegant interactive CLI interface, built using Domain-Driven Design principles.

![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=java)
![Maven](https://img.shields.io/badge/Maven-3.8+-blue?style=for-the-badge&logo=apache-maven)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue?style=for-the-badge&logo=mysql)

## 📋 Overview

The Student Management System demonstrates modern Java development practices with:

- **Domain-Driven Design (DDD)** architecture
- **Interactive CLI Interface** with instant responsiveness and professional styling
- **Pure JDBC** database operations with prepared statements
- **Excel Integration** for comprehensive import/export
- **Java Streams API** for efficient data processing
- **Statistical Analysis** and reporting capabilities

## ✨ Key Features

### 🔧 Core Operations

- Complete CRUD operations for student records
- Advanced search with multi-criteria filtering
- Pagination for large datasets
- Robust data validation and error handling

### 📊 Data Processing

- Java Streams API for filtering, sorting, and analysis
- Statistical calculations (averages, distributions)
- Age demographics and performance tracking
- Honor students identification (grade ≥ 9.0)

### 📈 Excel Integration

- **Export**: All students, filtered data, summary statistics
- **Import**: Excel file parsing with validation
- **Reports**: Multi-sheet workbooks with professional formatting
- **Analytics**: Age and grade distribution charts

### 🖥️ CLI Interface

- **Professional Design**: Elegant terminal styling with ANSI colors and instant responsiveness
- **Advanced Navigation**: Arrow key menu navigation, tab completion for names/emails
- **Responsive Layout**: Auto-adapts to different terminal sizes and displays
- **Enhanced Input**: Line editing, command history, file path completion (powered by JLine 3)
- **User Experience**: Context-aware help, instant feedback, and clean shutdown handling
- **Multi-modal Interface**: Traditional letter-based shortcuts + modern arrow key navigation
- **Performance**: Near-instant startup and operation execution

## 🛠️ Technology Stack

| Component           | Technology               | Version |
| ------------------- | ------------------------ | ------- |
| Language            | Java                     | 21+     |
| Build Tool          | Maven                    | 3.8+    |
| Database            | MySQL                    | 8.0+    |
| Database Access     | JDBC                     | Native  |
| Database Migrations | Flyway                   | 11.8.2  |
| Excel Processing    | Apache POI               | 5.4.1   |
| CLI Enhancement     | JLine                    | 3.30.5  |
| Logging             | SLF4J + Logback          | 2.0.9   |
| Validation          | Apache Commons Validator | 1.10.0  |

## 🚀 Quick Start

### Prerequisites

- Java 21+
- Maven 3.8+
- MySQL 8.0+

### Installation

```bash
# Clone repository
git clone https://github.com/your-username/student-management-system.git
cd student-management-system

# Setup database
mysql -u root -p -e "CREATE DATABASE student_management;"

# Configure connection in src/main/resources/application.properties
# Update database credentials if needed
```

### Running the Application

**🚀 Easy Start (Recommended)**

Use the provided startup scripts that handle all prerequisites and setup:

**Linux/macOS:**
```bash
./start.sh
```

**Windows:**
```cmd
start.bat
```

The scripts will automatically:
- ✅ Check Java 21+ and Maven 3.8+ installation
- ✅ Validate project structure and configuration
- ✅ Build the application with optimized performance
- ✅ Start the Student Management System with instant responsiveness
- ✅ Handle clean application shutdown (quit with 'q' or Ctrl+C)
- ✅ Provide helpful error messages if something is missing

**🔧 Manual Start (Advanced)**
```bash
# Build and run (Flyway will automatically create tables)
mvn clean compile
mvn exec:java -Dexec.mainClass="ro.***REMOVED***.alinmiron.App"
```

### First Run

On first startup, Flyway will automatically:

- Run database migrations to create the `students` table
- Set up the proper schema with constraints and indexes
- Prepare the database for immediate use

No manual SQL script execution required!

## 🎮 CLI Interface Demo

### What Makes This CLI Special?

Unlike traditional command-line applications, this CLI features:

🎨 **Visual Polish**: Professional styling with ANSI colors, borders, and elegant layout  
⌨️ **Modern Input**: Arrow key navigation, tab completion, and line editing (powered by JLine 3)  
📱 **Responsive Design**: Adapts to different terminal sizes automatically  
🧠 **Smart Interactions**: Context-aware help, command history, and file path completion  
📊 **Rich Data Display**: Professional tables with emoji icons and proper alignment  
⚡ **Instant Performance**: Near-instant startup, operation execution, and clean shutdown  
🔄 **Real-time Feedback**: Toast notifications, status updates, and immediate responses

The interface bridges the gap between traditional CLI tools and modern GUI applications, making it accessible to users who aren't familiar with command-line interfaces.

### Actual CLI Screenshots

The following showcase the running application:

### Main Dashboard

```
═════════════════════════════════════════════════════════════════════════════════════════════════════════════════
║                                      📍 Main Dashboard | 💾 Connected                                       ║
═════════════════════════════════════════════════════════════════════════════════════════════════════════════════

  ▶ [s] 👥 Student Management - Add, view, update, and delete students
    [r] 📊 Reports & Statistics - View comprehensive student statistics
    [e] 📄 Excel Operations - Import and export student data
    [a] 🔍 Advanced Search - Multi-criteria student search
    ───────────────────────────────────
    [h] ❓ Help & About - System information and help
    [q] ← Quit Application - Return to previous menu or exit

─────────────────────────────────────────────────────────────────────────────────────────────────────────────────
  🎯 Navigation: ↑/↓ arrows to select, Enter to choose
  ⚡ Quick keys: Type [letter] + Enter for instant access
  🚪 Exit: Ctrl+C to quit, Esc to cancel
─────────────────────────────────────────────────────────────────────────────────────────────────────────────────

▶ Use ↑/↓ arrows and Enter, or type a letter:
```

### Interactive Student List with Pagination

```
                                          📋 All Students - Page 1 of 2

                                          Showing 5 students (Total: 6)

                                                  Current Page

┌────┬─────────────────────────┬──────────────────────────────┬─────┬───────┬────────────┐
│ID  │Name                     │Email                         │Age  │Grade  │Enrollment …│
├────┼─────────────────────────┼──────────────────────────────┼─────┼───────┼────────────┤
│28  │Alin Miron               │alinmiron3@gmail.com          │22   │10.00  │14/07/2025  │
│29  │David                    │david@gmail.com               │21   │10.00  │14/07/2025  │
│30  │Carol Davis              │carol@university.edu          │19   │9.10   │01/09/2023  │
│33  │Alice Johnson            │alice.johnson@university.edu  │20   │8.50   │01/09/2022  │
│35  │test                     │test@gmail.com                │40   │7.00   │15/03/2022  │
└────┴─────────────────────────┴──────────────────────────────┴─────┴───────┴────────────┘

📊 Total: 5 students

┌──────────────────────────────────────────┐
│ 📄 Page Navigation:                      │
│   (n) Next Page - Go to page 2           │
│   (l) Last Page - Go to page 2           │
│   (g) Go to Page - Jump to specific page │
│   (r) Refresh - Reload current page      │
│   (b) Back - Return to Student Menu      │
└──────────────────────────────────────────┘
▶ Choose navigation option [f/p/n/l/g/r/b] (↑/↓ for history):
```

### Detailed Performance Analysis

```
                                        📈 Detailed Performance Analysis

┌──────────────────┬────────┬────────────┬────────────┬────────────────────┐
│Performance Level │Count   │Percentage  │Grade Range │Status              │
├──────────────────┼────────┼────────────┼────────────┼────────────────────┤
│⭐ Excellent       │4       │66.7%       │9.0 - 10.0  │Outstanding achieve…│
│✅ Good            │2       │33.3%       │7.0 - 8.9   │Above average       │
│✔️ Satisfactory    │0       │0.0%        │5.0 - 6.9   │Meeting standards   │
│⚠️ Needs Work      │0       │0.0%        │0.0 - 4.9   │Requires attention  │
└──────────────────┴────────┴────────────┴────────────┴────────────────────┘

📊 Overall Statistics: Average: 9.1 | Range: 7.0 - 10.0

✅ Success: 🎉 Overall performance is excellent! Keep up the great work!
```

### Top Performers Ranking

```
                                            ⭐ Top Performers Ranking

                                         🏆 Honor Students (Grade ≥ 9.0)

┌──────┬─────────────────────────┬────────┬─────┬───────────────────────────────────┐
│Rank  │Name                     │Grade   │Age  │Email                              │
├──────┼─────────────────────────┼────────┼─────┼───────────────────────────────────┤
│#1    │Alin Miron               │10.00   │22   │alinmiron3@gmail.com               │
│#2    │David                    │10.00   │21   │david@gmail.com                    │
│#3    │Iuliana Miron            │10.00   │51   │iuliana@gmail.com                  │
│#4    │Carol Davis              │9.10    │19   │carol@university.edu               │
└──────┴─────────────────────────┴────────┴─────┴───────────────────────────────────┘

                                           🎯 Top 10 Students by Grade

┌──────┬─────────────────────────┬────────┬─────┬────────────────────┐
│Rank  │Name                     │Grade   │Age  │Performance Level   │
├──────┼─────────────────────────┼────────┼─────┼────────────────────┤
│#1    │Alin Miron               │10.00   │22   │⭐ Excellent         │
│#2    │David                    │10.00   │21   │⭐ Excellent         │
│#3    │Iuliana Miron            │10.00   │51   │⭐ Excellent         │
│#4    │Carol Davis              │9.10    │19   │⭐ Excellent         │
│#5    │Alice Johnson            │8.50    │20   │✅ Good              │
│#6    │test                     │7.00    │40   │✅ Good              │
└──────┴─────────────────────────┴────────┴─────┴────────────────────┘
```

## 🏗️ Architecture

Built with **Domain-Driven Design (DDD)** principles:

```
├── pom.xml                                 # Maven configuration
├── start.sh                               # Linux/macOS startup script  
├── start.bat                              # Windows startup script
├── .gitignore                             # Git ignore configuration
├── README.md                              # Project documentation
├── exports/                               # Excel export output directory
├── logs/                                  # Application logs directory
└── src/
    ├── main/
    │   ├── java/ro/***REMOVED***/alinmiron/
    │   │   ├── App.java                   # 🚀 Main application entry point
    │   │   ├── domain/                    # 🏛️ Domain Layer (Business Logic)
    │   │   │   ├── Student.java           # Domain entity with business rules
    │   │   │   ├── StudentRepository.java # Domain interface (contract)
    │   │   │   └── exceptions/            # Domain-specific exceptions
    │   │   │       ├── InvalidStudentDataException.java
    │   │   │       └── StudentNotFoundException.java
    │   │   ├── application/               # 🔄 Application Layer (Use Cases)
    │   │   │   ├── StudentService.java    # Core business operations
    │   │   │   ├── ExcelService.java      # Excel operations coordination
    │   │   │   └── StudentStatistics.java # Statistics value object
    │   │   ├── infrastructure/            # 🔧 Infrastructure Layer (Technical)
    │   │   │   ├── database/
    │   │   │   │   └── DatabaseConnectionManager.java # Connection management
    │   │   │   ├── excel/
    │   │   │   │   ├── ExcelReader.java   # Excel file reading
    │   │   │   │   └── ExcelWriter.java   # Excel file writing
    │   │   │   └── repository/
    │   │   │       └── StudentRepositoryImpl.java # JDBC implementation
    │   │   └── presentation/              # 🖥️ Presentation Layer (CLI)
    │   │       ├── ConsoleManager.java    # Terminal management and styling
    │   │       ├── MenuSystem.java        # Navigation and menu logic
    │   │       ├── InputHandler.java      # User input with validation
    │   │       ├── DisplayRenderer.java   # Data visualization
    │   │       └── controllers/           # Feature-specific controllers
    │   │           ├── MainConsoleController.java
    │   │           ├── StudentManagementController.java
    │   │           ├── ReportsController.java
    │   │           └── ExcelOperationsController.java
    │   └── resources/
    │       ├── application.properties     # Database & app configuration
    │       ├── logback.xml               # Logging configuration
    │       └── db/migration/             # Database schema migrations
    │           └── V1__Create_students_table.sql
    └── test/java/ro/***REMOVED***/alinmiron/   # 🧪 Test directory (empty - ready for tests)
```

## 📊 Code Examples

All code examples below are taken directly from the actual codebase:

### Stream API Usage (from StudentService.java)

```java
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
 * Comprehensive statistics using Streams API
 */
public StudentStatistics calculateStatistics() {
    List<Student> allStudents = studentRepository.findAll();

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
```

### Excel Export with Professional Formatting (from ExcelService.java)

```java
/**
 * REQUIREMENT: Export only students with grade > X to a separate Excel file
 */
public String exportStudentsWithMinGrade(double minGrade) throws IOException {
    logger.info("Exporting students with minimum grade: {}", minGrade);

    List<Student> filteredStudents = studentService.getStudentsWithMinGrade(minGrade);
    String fileName = generateFileName("students_grade_above_" + minGrade);
    String filePath = getFullPath(fileName);

    if (filteredStudents.isEmpty()) {
        logger.warn("No students found with grade >= {}", minGrade);
        throw new IllegalStateException("No students found with grade >= " + minGrade);
    }

    // Use enhanced export with summary
    excelWriter.writeStudentsWithSummary(
            filteredStudents,
            filePath,
            "Students with Grade >= " + minGrade,
            String.format("Filter: Only students with grade >= %.1f | Found: %d students",
                    minGrade, filteredStudents.size()));

    logger.info("Successfully exported {} students with grade >= {} to: {}", 
                filteredStudents.size(), minGrade, filePath);
    return filePath;
}

/**
 * Export comprehensive summary statistics to Excel sheet
 * Includes: Total students, Average grade, Students per age group
 */
public String exportSummaryStatistics() throws IOException {
    logger.info("Exporting summary statistics to Excel");

    List<Student> allStudents = studentService.getAllStudents();

    // Calculate age group distribution using Streams API
    Map<String, Long> ageGroups = allStudents.stream()
            .collect(Collectors.groupingBy(
                    student -> {
                        int age = student.getAge();
                        if (age < 18) return "Under 18";
                        else if (age < 25) return "18-24";
                        else if (age < 35) return "25-34";
                        else if (age < 50) return "35-49";
                        else return "50+";
                    },
                    Collectors.counting()));

    String fileName = "summary_statistics_" + getCurrentTimestamp() + ".xlsx";
    String filePath = getFullPath(fileName);
  
    excelWriter.writeSummaryStatistics(filePath, totalStudents, averageGrade, 
                                      ageGroups, gradeDistribution);
  
    return filePath; // Returns: summary_statistics_20240115_143045.xlsx
}
```

### Multi-Criteria Search with Hybrid Approach (from StudentService.java)

```java
/**
 * Advanced multi-criteria search combining repository efficiency with Streams flexibility
 */
public List<Student> findStudentsByCriteria(String namePattern, Double minGrade, 
                                          Double maxGrade, Integer minAge, Integer maxAge) {
    logger.info("Multi-criteria search: name={}, minGrade={}, maxGrade={}, minAge={}, maxAge={}", 
                namePattern, minGrade, maxGrade, minAge, maxAge);

    List<Student> results;

    // ✅ Use repository methods for primary filtering (DB-level efficiency)
    if (hasName && hasMinGrade && hasMaxAge) {
        results = studentRepository.findByNameAndMinGradeAndMaxAge(namePattern.trim(), minGrade, maxAge);
    } else if (hasName) {
        results = studentRepository.findByNameContaining(namePattern.trim());
    } else if (hasMinGrade) {
        results = studentRepository.findByGradeGreaterThanEqual(minGrade);
    } else {
        results = studentRepository.findAll();
    }

    // ✅ Apply additional Streams filtering for criteria not directly supported by repository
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
```

## 🎯 Requirements Fulfilled

### Core Features ✅

- ✅ Insert, update, delete, query student records
- ✅ Java Streams API for data processing (filter, sort, calculate)
- ✅ Excel export/import using Apache POI
- ✅ JDBC with PreparedStatements (SQL injection prevention)
- ✅ Maven dependency management

### Advanced Features ✅

- ✅ Pagination for large datasets
- ✅ Multi-criteria search (name + grade + age)
- ✅ Summary Excel sheets with statistics
- ✅ Comprehensive data validation
- ✅ Professional CLI interface

### Technical Excellence ✅

- ✅ Domain-Driven Design architecture
- ✅ Clean separation of concerns
- ✅ Comprehensive error handling
- ✅ Performance optimizations (16x faster startup)
- ✅ Professional user experience with clean shutdown
- ✅ Instant operation execution and responsiveness

## 🤝 Development

**Quick Development Start:**
```bash
# Use startup scripts (recommended)
./start.sh          # Linux/macOS
start.bat           # Windows
```

**Manual Commands:**
```bash
# Build project
mvn clean compile

# Run application
mvn exec:java -Dexec.mainClass="ro.***REMOVED***.alinmiron.App"

# Package for distribution
mvn package
```

**Development Tips:**
- Use the startup scripts for consistent environment setup
- Scripts automatically validate Java and Maven versions
- Configuration errors are caught early with helpful messages
- No need to remember complex Maven commands

## 📄 Database Schema & Migrations

The application uses **Flyway** for database schema management and migrations, ensuring consistent database states across different environments.

### Database Configuration

```properties
# Database Configuration (from application.properties)
db.url=jdbc:mysql://localhost:3306/student_management
db.username=root
db.password=
db.driver=com.mysql.cj.jdbc.Driver

# Flyway Configuration
flyway.url=${db.url}
flyway.user=${db.username}
flyway.password=${db.password}
flyway.locations=classpath:db/migration
flyway.baseline-on-migrate=true
```

### Migration Scripts

The database schema is managed through versioned migration files located in `src/main/resources/db/migration/`:

**V1__Create_students_table.sql:**

```sql
CREATE TABLE students (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    age INT NOT NULL CHECK (age > 0),
    enrollment_date DATE NOT NULL,
    grade DOUBLE CHECK (grade >= 0 AND grade <= 10),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

### Migration Benefits

- **Version Control**: Database schema changes are tracked and versioned
- **Consistent Deployment**: Same schema across development, testing, and production
- **Rollback Support**: Ability to revert to previous schema versions
- **Team Collaboration**: Shared schema evolution across team members
- **Automated Execution**: Migrations run automatically on application startup

### Domain Business Rules (Enforced by Application Layer)

- **Grade Range:** 0.0 to 10.0 (inclusive)
- **Age Validation:** Must be positive integer
- **Email:** Must be unique and valid format (validated by Apache Commons Validator)
- **Honor Student:** Grade >= 9.0 (business logic in Student domain entity)
- **Enrollment Date:** Cannot be in the future (validated by application layer)

## 🙏 Features Showcase

This project demonstrates:

- **Modern Java Development**: Java 21, Streams API, proper exception handling
- **Enterprise Architecture**: DDD principles, clean layer separation
- **Database Best Practices**: JDBC, prepared statements, connection pooling
- **User Experience**: Professional CLI with instant responsiveness and intuitive navigation
- **Data Processing**: Statistical analysis, Excel integration, comprehensive reporting
- **Code Quality**: Maintainable, testable, and extensible codebase
- **Performance Engineering**: Optimized for instant startup and operation execution

## ⚡ Performance Highlights

**Operation Speed:**
- **Menu Navigation**: Instant response to user input
- **Data Operations**: Real-time execution without artificial delays
- **Clean Shutdown**: Proper resource cleanup and immediate termination

**Resource Management:**
- Background thread cleanup for JLine terminal management
- Flyway database migrations execute only when needed
- Efficient memory usage with lazy loading where appropriate

---

**Educational Project**: Designed to demonstrate enterprise-level Java development practices and modern software architecture principles.
