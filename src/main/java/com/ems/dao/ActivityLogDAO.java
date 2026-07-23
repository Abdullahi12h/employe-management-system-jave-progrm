package com.ems.dao;

import com.ems.model.ActivityLog;
import com.ems.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ActivityLogDAO {

    public List<ActivityLog> getAll() {
        List<ActivityLog> list = new ArrayList<>();
        String sql = "SELECT al.*, u.username FROM activity_logs al " +
                     "LEFT JOIN users u ON al.user_id = u.id " +
                     "ORDER BY al.created_at DESC LIMIT 500";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSetToActivityLog(rs));
            }
        } catch (SQLException e) {
            System.err.println("ActivityLogDAO.getAll error: " + e.getMessage());
        }
        return list;
    }

    public boolean log(Integer userId, String action, String details, String ipAddress) {
        String sql = "INSERT INTO activity_logs (user_id, action, details, ip_address) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (userId != null && userId > 0) {
                pstmt.setInt(1, userId);
            } else {
                pstmt.setNull(1, Types.INTEGER);
            }
            pstmt.setString(2, action);
            pstmt.setString(3, details);
            pstmt.setString(4, ipAddress);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("ActivityLogDAO.log error: " + e.getMessage());
            return false;
        }
    }

    private ActivityLog mapResultSetToActivityLog(ResultSet rs) throws SQLException {
        ActivityLog log = new ActivityLog();
        log.setId(rs.getInt("id"));
        int userId = rs.getInt("user_id");
        log.setUserId(rs.wasNull() ? null : userId);
        log.setAction(rs.getString("action"));
        log.setDetails(rs.getString("details"));
        log.setIpAddress(rs.getString("ip_address"));
        
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) log.setCreatedAt(ts.toLocalDateTime());
        
        log.setUsername(rs.getString("username"));
        return log;
    }
}
