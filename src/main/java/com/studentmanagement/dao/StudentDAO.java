package com.studentmanagement.dao;

import com.studentmanagement.db.DatabaseConnection;
import com.studentmanagement.model.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** JDBC persistence operations for students. All values are bound parameters. */
public class StudentDAO {
    private static final String COLUMNS = "student_id, full_name, email, department, year_of_study, marks";

    public void addStudent(Student student) throws SQLException {
        String sql = "INSERT INTO students (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindStudent(statement, student, true);
            statement.executeUpdate();
        }
    }

    public List<Student> getAllStudents() throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM students ORDER BY student_id";
        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet results = statement.executeQuery(sql)) {
            return readStudents(results);
        }
    }

    public Optional<Student> findById(int id) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM students WHERE student_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet results = statement.executeQuery()) {
                return results.next() ? Optional.of(mapStudent(results)) : Optional.empty();
            }
        }
    }

    public List<Student> searchByName(String name) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM students WHERE LOWER(full_name) LIKE LOWER(?) ORDER BY full_name, student_id";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "%" + name + "%");
            try (ResultSet results = statement.executeQuery()) {
                return readStudents(results);
            }
        }
    }

    public boolean updateStudent(Student student) throws SQLException {
        String sql = "UPDATE students SET full_name = ?, email = ?, department = ?, year_of_study = ?, marks = ? WHERE student_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindStudent(statement, student, false);
            statement.setInt(6, student.getId());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean deleteStudent(int id) throws SQLException {
        String sql = "DELETE FROM students WHERE student_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    public List<Student> findByDepartment(String department) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM students WHERE LOWER(department) = LOWER(?) ORDER BY full_name, student_id";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, department);
            try (ResultSet results = statement.executeQuery()) {
                return readStudents(results);
            }
        }
    }

    private static void bindStudent(PreparedStatement statement, Student student, boolean includeId) throws SQLException {
        int offset = 1;
        if (includeId) statement.setInt(offset++, student.getId());
        statement.setString(offset++, student.getFullName());
        statement.setString(offset++, student.getEmail());
        statement.setString(offset++, student.getDepartment());
        statement.setInt(offset++, student.getYearOfStudy());
        statement.setBigDecimal(offset, student.getMarks());
    }

    private static List<Student> readStudents(ResultSet results) throws SQLException {
        List<Student> students = new ArrayList<>();
        while (results.next()) students.add(mapStudent(results));
        return students;
    }

    private static Student mapStudent(ResultSet results) throws SQLException {
        return new Student(results.getInt("student_id"), results.getString("full_name"),
                results.getString("email"), results.getString("department"),
                results.getInt("year_of_study"), results.getBigDecimal("marks"));
    }
}
