package com.studentmanagement.service;

import com.studentmanagement.dao.StudentDAO;
import com.studentmanagement.model.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StudentServiceTest {
    private StudentDAO dao;
    private StudentService service;

    @BeforeEach
    void setUp() {
        dao = mock(StudentDAO.class);
        service = new StudentService(dao);
    }

    @Test
    void acceptsValidStudent() {
        assertDoesNotThrow(() -> StudentService.validateStudent(student(1, "Asha Rao", "asha@example.com", "Computer Science", 2, "89.50")));
    }

    @Test
    void rejectsMalformedEmail() {
        assertThrows(IllegalArgumentException.class, () -> StudentService.validateStudent(student(1, "Asha Rao", "not-an-email", "CS", 2, "89")));
    }

    @Test
    void rejectsMarksOutsideRangeAndExcessPrecision() {
        assertThrows(IllegalArgumentException.class, () -> StudentService.validateStudent(student(1, "Asha Rao", "asha@example.com", "CS", 2, "100.01")));
        assertThrows(IllegalArgumentException.class, () -> StudentService.validateStudent(student(1, "Asha Rao", "asha@example.com", "CS", 2, "10.123")));
    }

    @Test
    void rejectsInvalidYearAndBlankName() {
        assertThrows(IllegalArgumentException.class, () -> StudentService.validateStudent(student(1, "Asha Rao", "asha@example.com", "CS", 0, "75")));
        assertThrows(IllegalArgumentException.class, () -> StudentService.validateStudent(student(1, "  ", "asha@example.com", "CS", 2, "75")));
    }

    @Test
    void addsValidStudentThroughDao() throws SQLException {
        Student student = student(1, "Asha Rao", "asha@example.com", "CS", 2, "75");
        service.addStudent(student);
        verify(dao).addStudent(student);
    }

    @Test
    void translatesDuplicatePrimaryKeyToHelpfulException() throws SQLException {
        Student student = student(1, "Asha Rao", "asha@example.com", "CS", 2, "75");
        doThrow(new SQLIntegrityConstraintViolationException("duplicate", "23000")).when(dao).addStudent(student);
        assertThrows(StudentService.DuplicateStudentException.class, () -> service.addStudent(student));
    }

    @Test
    void rejectsInvalidIdBeforeCallingDao() {
        assertThrows(IllegalArgumentException.class, () -> service.findById(0));
        verifyNoInteractions(dao);
    }

    @Test
    void delegatesNameSearchAndUpdate() throws SQLException {
        Student student = student(1, "Asha Rao", "asha@example.com", "CS", 2, "75");
        when(dao.searchByName("Asha")).thenReturn(List.of(student));
        assertEquals(1, service.searchByName(" Asha ").size());
        when(dao.updateStudent(student)).thenReturn(true);
        assertTrue(service.updateStudent(student));
    }

    private static Student student(int id, String name, String email, String department, int year, String marks) {
        return new Student(id, name, email, department, year, new BigDecimal(marks));
    }
}
