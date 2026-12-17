# Student Result Management System (MySQL)

A MySQL database that stores students, subjects and marks, with CRUD queries, reports and transactions written in SQL.

## Features

- **Normalized 3-table schema (3NF):** `students`, `subjects`, `marks`
  - Primary keys, `UNIQUE` roll numbers and subject codes, `CHECK` constraints
  - `marks` has a **composite primary key** `(student_id, subject_id)`
  - Foreign keys with **`ON DELETE CASCADE`**: deleting a student removes their marks
- **CRUD** queries (`crud.sql`)
- **Reports** (`reports.sql`)
  - **Report card:** 3-table `JOIN` with pass/fail per subject, total and percentage
  - **Toppers:** `GROUP BY` with `AVG`
  - **Weak subjects:** class average below a threshold using `HAVING`
  - **Backlogs:** students with failed subjects using a **subquery**
- **Transactions** (`transaction.sql`): `START TRANSACTION`, `COMMIT` and `ROLLBACK`

## Schema

```
students (student_id PK, roll_no UNIQUE, name, branch, semester)
subjects (subject_id PK, code UNIQUE, name, max_marks, pass_marks)
marks    (student_id FK, subject_id FK, marks)  PK(student_id, subject_id)
```

## Run

Needs MySQL 8.

```bash
mysql -u root -p < sql/schema.sql        # create database, tables and sample data
mysql -u root -p < sql/reports.sql       # run the reports
mysql -u root -p < sql/crud.sql
mysql -u root -p < sql/transaction.sql
```

Or open the files in MySQL Workbench and run them one by one.

## Files

```
sql/
├── schema.sql       tables, keys, constraints, sample data
├── crud.sql         insert, select, update, delete
├── reports.sql      JOIN / GROUP BY / HAVING / subquery reports
└── transaction.sql  commit and rollback
```
