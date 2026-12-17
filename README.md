# Student Result Management System (Java, JDBC, MySQL)

A console app that manages students, subjects and marks in MySQL through JDBC, and produces SQL reports.

## Features

- **Normalized 3-table schema (3NF):** `students`, `subjects`, `marks`
  - Primary keys, `UNIQUE` roll numbers and subject codes
  - `marks` has a **composite primary key** `(student_id, subject_id)`
  - Foreign keys with **`ON DELETE CASCADE`**: deleting a student removes their marks
- **Full CRUD** for students through JDBC (`StudentDAO`)
- **SQL reports** (`ReportDAO`)
  - **Report card:** 3-table `JOIN` with pass/fail per subject and percentage
  - **Toppers:** `GROUP BY` with `AVG`, ranked
  - **Weak subjects:** class average below a threshold using `HAVING`
  - **Backlogs:** students with failed subjects using a **subquery**
- **Security:** every query uses `PreparedStatement`, so input is never concatenated into SQL (prevents SQL injection)
- **Transactions:** `MarksDAO.saveMarks()` saves all of a student's marks with `commit`, or none with `rollback` if any value fails

## Schema

```
students (student_id PK, roll_no UNIQUE, name, branch, semester)
subjects (subject_id PK, code UNIQUE, name, max_marks, pass_marks)
marks    (student_id FK, subject_id FK, marks)  PK(student_id, subject_id)
```

## Setup

1. Install MySQL 8 and JDK 11 or newer.
2. Create the database and sample data:
   ```bash
   mysql -u root -p < sql/schema.sql
   ```
3. Download [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) and put the jar in `lib/`.
4. Copy the config and set your password:
   ```bash
   cp db.properties.example db.properties
   ```
5. Compile and run from the project folder:
   ```bash
   javac -d out src/srms/*.java
   java -cp "out;lib/*" srms.Main      # Windows
   java -cp "out:lib/*" srms.Main      # Linux / macOS
   ```

## Structure

```
sql/schema.sql            tables, keys, sample data
src/srms/
├── DBConnection.java     reads db.properties, opens connections
├── Student.java          model
├── StudentDAO.java       CRUD with PreparedStatement
├── MarksDAO.java         batch save in a transaction
├── ReportDAO.java        JOIN / GROUP BY / HAVING / subquery reports
└── Main.java             console menu
```
