package com.ems.dao;

import com.ems.model.Position;
import com.ems.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PositionDAO {

    public List<Position> getAll() {
        List<Position> list = new ArrayList<>();
        String sql = "SELECT p.*, d.name AS department_name FROM positions p " +
                     "LEFT JOIN departments d ON p.department_id = d.id ORDER BY p.title";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSetToPosition(rs));
            }
        } catch (SQLException e) {
            System.err.println("PositionDAO.getAll error: " + e.getMessage());
        }
        return list;
    }

    public List<Position> getByDepartment(int departmentId) {
        List<Position> list = new ArrayList<>();
        String sql = "SELECT p.*, d.name AS department_name FROM positions p " +
                     "LEFT JOIN departments d ON p.department_id = d.id WHERE p.department_id = ? ORDER BY p.title";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, departmentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToPosition(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("PositionDAO.getByDepartment error: " + e.getMessage());
        }
        return list;
    }

    public Position getById(int id) {
        String sql = "SELECT p.*, d.name AS department_name FROM positions p " +
                     "LEFT JOIN departments d ON p.department_id = d.id WHERE p.id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToPosition(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("PositionDAO.getById error: " + e.getMessage());
        }
        return null;
    }

    public boolean insert(Position pos) {
        String sql = "INSERT INTO positions (title, department_id, basic_salary) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, pos.getTitle());
            pstmt.setInt(2, pos.getDepartmentId());
            pstmt.setDouble(3, pos.getBasicSalary());
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        pos.setId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("PositionDAO.insert error: " + e.getMessage());
        }
        return false;
    }

    public boolean update(Position pos) {
        String sql = "UPDATE positions SET title = ?, department_id = ?, basic_salary = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, pos.getTitle());
            pstmt.setInt(2, pos.getDepartmentId());
            pstmt.setDouble(3, pos.getBasicSalary());
            pstmt.setInt(4, pos.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("PositionDAO.update error: " + e.getMessage());
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM positions WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("PositionDAO.delete error: " + e.getMessage());
        }
        return false;
    }

    private Position mapResultSetToPosition(ResultSet rs) throws SQLException {
        Position pos = new Position();
        pos.setId(rs.getInt("id"));
        pos.setTitle(rs.getString("title"));
        pos.setDepartmentId(rs.getInt("department_id"));
        pos.setBasicSalary(rs.getDouble("basic_salary"));
        pos.setDepartmentName(rs.getString("department_name"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            pos.setCreatedAt(ts.toLocalDateTime());
        }
        return pos;
    }
}
