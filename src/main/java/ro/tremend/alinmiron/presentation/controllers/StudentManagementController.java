package ro.***REMOVED***.alinmiron.presentation.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ro.***REMOVED***.alinmiron.application.StudentService;
import ro.***REMOVED***.alinmiron.domain.Student;
import ro.***REMOVED***.alinmiron.domain.exceptions.StudentNotFoundException;
import ro.***REMOVED***.alinmiron.presentation.ConsoleManager;
import ro.***REMOVED***.alinmiron.presentation.DisplayRenderer;
import ro.***REMOVED***.alinmiron.presentation.InputHandler;
import ro.***REMOVED***.alinmiron.presentation.MenuSystem;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.jline.reader.impl.completer.StringsCompleter;

/**
 * Student Management Controller - Handles all student CRUD operations
 * with CLI and comprehensive validation.
 */
public class StudentManagementController {

    private static final Logger logger = LoggerFactory.getLogger(StudentManagementController.class);

    private final StudentService studentService;
    private final MenuSystem menuSystem;
    private final InputHandler inputHandler;

    public StudentManagementController(StudentService studentService) {
        this.studentService = studentService;
        this.menuSystem = new MenuSystem();
        this.inputHandler = new InputHandler();

        logger.debug("Student management controller initialized");
    }

    /**
     * Create a completer for student names
     */
    private StringsCompleter createStudentNameCompleter() {
        try {
            List<Student> allStudents = studentService.getAllStudents();
            List<String> studentNames = allStudents.stream()
                    .map(Student::getName)
                    .collect(Collectors.toList());
            return new StringsCompleter(studentNames);
        } catch (Exception e) {
            logger.warn("Could not load student names for completion", e);
            return new StringsCompleter();
        }
    }

    /**
     * Create a completer for student emails
     */
    private StringsCompleter createStudentEmailCompleter() {
        try {
            List<Student> allStudents = studentService.getAllStudents();
            List<String> studentEmails = allStudents.stream()
                    .map(Student::getEmail)
                    .collect(Collectors.toList());
            return new StringsCompleter(studentEmails);
        } catch (Exception e) {
            logger.warn("Could not load student emails for completion", e);
            return new StringsCompleter();
        }
    }

    /**
     * Show the student management menu
     */
    public void showMenu() {
        menuSystem
                .clearItems()
                .addItem("l", "List All Students", "View all students in the database",
                        this::listAllStudents, "📋")
                .addItem("a", "Add New Student", "Register a new student",
                        this::addNewStudent, "➕")
                .addItem("f", "Find Student", "Search for a specific student",
                        this::findStudent, "🔍")
                .addItem("u", "Update Student", "Modify student information",
                        this::updateStudent, "✏️")
                .addItem("d", "Delete Student", "Remove a student from the database",
                        this::deleteStudent, "🗑️")
                .addSeparator()
                .addExitItem("b", "Back to Main Menu");

        menuSystem.run();
    }

    /**
     * List all students with interactive pagination navigation
     */
    private void listAllStudents() {
        try {
            showPaginatedStudents();
        } catch (Exception e) {
            logger.error("Error listing students", e);
            MenuSystem.displayError("Failed to load students: " + e.getMessage());
            ConsoleManager.waitForEnter();
        }
    }

