-- Student Result Management System: schema (3NF) + sample data
-- Run:  mysql -u root -p < sql/schema.sql

DROP DATABASE IF EXISTS srms;
CREATE DATABASE srms;
USE srms;

CREATE TABLE students (
    student_id   INT          PRIMARY KEY AUTO_INCREMENT,
    roll_no      VARCHAR(20)  NOT NULL UNIQUE,
    name         VARCHAR(100) NOT NULL,
    branch       VARCHAR(50)  NOT NULL,
    semester     TINYINT      NOT NULL CHECK (semester BETWEEN 1 AND 8)
);

CREATE TABLE subjects (
    subject_id   INT          PRIMARY KEY AUTO_INCREMENT,
    code         VARCHAR(20)  NOT NULL UNIQUE,
    name         VARCHAR(100) NOT NULL,
    max_marks    INT          NOT NULL DEFAULT 100,
    pass_marks   INT          NOT NULL DEFAULT 40
);

-- One row per student per subject: composite primary key,
-- foreign keys with ON DELETE CASCADE so deleting a student or subject
-- also removes its marks.
CREATE TABLE marks (
    student_id   INT NOT NULL,
    subject_id   INT NOT NULL,
    marks        INT NOT NULL CHECK (marks >= 0),
    PRIMARY KEY (student_id, subject_id),
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    FOREIGN KEY (subject_id) REFERENCES subjects(subject_id) ON DELETE CASCADE
);

INSERT INTO students (roll_no, name, branch, semester) VALUES
    ('23CSBS001', 'Aarav Shah',   'CSBS', 5),
    ('23CSBS002', 'Diya Mehta',   'CSBS', 5),
    ('23CSBS003', 'Kabir Joshi',  'CSBS', 5),
    ('23CSBS004', 'Isha Trivedi', 'CSBS', 5);

INSERT INTO subjects (code, name, max_marks, pass_marks) VALUES
    ('DBMS', 'Database Management Systems', 100, 40),
    ('DSA',  'Data Structures & Algorithms', 100, 40),
    ('OOP',  'Object-Oriented Programming', 100, 40),
    ('CN',   'Computer Networks',           100, 40);

INSERT INTO marks (student_id, subject_id, marks) VALUES
    (1, 1, 88), (1, 2, 92), (1, 3, 85), (1, 4, 79),
    (2, 1, 74), (2, 2, 35), (2, 3, 81), (2, 4, 66),
    (3, 1, 38), (3, 2, 45), (3, 3, 52), (3, 4, 31),
    (4, 1, 91), (4, 2, 87), (4, 3, 94), (4, 4, 89);
