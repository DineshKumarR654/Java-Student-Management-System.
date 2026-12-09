package com.studentmanagement.service;

import com.studentmanagement.dao.StudentDAO;
import com.studentmanagement.model.Student;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/** Validates business rules before passing student operations to JDBC. */
public class StudentService {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private final StudentDAO studentDAO;

    public StudentService(StudentDAO studentDAO) {
        this.studentDAO = studentDAO;
    }

    public void addStudent(Student student) throws SQLException {
        validateStudent(student);
        try {
            studentDAO.addStudent(student);
        } catch (SQLIntegrityConstraintViolationException exception) {
            throw new DuplicateStudentException("A student with ID " + student.getId() + " already exists.", exception);
        } catch (SQLException exception) {
            if ("23000".equals(exception.getSQLState())) {
                throw new DuplicateStudentException("A student with ID " + student.getId() + " already exists.", exception);
            }
            throw exception;
        }
    }

    public List<Student> getAllStudents() throws SQLException { return studentDAO.getAllStudents(); }
    public Optional<Student> findById(int id) throws SQLException {
        if (id <= 0) throw new IllegalArgumentException("Student ID must be a positive number.");
        return studentDAO.findById(id);
    }
    public List<Student> searchByName(String name) throws SQLException {
        requireText(name, "Name");
        return studentDAO.searchByName(name.trim());
    }
    public List<Student> findByDepartment(String department) throws SQLException {
        requireText(department, "Department");
        return studentDAO.findByDepartment(department.trim());
    }
    public boolean updateStudent(Student student) throws SQLException {
        validateStudent(student);
        return studentDAO.updateStudent(student);
    }
    public boolean deleteStudent(int id) throws SQLException {
        if (id <= 0) throw new IllegalArgumentException("Student ID must be a positive number.");
        return studentDAO.deleteStudent(id);
    }

    public static void validateStudent(Student student) {
        if (student == null) throw new IllegalArgumentException("Student details are required.");
        if (student.getId() <= 0) throw new IllegalArgumentException("Student ID must be a positive number.");
        requireText(student.getFullName(), "Full name");
        requireText(student.getDepartment(), "Department");
        if (student.getEmail() == null || !EMAIL_PATTERN.matcher(student.getEmail().trim()).matches()) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }
        if (student.getYearOfStudy() < 1 || student.getYearOfStudy() > 10) {
            throw new IllegalArgumentException("Year of study must be between 1 and 10.");
        }
        BigDecimal marks = student.getMarks();
        if (marks == null || marks.compareTo(BigDecimal.ZERO) < 0 || marks.compareTo(new BigDecimal("100")) > 0) {
            throw new IllegalArgumentException("Marks must be between 0 and 100.");
        }
        if (marks.scale() > 2) throw new IllegalArgumentException("Marks can have at most two decimal places.");
        if (student.getFullName().trim().length() > 120 || student.getEmail().trim().length() > 254
                || student.getDepartment().trim().length() > 100) {
            throw new IllegalArgumentException("Name, email, or department is too long.");
        }
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " cannot be empty.");
    }

    public static class DuplicateStudentException extends RuntimeException {
        public DuplicateStudentException(String message, Throwable cause) { super(message, cause); }
    }
}