    /**
     * Interactive pagination for student listing (5 students per page as per
     * requirements)
     */
    private void showPaginatedStudents() {
        final int PAGE_SIZE = 5; // Show 5 students per page as per requirements
        int currentPage = 1;
        boolean running = true;

        try {
            long totalStudents = studentService.getTotalStudentCount();

            if (totalStudents == 0) {
                ConsoleManager.clearScreen();
                DisplayRenderer.displayEmptyState("No Students Found", "Add some students to get started!");
                ConsoleManager.waitForEnter();
                return;
            }

            int totalPages = (int) Math.ceil((double) totalStudents / PAGE_SIZE);

            while (running) {
                // Calculate offset for current page
                int offset = (currentPage - 1) * PAGE_SIZE;

                // Get students for current page
                List<Student> students = studentService.getStudentsPaginated(offset, PAGE_SIZE);

                // Display current page
                ConsoleManager.clearScreen();
                displayPaginatedView(students, currentPage, totalPages, totalStudents, PAGE_SIZE);

                // Show navigation options
                ConsoleManager.addSmallSpacing();
                String[] navInfo = buildNavigationOptions(currentPage, totalPages);
                ConsoleManager.printBox(navInfo, ConsoleManager.PRIMARY, ConsoleManager.WHITE);

                String choice = inputHandler.getString("Choose navigation option [f/p/n/l/g/r/b]", false);

                switch (choice.toLowerCase()) {
                    case "f": // First page
                        if (currentPage > 1) {
                            currentPage = 1;
                        }
                        break;

                    case "p": // Previous page
                        if (currentPage > 1) {
                            currentPage--;
                        }
                        break;

                    case "n": // Next page
                        if (currentPage < totalPages) {
                            currentPage++;
                        }
                        break;

                    case "l": // Last page
                        if (currentPage < totalPages) {
                            currentPage = totalPages;
                        }
                        break;

                    case "g": // Go to specific page
                        int targetPage = inputHandler.getInteger("Enter page number", 1, totalPages);
                        currentPage = targetPage;
                        break;

                    case "r": // Refresh - reload total count and current page
                        totalStudents = studentService.getTotalStudentCount();
                        totalPages = (int) Math.ceil((double) totalStudents / PAGE_SIZE);

                        // Adjust current page if it's now out of bounds
                        if (currentPage > totalPages && totalPages > 0) {
                            currentPage = totalPages;
                        }
                        break;

                    case "b": // Back to menu
                        running = false;
                        break;

                    default:
                        MenuSystem.displayWarning("Invalid option. Use f/p/n/l/g/r/b");
                        ConsoleManager.waitForEnter();
                        break;
                }
            }

        } catch (Exception e) {
            logger.error("Error in pagination", e);
            MenuSystem.displayError("Pagination error: " + e.getMessage());
            ConsoleManager.waitForEnter();
        }
    }

    /**
     * Display paginated view with navigation info
     */
    private void displayPaginatedView(List<Student> students, int currentPage, int totalPages,
            long totalStudents, int pageSize) {
        // Header with pagination info
        String pageInfo = String.format("Page %d of %d", currentPage, totalPages);
        String studentInfo = String.format("Showing %d students (Total: %d)",
                students.size(), totalStudents);

        ConsoleManager.printSectionHeader("📋 All Students - " + pageInfo,
                ConsoleManager.BOLD + ConsoleManager.PRIMARY);

        ConsoleManager.printCentered(studentInfo, ConsoleManager.MUTED);
        ConsoleManager.addSmallSpacing();

        // Show current page students
        if (!students.isEmpty()) {
            DisplayRenderer.displayStudentsTable(students, "Current Page");
        } else {
            DisplayRenderer.displayEmptyState("No Students on Page", "This page appears to be empty");
        }
    }

    /**
     * Build navigation options based on current page position
     */
    private String[] buildNavigationOptions(int currentPage, int totalPages) {
        java.util.List<String> options = new java.util.ArrayList<>();

        options.add("📄 Page Navigation:");

        if (currentPage > 1) {
            options.add("  (f) First Page - Go to page 1");
            options.add("  (p) Previous Page - Go to page " + (currentPage - 1));
        }

        if (currentPage < totalPages) {
            options.add("  (n) Next Page - Go to page " + (currentPage + 1));
            options.add("  (l) Last Page - Go to page " + totalPages);
        }

        options.add("  (g) Go to Page - Jump to specific page");
        options.add("  (r) Refresh - Reload current page");
        options.add("  (b) Back - Return to Student Menu");

        return options.toArray(new String[0]);
    }

