package com.ems.dao;

import com.ems.model.User;
import com.ems.util.DatabaseConnection;
import com.ems.util.PasswordUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    public User authenticate(String username, String password) {
        String sql = "SELECT u.*, e.first_name, e.last_name, r.name AS role_name FROM users u " +
                     "LEFT JOIN employees e ON u.employee_id = e.id " +
                     "LEFT JOIN user_roles ur ON u.id = ur.user_id " +
                     "LEFT JOIN roles r ON ur.role_id = r.id " +
                     "WHERE u.username = ? AND u.status = 'ACTIVE'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String passwordHash = rs.getString("password_hash");
                    if (PasswordUtil.checkPassword(password, passwordHash)) {
                        User user = mapResultSetToUser(rs);
                        if (rs.getString("first_name") != null) {
                            user.setEmployeeName(rs.getString("first_name") + " " + rs.getString("last_name"));
                        } else {
                            user.setEmployeeName("Administrator");
                        }
                        user.setRoleName(rs.getString("role_name"));
                        return user;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("UserDAO.authenticate error: " + e.getMessage());
        }
        return null;
    }

    public List<String> getPermissionsForUser(int userId) {
        List<String> perms = new ArrayList<>();
        String sql = "SELECT p.name FROM permissions p " +
                     "JOIN role_permissions rp ON p.id = rp.permission_id " +
                     "JOIN user_roles ur ON rp.role_id = ur.role_id " +
                     "WHERE ur.user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    perms.add(rs.getString("name"));
                }
            }
        } catch (SQLException e) {
            System.err.println("UserDAO.getPermissionsForUser error: " + e.getMessage());
        }
        return perms;
    }

    public List<User> getAll() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT u.*, CONCAT(e.first_name, ' ', e.last_name) AS employee_name, r.name AS role_name FROM users u " +
                     "LEFT JOIN employees e ON u.employee_id = e.id " +
                     "LEFT JOIN user_roles ur ON u.id = ur.user_id " +
                     "LEFT JOIN roles r ON ur.role_id = r.id " +
                     "ORDER BY u.username";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                User user = mapResultSetToUser(rs);
                user.setEmployeeName(rs.getString("employee_name"));
                user.setRoleName(rs.getString("role_name"));
                list.add(user);
            }
        } catch (SQLException e) {
            System.err.println("UserDAO.getAll error: " + e.getMessage());
        }
        return list;
    }

    public boolean insert(User user, String roleName) {
        String sql = "INSERT INTO users (employee_id, username, password_hash, email, status) VALUES (?, ?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                if (user.getEmployeeId() != null && user.getEmployeeId() > 0) {
                    pstmt.setInt(1, user.getEmployeeId());
                } else {
                    pstmt.setNull(1, Types.INTEGER);
                }
                pstmt.setString(2, user.getUsername());
                pstmt.setString(3, PasswordUtil.hashPassword(user.getPasswordHash())); // Hashes here
                pstmt.setString(4, user.getEmail());
                pstmt.setString(5, user.getStatus());
                
                int affected = pstmt.executeUpdate();
                if (affected > 0) {
                    try (ResultSet rs = pstmt.getGeneratedKeys()) {
                        if (rs.next()) {
                            user.setId(rs.getInt(1));
                        }
                    }
                    
                    // Assign role
                    if (roleName != null && !roleName.isEmpty()) {
                        String roleSql = "SELECT id FROM roles WHERE name = ?";
                        int roleId = -1;
                        try (PreparedStatement rPstmt = conn.prepareStatement(roleSql)) {
                            rPstmt.setString(1, roleName);
                            try (ResultSet rRs = rPstmt.executeQuery()) {
                                if (rRs.next()) {
                                    roleId = rRs.getInt("id");
                                }
                            }
                        }
                        
                        if (roleId != -1) {
                            String mapSql = "INSERT INTO user_roles (user_id, role_id) VALUES (?, ?)";
                            try (PreparedStatement mPstmt = conn.prepareStatement(mapSql)) {
                                mPstmt.setInt(1, user.getId());
                                mPstmt.setInt(2, roleId);
                                mPstmt.executeUpdate();
                            }
                        }
                    }
                    conn.commit();
                    return true;
                }
            }
        } catch (SQLException e) {
            System.err.println("UserDAO.insert error: " + e.getMessage());
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) {}
            }
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ex) {}
            }
        }
        return false;
    }

    public boolean update(User user, String roleName) {
        String sql = "UPDATE users SET employee_id = ?, username = ?, email = ?, status = ? WHERE id = ?";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                if (user.getEmployeeId() != null && user.getEmployeeId() > 0) {
                    pstmt.setInt(1, user.getEmployeeId());
                } else {
                    pstmt.setNull(1, Types.INTEGER);
                }
                pstmt.setString(2, user.getUsername());
                pstmt.setString(3, user.getEmail());
                pstmt.setString(4, user.getStatus());
                pstmt.setInt(5, user.getId());
                
                pstmt.executeUpdate();
                
                // Update role mapping (delete and re-insert)
                String deleteRoleSql = "DELETE FROM user_roles WHERE user_id = ?";
                try (PreparedStatement dPstmt = conn.prepareStatement(deleteRoleSql)) {
                    dPstmt.setInt(1, user.getId());
                    dPstmt.executeUpdate();
                }

                if (roleName != null && !roleName.isEmpty()) {
                    String roleSql = "SELECT id FROM roles WHERE name = ?";
                    int roleId = -1;
                    try (PreparedStatement rPstmt = conn.prepareStatement(roleSql)) {
                        rPstmt.setString(1, roleName);
                        try (ResultSet rRs = rPstmt.executeQuery()) {
                            if (rRs.next()) {
                                roleId = rRs.getInt("id");
                            }
                        }
                    }
                    
                    if (roleId != -1) {
                        String mapSql = "INSERT INTO user_roles (user_id, role_id) VALUES (?, ?)";
                        try (PreparedStatement mPstmt = conn.prepareStatement(mapSql)) {
                            mPstmt.setInt(1, user.getId());
                            mPstmt.setInt(2, roleId);
                            mPstmt.executeUpdate();
                        }
                    }
                }

                conn.commit();
                return true;
            }
        } catch (SQLException e) {
            System.err.println("UserDAO.update error: " + e.getMessage());
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) {}
            }
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ex) {}
            }
        }
        return false;
    }

    public boolean updatePassword(int userId, String newPassword) {
        String sql = "UPDATE users SET password_hash = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, PasswordUtil.hashPassword(newPassword));
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("UserDAO.updatePassword error: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("UserDAO.delete error: " + e.getMessage());
        }
        return false;
    }

    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        int empId = rs.getInt("employee_id");
        user.setEmployeeId(rs.wasNull() ? null : empId);
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setEmail(rs.getString("email"));
        user.setStatus(rs.getString("status"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            user.setCreatedAt(ts.toLocalDateTime());
        }
        return user;
    }
}
