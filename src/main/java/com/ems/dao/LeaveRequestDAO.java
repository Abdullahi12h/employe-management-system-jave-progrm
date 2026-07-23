package com.ems.dao;

import com.ems.model.LeaveRequest;
import com.ems.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LeaveRequestDAO {

    public List<LeaveRequest> getAll() {
        List<LeaveRequest> list = new ArrayList<>();
        String sql = "SELECT lr.*, e.employee_code, CONCAT(e.first_name, ' ', e.last_name) AS employee_name, u.username AS approver_name " +
                     "FROM leave_requests lr " +
                     "JOIN employees e ON lr.employee_id = e.id " +
                     "LEFT JOIN users u ON lr.approved_by = u.id " +
                     "ORDER BY lr.created_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSetToLeaveRequest(rs));
            }
        } catch (SQLException e) {
            System.err.println("LeaveRequestDAO.getAll error: " + e.getMessage());
        }
        return list;
    }

    public List<LeaveRequest> getByEmployee(int employeeId) {
        List<LeaveRequest> list = new ArrayList<>();
        String sql = "SELECT lr.*, e.employee_code, CONCAT(e.first_name, ' ', e.last_name) AS employee_name, u.username AS approver_name " +
                     "FROM leave_requests lr " +
                     "JOIN employees e ON lr.employee_id = e.id " +
                     "LEFT JOIN users u ON lr.approved_by = u.id " +
                     "WHERE lr.employee_id = ? " +
                     "ORDER BY lr.created_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, employeeId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToLeaveRequest(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("LeaveRequestDAO.getByEmployee error: " + e.getMessage());
        }
        return list;
    }

    public List<LeaveRequest> getPending() {
        List<LeaveRequest> list = new ArrayList<>();
        String sql = "SELECT lr.*, e.employee_code, CONCAT(e.first_name, ' ', e.last_name) AS employee_name, u.username AS approver_name " +
                     "FROM leave_requests lr " +
                     "JOIN employees e ON lr.employee_id = e.id " +
                     "LEFT JOIN users u ON lr.approved_by = u.id " +
                     "WHERE lr.status = 'PENDING' " +
                     "ORDER BY lr.created_at ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSetToLeaveRequest(rs));
            }
        } catch (SQLException e) {
            System.err.println("LeaveRequestDAO.getPending error: " + e.getMessage());
        }
        return list;
    }

    public boolean insert(LeaveRequest req) {
        String sql = "INSERT INTO leave_requests (employee_id, leave_type, start_date, end_date, reason, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, req.getEmployeeId());
            pstmt.setString(2, req.getLeaveType());
            pstmt.setDate(3, Date.valueOf(req.getStartDate()));
            pstmt.setDate(4, Date.valueOf(req.getEndDate()));
            pstmt.setString(5, req.getReason());
            pstmt.setString(6, req.getStatus() != null ? req.getStatus() : "PENDING");
            
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        req.setId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("LeaveRequestDAO.insert error: " + e.getMessage());
        }
        return false;
    }

    public boolean approveOrReject(int requestId, int userId, String status, String comment) {
        String sql = "UPDATE leave_requests SET status = ?, approved_by = ?, comment = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, userId);
            pstmt.setString(3, comment);
            pstmt.setInt(4, requestId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("LeaveRequestDAO.approveOrReject error: " + e.getMessage());
        }
        return false;
    }

    private LeaveRequest mapResultSetToLeaveRequest(ResultSet rs) throws SQLException {
        LeaveRequest req = new LeaveRequest();
        req.setId(rs.getInt("id"));
        req.setEmployeeId(rs.getInt("employee_id"));
        req.setLeaveType(rs.getString("leave_type"));
        
        Date start = rs.getDate("start_date");
        if (start != null) req.setStartDate(start.toLocalDate());
        
        Date end = rs.getDate("end_date");
        if (end != null) req.setEndDate(end.toLocalDate());
        
        req.setReason(rs.getString("reason"));
        req.setStatus(rs.getString("status"));
        
        int appBy = rs.getInt("approved_by");
        req.setApprovedBy(rs.wasNull() ? null : appBy);
        
        req.setComment(rs.getString("comment"));
        
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) req.setCreatedAt(ts.toLocalDateTime());
        
        req.setEmployeeCode(rs.getString("employee_code"));
        req.setEmployeeName(rs.getString("employee_name"));
        req.setApproverUsername(rs.getString("approver_name"));
        
        return req;
    }
}