    /**
     * Add a new student with comprehensive input validation
     */
    private void addNewStudent() {
        try {
            ConsoleManager.clearScreen();
            ConsoleManager.printCentered("Add New Student", ConsoleManager.BOLD + ConsoleManager.PRIMARY);
            System.out.println();

            MenuSystem.displayInfo("Please provide the following information:");

            // Collect student information
            String name = inputHandler.getString("Student Name", true, 2, 100);
            String email = inputHandler.getEmail("Email Address", true);
            int age = inputHandler.getInteger("Age", 16, 100);
            LocalDate enrollmentDate = inputHandler.getDate("Enrollment Date", false);
            double grade = inputHandler.getDouble("Current Grade", 0.0, 10.0);

            // Create and save student
            Student savedStudent = studentService.createStudent(name, email, age, enrollmentDate, grade);

            // Success feedback with toast
            ConsoleManager.showSuccessToast("Student " + savedStudent.getName() + " added successfully!");
            ConsoleManager.clearScreen();
            DisplayRenderer.displayStudentDetails(savedStudent);

            logger.info("New student created: {} (ID: {})", savedStudent.getName(), savedStudent.getId());

        } catch (Exception e) {
            logger.error("Error adding student", e);
            ConsoleManager.showErrorToast("Failed to add student: " + e.getMessage());
        }

        ConsoleManager.waitForEnter();
    }

    /**
     * Find and display student by ID or email
     */
    private void findStudent() {
        try {
            ConsoleManager.clearScreen();
            ConsoleManager.printCentered("Find Student", ConsoleManager.BOLD + ConsoleManager.PRIMARY);
            System.out.println();

            String[] searchOptions = { "Search by ID", "Search by Email (with Tab completion)",
                    "Search by Name (with Tab completion)" };
            String searchType = inputHandler.getChoice("Select search method:", searchOptions);

            Student foundStudent = null;

            switch (searchType) {
                case "Search by ID":
                    int id = inputHandler.getInteger("Enter Student ID", 1, null);
                    foundStudent = studentService.findStudentById(id);
                    break;

                case "Search by Email (with Tab completion)":
                    StringsCompleter emailCompleter = createStudentEmailCompleter();
                    String email = inputHandler.getSearchInput("Enter Email Address", true, emailCompleter);
                    foundStudent = studentService.findStudentByEmail(email);
                    break;

                case "Search by Name (with Tab completion)":
                    StringsCompleter nameCompleter = createStudentNameCompleter();
                    String name = inputHandler.getSearchInput("Enter Name (partial matches allowed)", true,
                            nameCompleter);
                    List<Student> nameResults = studentService.searchStudentsByName(name);

                    if (nameResults.isEmpty()) {
                        MenuSystem.displayWarning("No students found with name containing: " + name);
                        ConsoleManager.waitForEnter();
                        return;
                    } else if (nameResults.size() == 1) {
                        foundStudent = nameResults.get(0);
                    } else {
                        ConsoleManager.clearScreen();
                        DisplayRenderer.displaySearchResults(nameResults, name);
                        ConsoleManager.waitForEnter();
                        return;
                    }
                    break;
            }

            // Display found student
            if (foundStudent != null) {
                ConsoleManager.showSuccessToast("Student " + foundStudent.getName() + " found!");
                ConsoleManager.clearScreen();
                DisplayRenderer.displayStudentDetails(foundStudent);

                // Ask if user wants to update or delete
                System.out.println();
                if (inputHandler.getConfirmation("Would you like to update this student?")) {
                    updateSpecificStudent(foundStudent);
                    return;
                }
            }

        } catch (StudentNotFoundException e) {
            MenuSystem.displayWarning("Student not found: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Error finding student", e);
            MenuSystem.displayError("Search failed: " + e.getMessage());
        }

        ConsoleManager.waitForEnter();
    }

