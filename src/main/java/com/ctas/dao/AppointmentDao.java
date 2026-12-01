package com.ctas.dao;

import com.ctas.model.Appointment;
import com.ctas.model.AppointmentView;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** All SQL for the appointment table. Dates are stored as ISO text (yyyy-MM-dd). */
public class AppointmentDao {

    /** Inserts and writes the database-generated id back into the appointment. */
    public void insert(Connection c, Appointment a) throws SQLException {
        String sql = "INSERT INTO appointment (tutor_id, student_id, subject, status, date, time_slot) "
                + "VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, a.getTutorId());
            ps.setInt(2, a.getStudentId());
            ps.setString(3, a.getSubject());
            ps.setString(4, a.getStatus());
            ps.setString(5, a.getDate().toString());
            ps.setString(6, a.getTimeSlot());
            ps.executeUpdate();
        }
        // last_insert_rowid() is per-connection, so it is safe inside our transaction and
        // works on every SQLite JDBC version (getGeneratedKeys() support varies).
        try (PreparedStatement ps = c.prepareStatement("SELECT last_insert_rowid()");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                a.setId(rs.getInt(1));
            }
        }
    }

    public Optional<Appointment> findById(Connection c, int id) throws SQLException {
        String sql = "SELECT id, tutor_id, student_id, subject, status, date, time_slot FROM appointment WHERE id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Appointment(rs.getInt("id"), rs.getInt("tutor_id"), rs.getInt("student_id"),
                        rs.getString("subject"), rs.getString("status"),
                        LocalDate.parse(rs.getString("date")), rs.getString("time_slot")));
            }
        }
    }

    /** @return number of rows changed (0 if the id does not exist) */
    public int updateStatus(Connection c, int id, String status) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE appointment SET status = ? WHERE id = ?")) {
            ps.setString(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate();
        }
    }

    public int countBookedForStudent(Connection c, int studentId) throws SQLException {
        return count(c, "SELECT COUNT(*) FROM appointment WHERE student_id = ? AND status = 'Booked'",
                studentId, null, null);
    }

    public int countBookedForTutorOnDate(Connection c, int tutorId, LocalDate date) throws SQLException {
        return count(c, "SELECT COUNT(*) FROM appointment WHERE tutor_id = ? AND date = ? AND status = 'Booked'",
                tutorId, date.toString(), null);
    }

    public boolean studentHasBookingAt(Connection c, int studentId, LocalDate date, String slot) throws SQLException {
        return count(c, "SELECT COUNT(*) FROM appointment "
                        + "WHERE student_id = ? AND date = ? AND time_slot = ? AND status = 'Booked'",
                studentId, date.toString(), slot) > 0;
    }

    public boolean tutorHasBookingAt(Connection c, int tutorId, LocalDate date, String slot) throws SQLException {
        return count(c, "SELECT COUNT(*) FROM appointment "
                        + "WHERE tutor_id = ? AND date = ? AND time_slot = ? AND status = 'Booked'",
                tutorId, date.toString(), slot) > 0;
    }

    /** Appointments joined with student and tutor names, soonest first. */
    public List<AppointmentView> findAllViews(Connection c) throws SQLException {
        String sql = "SELECT a.id, a.date, a.time_slot, a.student_id, s.name AS student_name, "
                + "a.tutor_id, t.name AS tutor_name, a.subject, a.status "
                + "FROM appointment a "
                + "JOIN student s ON s.student_number = a.student_id "
                + "JOIN tutor t ON t.id = a.tutor_id "
                + "ORDER BY a.date, a.time_slot, a.id";
        List<AppointmentView> result = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new AppointmentView(rs.getInt("id"), LocalDate.parse(rs.getString("date")),
                        rs.getString("time_slot"), rs.getInt("student_id"), rs.getString("student_name"),
                        rs.getInt("tutor_id"), rs.getString("tutor_name"),
                        rs.getString("subject"), rs.getString("status")));
            }
        }
        return result;
    }

    /** status -> number of appointments (only statuses that occur). */
    public Map<String, Integer> countByStatus(Connection c) throws SQLException {
        Map<String, Integer> result = new LinkedHashMap<>();
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT status, COUNT(*) AS n FROM appointment GROUP BY status");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.put(rs.getString("status"), rs.getInt("n"));
            }
        }
        return result;
    }

    private int count(Connection c, String sql, int intParam, String text1, String text2) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, intParam);
            if (text1 != null) ps.setString(2, text1);
            if (text2 != null) ps.setString(3, text2);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
}
