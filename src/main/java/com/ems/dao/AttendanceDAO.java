package com.ems.dao;

import com.ems.model.Attendance;
import com.ems.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAO {

    public List<Attendance> getByDate(LocalDate date) {
        List<Attendance> list = new ArrayList<>();
        String sql = "SELECT a.*, e.employee_code, CONCAT(e.first_name, ' ', e.last_name) AS employee_name FROM attendance a " +
                     "JOIN employees e ON a.employee_id = e.id " +
                     "WHERE a.date = ? ORDER BY e.employee_code";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDate(1, Date.valueOf(date));
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToAttendance(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("AttendanceDAO.getByDate error: " + e.getMessage());
        }
        return list;
    }

    public List<Attendance> getByEmployee(int employeeId) {
        List<Attendance> list = new ArrayList<>();
        String sql = "SELECT a.*, e.employee_code, CONCAT(e.first_name, ' ', e.last_name) AS employee_name FROM attendance a " +
                     "JOIN employees e ON a.employee_id = e.id " +
                     "WHERE a.employee_id = ? ORDER BY a.date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, employeeId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToAttendance(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("AttendanceDAO.getByEmployee error: " + e.getMessage());
        }
        return list;
    }

    public Attendance getByEmployeeAndDate(int employeeId, LocalDate date) {
        String sql = "SELECT a.*, e.employee_code, CONCAT(e.first_name, ' ', e.last_name) AS employee_name FROM attendance a " +
                     "JOIN employees e ON a.employee_id = e.id " +
                     "WHERE a.employee_id = ? AND a.date = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, employeeId);
            pstmt.setDate(2, Date.valueOf(date));
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAttendance(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("AttendanceDAO.getByEmployeeAndDate error: " + e.getMessage());
        }
        return null;
    }

    public boolean saveOrUpdate(Attendance att) {
        Attendance existing = getByEmployeeAndDate(att.getEmployeeId(), att.getDate());
        if (existing == null) {
            return insert(att);
        } else {
            att.setId(existing.getId());
            return update(att);
        }
    }

    public boolean clockIn(int employeeId, LocalDate date, LocalTime time, String status) {
        Attendance att = getByEmployeeAndDate(employeeId, date);
        if (att == null) {
            att = new Attendance();
            att.setEmployeeId(employeeId);
            att.setDate(date);
            att.setCheckIn(time);
            att.setStatus(status != null ? status : "PRESENT");
            return insert(att);
        } else {
            att.setCheckIn(time);
            if (status != null) {
                att.setStatus(status);
            }
            return update(att);
        }
    }

    public boolean clockOut(int employeeId, LocalDate date, LocalTime time) {
        Attendance att = getByEmployeeAndDate(employeeId, date);
        if (att == null) {
            // Can't clock out without clocking in first
            att = new Attendance();
            att.setEmployeeId(employeeId);
            att.setDate(date);
            att.setCheckOut(time);
            att.setStatus("PRESENT");
            return insert(att);
        } else {
            att.setCheckOut(time);
            return update(att);
        }
    }

    private boolean insert(Attendance att) {
        String sql = "INSERT INTO attendance (employee_id, date, check_in, check_out, status, notes) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, att.getEmployeeId());
            pstmt.setDate(2, Date.valueOf(att.getDate()));
            pstmt.setTime(3, att.getCheckIn() != null ? Time.valueOf(att.getCheckIn()) : null);
            pstmt.setTime(4, att.getCheckOut() != null ? Time.valueOf(att.getCheckOut()) : null);
            pstmt.setString(5, att.getStatus());
            pstmt.setString(6, att.getNotes());
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        att.setId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("AttendanceDAO.insert error: " + e.getMessage());
        }
        return false;
    }

    private boolean update(Attendance att) {
        String sql = "UPDATE attendance SET check_in = ?, check_out = ?, status = ?, notes = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setTime(1, att.getCheckIn() != null ? Time.valueOf(att.getCheckIn()) : null);
            pstmt.setTime(2, att.getCheckOut() != null ? Time.valueOf(att.getCheckOut()) : null);
            pstmt.setString(3, att.getStatus());
            pstmt.setString(4, att.getNotes());
            pstmt.setInt(5, att.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("AttendanceDAO.update error: " + e.getMessage());
        }
        return false;
    }

    private Attendance mapResultSetToAttendance(ResultSet rs) throws SQLException {
        Attendance att = new Attendance();
        att.setId(rs.getInt("id"));
        att.setEmployeeId(rs.getInt("employee_id"));
        Date d = rs.getDate("date");
        if (d != null) {
            att.setDate(d.toLocalDate());
        }
        Time tIn = rs.getTime("check_in");
        if (tIn != null) {
            att.setCheckIn(tIn.toLocalTime());
        }
        Time tOut = rs.getTime("check_out");
        if (tOut != null) {
            att.setCheckOut(tOut.toLocalTime());
        }
        att.setStatus(rs.getString("status"));
        att.setNotes(rs.getString("notes"));
        att.setEmployeeCode(rs.getString("employee_code"));
        att.setEmployeeName(rs.getString("employee_name"));
        return att;
    }
}
