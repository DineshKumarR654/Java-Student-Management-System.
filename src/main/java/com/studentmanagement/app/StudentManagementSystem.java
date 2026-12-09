package com.studentmanagement.app;

import com.studentmanagement.dao.StudentDAO;
import com.studentmanagement.model.Student;
import com.studentmanagement.service.StudentService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/** Interactive console menu for student management. */
public class StudentManagementSystem {
    private final StudentService service;
    private final Scanner scanner;

    public StudentManagementSystem(StudentService service, Scanner scanner) {
        this.service = service;
        this.scanner = scanner;
    }

    public static void main(String[] args) {
        StudentManagementSystem application = new StudentManagementSystem(new StudentService(new StudentDAO()), new Scanner(System.in));
        application.run();
    }

    public void run() {
        System.out.println("=== Student Management System ===");
        boolean running = true;
        while (running) {
            printMenu();
            String choice = prompt("Choose an option: ").trim();
            try {
                switch (choice) {
                    case "1" -> addStudent();
                    case "2" -> listStudents();
                    case "3" -> findById();
                    case "4" -> searchByName();
                    case "5" -> updateStudent();
                    case "6" -> deleteStudent();
                    case "7" -> filterByDepartment();
                    case "8" -> { running = false; System.out.println("Goodbye."); }
                    default -> System.out.println("Invalid menu choice. Enter a number from 1 to 8.");
                }
            } catch (IllegalArgumentException exception) {
                System.out.println("Invalid input: " + exception.getMessage());
            } catch (StudentService.DuplicateStudentException exception) {
                System.out.println("Error: " + exception.getMessage());
            } catch (SQLException exception) {
                System.out.println("Database error: " + exception.getMessage());
                System.out.println("Check MySQL is running, the schema exists, and DB_URL/DB_USER/DB_PASSWORD are configured.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n1. Add student   2. List all   3. Find by ID   4. Search by name");
        System.out.println("5. Update        6. Delete     7. Filter by department   8. Exit");
    }

    private void addStudent() throws SQLException {
        Student student = promptStudentDetails(null);
        service.addStudent(student);
        System.out.println("Student added successfully.");
    }

    private void listStudents() throws SQLException { displayStudents(service.getAllStudents()); }

    private void findById() throws SQLException {
        int id = readPositiveInt("Student ID: ");
        Optional<Student> student = service.findById(id);
        if (student.isPresent()) displayStudents(List.of(student.get()));
        else System.out.println("No student found with ID " + id + ".");
    }

    private void searchByName() throws SQLException {
        displayStudents(service.searchByName(prompt("Name to search: ").trim()));
    }

    private void updateStudent() throws SQLException {
        int id = readPositiveInt("Student ID to update: ");
        if (service.findById(id).isEmpty()) {
            System.out.println("No student found with ID " + id + ".");
            return;
        }
        Student updated = promptStudentDetails(id);
        if (service.updateStudent(updated)) System.out.println("Student updated successfully.");
        else System.out.println("Student was not found; no changes were made.");
    }

    private void deleteStudent() throws SQLException {
        int id = readPositiveInt("Student ID to delete: ");
        Optional<Student> student = service.findById(id);
        if (student.isEmpty()) {
            System.out.println("No student found with ID " + id + ".");
            return;
        }
        displayStudents(List.of(student.get()));
        if (!"y".equalsIgnoreCase(prompt("Delete this student? Type y to confirm: ").trim())) {
            System.out.println("Deletion cancelled.");
            return;
        }
        System.out.println(service.deleteStudent(id) ? "Student deleted successfully." : "Student was not found.");
    }

    private void filterByDepartment() throws SQLException {
        displayStudents(service.findByDepartment(prompt("Department: ").trim()));
    }

    private Student promptStudentDetails(Integer existingId) {
        int id = existingId == null ? readPositiveInt("Student ID: ") : existingId;
        while (true) {
            try {
                String name = prompt("Full name: ").trim();
                String email = prompt("Email: ").trim();
                String department = prompt("Department: ").trim();
                int year = readInt("Year of study (1-10): ");
                BigDecimal marks = new BigDecimal(prompt("Marks (0-100): ").trim());
                Student student = new Student(id, name, email, department, year, marks);
                StudentService.validateStudent(student);
                return student;
            } catch (NumberFormatException exception) {
                System.out.println("Invalid input: enter a whole number for year and a numeric value for marks.");
            } catch (IllegalArgumentException exception) {
                System.out.println("Invalid input: " + exception.getMessage() + " Please re-enter the student details.");
            }
        }
    }

    private void displayStudents(List<Student> students) {
        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }
        String format = "%-8s %-24s %-32s %-18s %-6s %-8s%n";
        System.out.printf(format, "ID", "FULL NAME", "EMAIL", "DEPARTMENT", "YEAR", "MARKS");
        System.out.println("-".repeat(102));
        for (Student student : students) {
            System.out.printf(format, student.getId(), shorten(student.getFullName(), 23), shorten(student.getEmail(), 31),
                    shorten(student.getDepartment(), 17), student.getYearOfStudy(), student.getMarks().toPlainString());
        }
    }

    private static String shorten(String text, int maxLength) {
        return text.length() <= maxLength ? text : text.substring(0, maxLength - 3) + "...";
    }

    private int readPositiveInt(String message) {
        while (true) {
            try {
                int value = readInt(message);
                if (value > 0) return value;
                System.out.println("Enter a positive whole number.");
            } catch (NumberFormatException exception) {
                System.out.println("Invalid input: enter a whole number.");
            }
        }
    }

    private int readInt(String message) { return Integer.parseInt(prompt(message).trim()); }
    private String prompt(String message) { System.out.print(message); return scanner.nextLine(); }
}
