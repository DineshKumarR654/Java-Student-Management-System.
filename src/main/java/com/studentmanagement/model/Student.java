package com.studentmanagement.model;

import java.math.BigDecimal;

/** Represents one persisted student record. */
public class Student {
    private final int id;
    private final String fullName;
    private final String email;
    private final String department;
    private final int yearOfStudy;
    private final BigDecimal marks;

    public Student(int id, String fullName, String email, String department, int yearOfStudy, BigDecimal marks) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.department = department;
        this.yearOfStudy = yearOfStudy;
        this.marks = marks;
    }

    public int getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getDepartment() { return department; }
    public int getYearOfStudy() { return yearOfStudy; }
    public BigDecimal getMarks() { return marks; }
}
