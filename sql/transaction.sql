-- Saving marks as one transaction (ACID): all rows are saved, or none.
USE srms;

-- Successful case: COMMIT keeps every row
START TRANSACTION;
INSERT INTO marks (student_id, subject_id, marks) VALUES (2, 2, 48)
    ON DUPLICATE KEY UPDATE marks = VALUES(marks);
INSERT INTO marks (student_id, subject_id, marks) VALUES (2, 4, 70)
    ON DUPLICATE KEY UPDATE marks = VALUES(marks);
COMMIT;

-- Failure case: ROLLBACK undoes every change since START TRANSACTION
START TRANSACTION;
UPDATE marks SET marks = 0 WHERE student_id = 3;
SELECT * FROM marks WHERE student_id = 3;   -- shows 0s inside the transaction
ROLLBACK;
SELECT * FROM marks WHERE student_id = 3;   -- original marks are back
