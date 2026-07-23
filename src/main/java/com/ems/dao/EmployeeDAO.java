package com.ems.dao;

import com.ems.model.Employee;
import com.ems.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {

    public List<Employee> getAll() {
        List<Employee> list = new ArrayList<>();
        String sql = "SELECT e.*, p.title AS position_title, d.name AS department_name FROM employees e " +
                     "LEFT JOIN positions p ON e.position_id = p.id " +
                     "LEFT JOIN departments d ON p.department_id = d.id " +
                     "ORDER BY e.employee_code";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSetToEmployee(rs));
            }
        } catch (SQLException e) {
            System.err.println("EmployeeDAO.getAll error: " + e.getMessage());
        }
        return list;
    }

    public List<Employee> search(String query, String deptFilter, String posFilter, String statusFilter) {
        List<Employee> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT e.*, p.title AS position_title, d.name AS department_name FROM employees e " +
            "LEFT JOIN positions p ON e.position_id = p.id " +
            "LEFT JOIN departments d ON p.department_id = d.id " +
            "WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();

        if (query != null && !query.trim().isEmpty()) {
            sql.append("AND (e.employee_code LIKE ? OR e.first_name LIKE ? OR e.last_name LIKE ? OR e.email LIKE ? OR e.phone LIKE ?) ");
            String q = "%" + query.trim() + "%";
            params.add(q);
            params.add(q);
            params.add(q);
            params.add(q);
            params.add(q);
        }

        if (deptFilter != null && !deptFilter.isEmpty() && !deptFilter.equals("All Departments")) {
            sql.append("AND d.name = ? ");
            params.add(deptFilter);
        }

        if (posFilter != null && !posFilter.isEmpty() && !posFilter.equals("All Positions")) {
            sql.append("AND p.title = ? ");
            params.add(posFilter);
        }

        if (statusFilter != null && !statusFilter.isEmpty() && !statusFilter.equals("All Statuses")) {
            sql.append("AND e.status = ? ");
            params.add(statusFilter);
        }

        sql.append("ORDER BY e.employee_code");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToEmployee(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("EmployeeDAO.search error: " + e.getMessage());
        }
        return list;
    }

    public Employee getById(int id) {
        String sql = "SELECT e.*, p.title AS position_title, d.name AS department_name FROM employees e " +
                     "LEFT JOIN positions p ON e.position_id = p.id " +
                     "LEFT JOIN departments d ON p.department_id = d.id " +
                     "WHERE e.id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToEmployee(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("EmployeeDAO.getById error: " + e.getMessage());
        }
        return null;
    }

    public Employee getByCode(String code) {
        String sql = "SELECT e.*, p.title AS position_title, d.name AS department_name FROM employees e " +
                     "LEFT JOIN positions p ON e.position_id = p.id " +
                     "LEFT JOIN departments d ON p.department_id = d.id " +
                     "WHERE e.employee_code = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, code);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToEmployee(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("EmployeeDAO.getByCode error: " + e.getMessage());
        }
        return null;
    }

    public boolean insert(Employee emp) {
        if (emp.getEmployeeCode() == null || emp.getEmployeeCode().isEmpty()) {
            emp.setEmployeeCode(generateEmployeeCode());
        }
        String sql = "INSERT INTO employees (employee_code, first_name, last_name, email, phone, hire_date, status, position_id, photo_path) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, emp.getEmployeeCode());
            pstmt.setString(2, emp.getFirstName());
            pstmt.setString(3, emp.getLastName());
            pstmt.setString(4, emp.getEmail());
            pstmt.setString(5, emp.getPhone());
            pstmt.setDate(6, Date.valueOf(emp.getHireDate()));
            pstmt.setString(7, emp.getStatus());
            if (emp.getPositionId() > 0) {
                pstmt.setInt(8, emp.getPositionId());
            } else {
                pstmt.setNull(8, Types.INTEGER);
            }
            pstmt.setString(9, emp.getPhotoPath());
            
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        emp.setId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("EmployeeDAO.insert error: " + e.getMessage());
        }
        return false;
    }

    public boolean update(Employee emp) {
        String sql = "UPDATE employees SET first_name = ?, last_name = ?, email = ?, phone = ?, hire_date = ?, status = ?, position_id = ?, photo_path = ? " +
                     "WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, emp.getFirstName());
            pstmt.setString(2, emp.getLastName());
            pstmt.setString(3, emp.getEmail());
            pstmt.setString(4, emp.getPhone());
            pstmt.setDate(5, Date.valueOf(emp.getHireDate()));
            pstmt.setString(6, emp.getStatus());
            if (emp.getPositionId() > 0) {
                pstmt.setInt(7, emp.getPositionId());
            } else {
                pstmt.setNull(7, Types.INTEGER);
            }
            pstmt.setString(8, emp.getPhotoPath());
            pstmt.setInt(9, emp.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("EmployeeDAO.update error: " + e.getMessage());
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM employees WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("EmployeeDAO.delete error: " + e.getMessage());
        }
        return false;
    }

    private String generateEmployeeCode() {
        String sql = "SELECT MAX(id) FROM employees";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                int nextId = rs.getInt(1) + 1;
                return "EMP-" + String.format("%03d", nextId);
            }
        } catch (SQLException e) {
            System.err.println("EmployeeDAO.generateEmployeeCode error: " + e.getMessage());
        }
        return "EMP-" + System.currentTimeMillis() % 1000;
    }

    private Employee mapResultSetToEmployee(ResultSet rs) throws SQLException {
        Employee emp = new Employee();
        emp.setId(rs.getInt("id"));
        emp.setEmployeeCode(rs.getString("employee_code"));
        emp.setFirstName(rs.getString("first_name"));
        emp.setLastName(rs.getString("last_name"));
        emp.setEmail(rs.getString("email"));
        emp.setPhone(rs.getString("phone"));
        Date date = rs.getDate("hire_date");
        if (date != null) {
            emp.setHireDate(date.toLocalDate());
        }
        emp.setStatus(rs.getString("status"));
        emp.setPositionId(rs.getInt("position_id"));
        emp.setPhotoPath(rs.getString("photo_path"));
        emp.setPositionTitle(rs.getString("position_title"));
        emp.setDepartmentName(rs.getString("department_name"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            emp.setCreatedAt(ts.toLocalDateTime());
        }
        return emp;
    }
}