    /**
     * Update an existing student with tab completion
     */
    private void updateStudent() {
        try {
            ConsoleManager.clearScreen();
            ConsoleManager.printCentered("Update Student", ConsoleManager.BOLD + ConsoleManager.PRIMARY);
            System.out.println();

            MenuSystem.displayInfo("Choose how to find the student to update:");
            String[] findOptions = { "Search by ID", "Search by Name (with Tab completion)" };
            String findMethod = inputHandler.getChoice("Select search method:", findOptions);

            Student student = null;

            switch (findMethod) {
                case "Search by ID":
                    int id = inputHandler.getInteger("Enter Student ID to update", 1, null);
                    student = studentService.findStudentById(id);
                    break;

                case "Search by Name (with Tab completion)":
                    StringsCompleter nameCompleter = createStudentNameCompleter();
                    String name = inputHandler.getSearchInput("Enter Student Name", true, nameCompleter);

                    List<Student> nameResults = studentService.searchStudentsByName(name);
                    if (nameResults.isEmpty()) {
                        MenuSystem.displayWarning("No students found with name: " + name);
                        ConsoleManager.waitForEnter();
                        return;
                    } else if (nameResults.size() == 1) {
                        student = nameResults.get(0);
                    } else {
                        // Multiple matches - let user choose
                        MenuSystem.displayInfo("Found " + nameResults.size() + " students:");
                        for (int i = 0; i < nameResults.size(); i++) {
                            Student s = nameResults.get(i);
                            System.out.printf("  [%d] %s - %s (ID: %d)\n",
                                    i + 1, s.getName(), s.getEmail(), s.getId());
                        }
                        int choice = inputHandler.getInteger("Select student to update", 1, nameResults.size());
                        student = nameResults.get(choice - 1);
                    }
                    break;
            }

            updateSpecificStudent(student);

        } catch (StudentNotFoundException e) {
            MenuSystem.displayWarning("Student not found with ID: " + e.getMessage());
            ConsoleManager.waitForEnter();
        } catch (Exception e) {
            logger.error("Error updating student", e);
            MenuSystem.displayError("Update failed: " + e.getMessage());
            ConsoleManager.waitForEnter();
        }
    }

    /**
     * Update a specific student with current values as defaults
     */
    private void updateSpecificStudent(Student student) {
        try {
            ConsoleManager.clearScreen();
            MenuSystem.displayInfo("Updating student: " + student.getName());
            DisplayRenderer.displayStudentDetails(student);

            System.out.println();
            MenuSystem.displayInfo("Enter new values (leave empty to keep current value):");

            // Update fields with current values as defaults
            String newName = inputHandler.getStringWithDefault("Student Name", student.getName());
            String newEmail = student.getEmail(); // Email updates need special handling

            if (inputHandler.getConfirmation("Update email address?")) {
                newEmail = inputHandler.getEmail("New Email Address", true);
            }

            String ageStr = inputHandler.getStringWithDefault("Age", String.valueOf(student.getAge()));
            int newAge = ageStr.isEmpty() ? student.getAge() : Integer.parseInt(ageStr);

            String gradeStr = inputHandler.getStringWithDefault("Grade", String.format("%.2f", student.getGrade()));
            double newGrade = gradeStr.isEmpty() ? student.getGrade() : Double.parseDouble(gradeStr);

            // Create updated student object
            Student updatedStudent = new Student(student.getId(), newName, newEmail, newAge,
                    student.getEnrollmentDate(), newGrade);

            // Update student using the service method
            updatedStudent = studentService.updateStudent(updatedStudent);

            ConsoleManager.clearScreen();
            DisplayRenderer.displayStudentDetails(updatedStudent);
            ConsoleManager.showSuccessToast("Student " + updatedStudent.getName() + " updated successfully!");

            logger.info("Student updated: {} (ID: {})", updatedStudent.getName(), updatedStudent.getId());

        } catch (Exception e) {
            logger.error("Error in updateSpecificStudent", e);
            MenuSystem.displayError("Update failed: " + e.getMessage());
        }

        ConsoleManager.waitForEnter();
    }

