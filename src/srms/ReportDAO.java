package srms;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * SQL reports. Each method prints its result as a table.
 */
public class ReportDAO {

    /** Report card: 3-table JOIN of students, marks and subjects. */
    public void reportCard(int studentId) throws SQLException {
        String sql = "SELECT st.roll_no, st.name, sb.code, sb.name AS subject, m.marks, "
                + "       CASE WHEN m.marks >= sb.pass_marks THEN 'PASS' ELSE 'FAIL' END AS result "
                + "FROM students st "
                + "JOIN marks m    ON m.student_id = st.student_id "
                + "JOIN subjects sb ON sb.subject_id = m.subject_id "
                + "WHERE st.student_id = ? "
                + "ORDER BY sb.code";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                int total = 0;
                int count = 0;
                boolean header = false;
                while (rs.next()) {
                    if (!header) {
                        System.out.printf("Report card: %s (%s)%n", rs.getString("name"), rs.getString("roll_no"));
                        System.out.printf("%-6s %-32s %5s  %s%n", "Code", "Subject", "Marks", "Result");
                        header = true;
                    }
                    System.out.printf("%-6s %-32s %5d  %s%n", rs.getString("code"), rs.getString("subject"),
                            rs.getInt("marks"), rs.getString("result"));
                    total += rs.getInt("marks");
                    count++;
                }
                if (count == 0) {
                    System.out.println("No marks found for student " + studentId);
                } else {
                    System.out.printf("Total: %d / %d   Percentage: %.2f%%%n", total, count * 100, total * 100.0 / (count * 100));
                }
            }
        }
    }

    /** Toppers: average marks per student with GROUP BY and AVG. */
    public void toppers(int limit) throws SQLException {
        String sql = "SELECT st.roll_no, st.name, ROUND(AVG(m.marks), 2) AS avg_marks "
                + "FROM students st JOIN marks m ON m.student_id = st.student_id "
                + "GROUP BY st.student_id, st.roll_no, st.name "
                + "ORDER BY avg_marks DESC "
                + "LIMIT ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                System.out.printf("%-4s %-11s %-20s %s%n", "Rank", "Roll no", "Name", "Average");
                int rank = 1;
                while (rs.next()) {
                    System.out.printf("%-4d %-11s %-20s %.2f%n", rank++, rs.getString("roll_no"),
                            rs.getString("name"), rs.getDouble("avg_marks"));
                }
            }
        }
    }

    /** Weak subjects: class average below a threshold, filtered with HAVING. */
    public void weakSubjects(double threshold) throws SQLException {
        String sql = "SELECT sb.code, sb.name, ROUND(AVG(m.marks), 2) AS avg_marks "
                + "FROM subjects sb JOIN marks m ON m.subject_id = sb.subject_id "
                + "GROUP BY sb.subject_id, sb.code, sb.name "
                + "HAVING AVG(m.marks) < ? "
                + "ORDER BY avg_marks";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDouble(1, threshold);
            try (ResultSet rs = ps.executeQuery()) {
                System.out.printf("Subjects with class average below %.1f:%n", threshold);
                boolean any = false;
                while (rs.next()) {
                    any = true;
                    System.out.printf("%-6s %-32s %.2f%n", rs.getString("code"), rs.getString("name"),
                            rs.getDouble("avg_marks"));
                }
                if (!any) {
                    System.out.println("(none)");
                }
            }
        }
    }

    /** Backlogs: students with at least one failed subject, found with a subquery. */
    public void backlogs() throws SQLException {
        String sql = "SELECT st.roll_no, st.name, "
                + "       (SELECT COUNT(*) FROM marks m JOIN subjects sb ON sb.subject_id = m.subject_id "
                + "        WHERE m.student_id = st.student_id AND m.marks < sb.pass_marks) AS backlog_count "
                + "FROM students st "
                + "WHERE st.student_id IN ("
                + "    SELECT m.student_id FROM marks m JOIN subjects sb ON sb.subject_id = m.subject_id "
                + "    WHERE m.marks < sb.pass_marks) "
                + "ORDER BY backlog_count DESC, st.roll_no";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            System.out.printf("%-11s %-20s %s%n", "Roll no", "Name", "Backlogs");
            boolean any = false;
            while (rs.next()) {
                any = true;
                System.out.printf("%-11s %-20s %d%n", rs.getString("roll_no"), rs.getString("name"),
                        rs.getInt("backlog_count"));
            }
            if (!any) {
                System.out.println("(no backlogs)");
            }
        }
    }
}
