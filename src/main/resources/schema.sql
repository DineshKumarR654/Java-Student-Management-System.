CREATE DATABASE IF NOT EXISTS student_management
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE student_management;

CREATE TABLE IF NOT EXISTS students (
    student_id INT NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(254) NOT NULL,
    department VARCHAR(100) NOT NULL,
    year_of_study TINYINT NOT NULL,
    marks DECIMAL(5,2) NOT NULL,
    PRIMARY KEY (student_id),
    CONSTRAINT chk_students_year CHECK (year_of_study BETWEEN 1 AND 10),
    CONSTRAINT chk_students_marks CHECK (marks BETWEEN 0 AND 100),
    CONSTRAINT chk_students_name CHECK (CHAR_LENGTH(TRIM(full_name)) > 0),
    CONSTRAINT chk_students_department CHECK (CHAR_LENGTH(TRIM(department)) > 0)
) ENGINE=InnoDB;