    /**
     * Delete a student with confirmation and tab completion
     */
    private void deleteStudent() {
        try {
            ConsoleManager.clearScreen();
            ConsoleManager.printCentered("Delete Student", ConsoleManager.BOLD + ConsoleManager.DANGER);
            System.out.println();

            MenuSystem.displayInfo("Choose how to find the student to delete:");
            String[] findOptions = { "Search by ID", "Search by Name (with Tab completion)" };
            String findMethod = inputHandler.getChoice("Select search method:", findOptions);

            Student student = null;

            switch (findMethod) {
                case "Search by ID":
                    int id = inputHandler.getInteger("Enter Student ID to delete", 1, null);
                    student = studentService.findStudentById(id);
                    break;

                case "Search by Name (with Tab completion)":
                    StringsCompleter nameCompleter = createStudentNameCompleter();
                    String name = inputHandler.getSearchInput("Enter Student Name", true, nameCompleter);

                    List<Student> nameResults = studentService.searchStudentsByName(name);
                    if (nameResults.isEmpty()) {
                        MenuSystem.displayWarning("No students found with name: " + name);
                        ConsoleManager.waitForEnter();
                        return;
                    } else if (nameResults.size() == 1) {
                        student = nameResults.get(0);
                    } else {
                        // Multiple matches - let user choose
                        MenuSystem.displayInfo("Found " + nameResults.size() + " students:");
                        for (int i = 0; i < nameResults.size(); i++) {
                            Student s = nameResults.get(i);
                            System.out.printf("  [%d] %s - %s (ID: %d)\n",
                                    i + 1, s.getName(), s.getEmail(), s.getId());
                        }
                        int choice = inputHandler.getInteger("Select student to delete", 1, nameResults.size());
                        student = nameResults.get(choice - 1);
                    }
                    break;
            }

            // Show student details and confirm
            MenuSystem.displayWarning("You are about to delete the following student:");
            DisplayRenderer.displayStudentDetails(student);

            System.out.println();
            if (!inputHandler.getConfirmation("Are you sure you want to delete this student? This cannot be undone!")) {
                MenuSystem.displayInfo("Delete operation cancelled.");
                ConsoleManager.waitForEnter();
                return;
            }

            // Final confirmation
            if (!inputHandler.getConfirmation("Final confirmation - Delete student " + student.getName() + "?")) {
                MenuSystem.displayInfo("Delete operation cancelled.");
                ConsoleManager.waitForEnter();
                return;
            }

            // Delete student
            studentService.deleteStudent(student.getId());

            ConsoleManager.clearScreen();
            MenuSystem.displayInfo("Student has been removed from the database.");
            ConsoleManager.showSuccessToast("Student '" + student.getName() + "' deleted successfully!");

            logger.info("Student deleted: {} (ID: {})", student.getName(), student.getId());

        } catch (StudentNotFoundException e) {
            MenuSystem.displayWarning("Student not found with ID: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Error deleting student", e);
            MenuSystem.displayError("Delete failed: " + e.getMessage());
        }

        ConsoleManager.waitForEnter();
    }

    /**
     * Advanced search with multiple criteria
     */
    public void showAdvancedSearch() {
        try {
            ConsoleManager.clearScreen();
            ConsoleManager.printCentered("Advanced Search", ConsoleManager.BOLD + ConsoleManager.PRIMARY);
            System.out.println();

            MenuSystem.displayInfo("Enter search criteria (leave empty to skip):");

            // Collect search criteria with tab completion and search history for name
            StringsCompleter nameCompleter = createStudentNameCompleter();
            String namePattern = inputHandler.getSearchInput("Name contains (Tab for completion)", false,
                    nameCompleter);

            String minGradeStr = inputHandler.getString("Minimum grade", false);
            Double minGrade = minGradeStr.isEmpty() ? null : Double.parseDouble(minGradeStr);

            String maxAgeStr = inputHandler.getString("Maximum age", false);
            Integer maxAge = maxAgeStr.isEmpty() ? null : Integer.parseInt(maxAgeStr);

            // Perform search
            DisplayRenderer.displayLoadingState("Searching students");
            List<Student> results = studentService.findStudentsByCriteria(namePattern, minGrade, null, null, maxAge);

            // Display results
            ConsoleManager.clearScreen();
            if (results.isEmpty()) {
                DisplayRenderer.displayEmptyState("No students found", "Try adjusting your search criteria");
            } else {
                DisplayRenderer.displayStudentsTable(results, "Search Results");
                MenuSystem.displayInfo("Found " + results.size() + " students matching criteria");
            }

        } catch (Exception e) {
            logger.error("Error in advanced search", e);
            MenuSystem.displayError("Search failed: " + e.getMessage());
        }

        ConsoleManager.waitForEnter();
    }
}
