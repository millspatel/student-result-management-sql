package srms;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Map;

/**
 * Saves a student's marks for several subjects as one transaction:
 * either every row is saved (commit) or none is (rollback).
 */
public class MarksDAO {

    /**
     * @param studentId       the student
     * @param marksBySubject  subject_id -> marks
     */
    public void saveMarks(int studentId, Map<Integer, Integer> marksBySubject) throws SQLException {
        String sql = "INSERT INTO marks (student_id, subject_id, marks) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE marks = VALUES(marks)";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                for (Map.Entry<Integer, Integer> e : marksBySubject.entrySet()) {
                    if (e.getValue() < 0 || e.getValue() > 100) {
                        throw new SQLException("Marks must be 0-100, got " + e.getValue()
                                + " for subject " + e.getKey());
                    }
                    ps.setInt(1, studentId);
                    ps.setInt(2, e.getKey());
                    ps.setInt(3, e.getValue());
                    ps.addBatch();
                }
                ps.executeBatch();
                con.commit();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public boolean deleteMark(int studentId, int subjectId) throws SQLException {
        String sql = "DELETE FROM marks WHERE student_id = ? AND subject_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, subjectId);
            return ps.executeUpdate() == 1;
        }
    }
}
