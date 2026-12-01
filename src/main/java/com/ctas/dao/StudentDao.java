package com.ctas.dao;

import com.ctas.model.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** All SQL for the student table. Every statement is a PreparedStatement; connections come from the caller. */
public class StudentDao {

    public void insert(Connection c, Student s) throws SQLException {
        String sql = "INSERT INTO student (student_number, name, programme, year_of_study) VALUES (?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, s.getStudentNumber());
            ps.setString(2, s.getName());
            ps.setString(3, s.getProgramme());
            ps.setInt(4, s.getYearOfStudy());
            ps.executeUpdate();
        }
    }

    public Optional<Student> findById(Connection c, int studentNumber) throws SQLException {
        String sql = "SELECT student_number, name, programme, year_of_study FROM student WHERE student_number = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public List<Student> findAll(Connection c) throws SQLException {
        String sql = "SELECT student_number, name, programme, year_of_study FROM student ORDER BY name, student_number";
        List<Student> result = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(map(rs));
            }
        }
        return result;
    }

    private Student map(ResultSet rs) throws SQLException {
        return new Student(rs.getInt("student_number"), rs.getString("name"),
                rs.getString("programme"), rs.getInt("year_of_study"));
    }
}
