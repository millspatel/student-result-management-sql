-- CRUD operations on the srms database
USE srms;

-- CREATE
INSERT INTO students (roll_no, name, branch, semester)
VALUES ('23CSBS005', 'Rohan Desai', 'CSBS', 5);

-- READ
SELECT * FROM students ORDER BY roll_no;
SELECT * FROM students WHERE roll_no = '23CSBS005';

-- UPDATE
UPDATE students SET semester = 6 WHERE roll_no = '23CSBS005';

-- DELETE (marks for this student are removed automatically by ON DELETE CASCADE)
DELETE FROM students WHERE roll_no = '23CSBS005';
