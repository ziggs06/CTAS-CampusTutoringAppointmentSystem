package com.ctas.dao;

import com.ctas.model.Tutor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** All SQL for the tutor table. */
public class TutorDao {

    public void insert(Connection c, Tutor t) throws SQLException {
        String sql = "INSERT INTO tutor (id, name, subject_area, max_appointments_per_day) VALUES (?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, t.getId());
            ps.setString(2, t.getName());
            ps.setString(3, t.getSubjectArea());
            ps.setInt(4, t.getMaxAppointmentsPerDay());
            ps.executeUpdate();
        }
    }

    public Optional<Tutor> findById(Connection c, int id) throws SQLException {
        String sql = "SELECT id, name, subject_area, max_appointments_per_day FROM tutor WHERE id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public List<Tutor> findAll(Connection c) throws SQLException {
        String sql = "SELECT id, name, subject_area, max_appointments_per_day FROM tutor ORDER BY name, id";
        List<Tutor> result = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(map(rs));
            }
        }
        return result;
    }

    private Tutor map(ResultSet rs) throws SQLException {
        return new Tutor(rs.getInt("id"), rs.getString("name"),
                rs.getString("subject_area"), rs.getInt("max_appointments_per_day"));
    }
}
