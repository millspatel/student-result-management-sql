-- SQL reports on the srms database
USE srms;

-- 1. Report card: 3-table JOIN with pass/fail per subject
SELECT st.roll_no, st.name, sb.code, sb.name AS subject, m.marks,
       CASE WHEN m.marks >= sb.pass_marks THEN 'PASS' ELSE 'FAIL' END AS result
FROM students st
JOIN marks m     ON m.student_id = st.student_id
JOIN subjects sb ON sb.subject_id = m.subject_id
WHERE st.roll_no = '23CSBS001'
ORDER BY sb.code;

-- Total and percentage for every student
SELECT st.roll_no, st.name,
       SUM(m.marks) AS total,
       SUM(sb.max_marks) AS out_of,
       ROUND(SUM(m.marks) * 100 / SUM(sb.max_marks), 2) AS percentage
FROM students st
JOIN marks m     ON m.student_id = st.student_id
JOIN subjects sb ON sb.subject_id = m.subject_id
GROUP BY st.student_id, st.roll_no, st.name
ORDER BY percentage DESC;

-- 2. Toppers: average marks per student with GROUP BY and AVG
SELECT st.roll_no, st.name, ROUND(AVG(m.marks), 2) AS avg_marks
FROM students st
JOIN marks m ON m.student_id = st.student_id
GROUP BY st.student_id, st.roll_no, st.name
ORDER BY avg_marks DESC
LIMIT 3;

-- 3. Weak subjects: class average below 60, filtered with HAVING
SELECT sb.code, sb.name, ROUND(AVG(m.marks), 2) AS avg_marks
FROM subjects sb
JOIN marks m ON m.subject_id = sb.subject_id
GROUP BY sb.subject_id, sb.code, sb.name
HAVING AVG(m.marks) < 60
ORDER BY avg_marks;

-- 4. Backlogs: students with at least one failed subject, using a subquery
SELECT st.roll_no, st.name,
       (SELECT COUNT(*)
        FROM marks m
        JOIN subjects sb ON sb.subject_id = m.subject_id
        WHERE m.student_id = st.student_id AND m.marks < sb.pass_marks) AS backlog_count
FROM students st
WHERE st.student_id IN (
    SELECT m.student_id
    FROM marks m
    JOIN subjects sb ON sb.subject_id = m.subject_id
    WHERE m.marks < sb.pass_marks)
ORDER BY backlog_count DESC, st.roll_no;
