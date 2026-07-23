package com.ems.dao;

import com.ems.model.Task;
import com.ems.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TaskDAO {

    /**
     * Creates the tasks table if it does not exist yet.
     * Called once at startup.
     */
    public void ensureTableExists() {
        String sql = "CREATE TABLE IF NOT EXISTS `tasks` (" +
                "`id` INT AUTO_INCREMENT PRIMARY KEY," +
                "`title` VARCHAR(200) NOT NULL," +
                "`description` TEXT," +
                "`assigned_to_employee_id` INT NOT NULL," +
                "`assigned_by_user_id` INT NOT NULL," +
                "`due_date` DATE NOT NULL," +
                "`priority` ENUM('LOW','MEDIUM','HIGH','URGENT') DEFAULT 'MEDIUM'," +
                "`status` ENUM('PENDING','IN_PROGRESS','SUBMITTED','COMPLETED','REJECTED') DEFAULT 'PENDING'," +
                "`submission_notes` TEXT," +
                "`review_notes` TEXT," +
                "`created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "`updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP," +
                "FOREIGN KEY (`assigned_to_employee_id`) REFERENCES `employees`(`id`) ON DELETE CASCADE," +
                "FOREIGN KEY (`assigned_by_user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            System.err.println("TaskDAO.ensureTableExists error: " + e.getMessage());
        }
    }

    // -------------------------------------------------------
    // Fetch all tasks (for managers/admins)
    // -------------------------------------------------------
    public List<Task> getAll() {
        return query("SELECT t.*, " +
                "CONCAT(e.first_name,' ',e.last_name) AS assigned_to_name, " +
                "e.employee_code, " +
                "u.username AS assigned_by_username " +
                "FROM tasks t " +
                "JOIN employees e ON t.assigned_to_employee_id = e.id " +
                "JOIN users u ON t.assigned_by_user_id = u.id " +
                "ORDER BY t.due_date ASC, t.priority DESC", null);
    }

    // -------------------------------------------------------
    // Fetch tasks assigned to a specific employee
    // -------------------------------------------------------
    public List<Task> getByEmployee(int employeeId) {
        return query("SELECT t.*, " +
                "CONCAT(e.first_name,' ',e.last_name) AS assigned_to_name, " +
                "e.employee_code, " +
                "u.username AS assigned_by_username " +
                "FROM tasks t " +
                "JOIN employees e ON t.assigned_to_employee_id = e.id " +
                "JOIN users u ON t.assigned_by_user_id = u.id " +
                "WHERE t.assigned_to_employee_id = ? " +
                "ORDER BY t.due_date ASC, t.priority DESC", employeeId);
    }

    // -------------------------------------------------------
    // Insert a new task
    // -------------------------------------------------------
    public boolean insert(Task task) {
        String sql = "INSERT INTO tasks (title, description, assigned_to_employee_id, assigned_by_user_id, due_date, priority, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, 'PENDING')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, task.getTitle());
            pstmt.setString(2, task.getDescription());
            pstmt.setInt(3, task.getAssignedToEmployeeId());
            pstmt.setInt(4, task.getAssignedByUserId());
            pstmt.setDate(5, Date.valueOf(task.getDueDate()));
            pstmt.setString(6, task.getPriority());
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) task.setId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("TaskDAO.insert error: " + e.getMessage());
        }
        return false;
    }

    // -------------------------------------------------------
    // Update task details (title, desc, due date, priority)
    // -------------------------------------------------------
    public boolean update(Task task) {
        String sql = "UPDATE tasks SET title=?, description=?, due_date=?, priority=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, task.getTitle());
            pstmt.setString(2, task.getDescription());
            pstmt.setDate(3, Date.valueOf(task.getDueDate()));
            pstmt.setString(4, task.getPriority());
            pstmt.setInt(5, task.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("TaskDAO.update error: " + e.getMessage());
        }
        return false;
    }

    // -------------------------------------------------------
    // Employee submits a completed task
    // -------------------------------------------------------
    public boolean submitTask(int taskId, String submissionNotes) {
        String sql = "UPDATE tasks SET status='SUBMITTED', submission_notes=? WHERE id=? AND status IN ('PENDING','IN_PROGRESS')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, submissionNotes);
            pstmt.setInt(2, taskId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("TaskDAO.submitTask error: " + e.getMessage());
        }
        return false;
    }

    // -------------------------------------------------------
    // Employee marks task as In Progress
    // -------------------------------------------------------
    public boolean markInProgress(int taskId) {
        String sql = "UPDATE tasks SET status='IN_PROGRESS' WHERE id=? AND status='PENDING'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, taskId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("TaskDAO.markInProgress error: " + e.getMessage());
        }
        return false;
    }

    // -------------------------------------------------------
    // Manager reviews a submitted task: COMPLETED or REJECTED
    // -------------------------------------------------------
    public boolean reviewTask(int taskId, String newStatus, String reviewNotes) {
        String sql = "UPDATE tasks SET status=?, review_notes=? WHERE id=? AND status='SUBMITTED'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newStatus);
            pstmt.setString(2, reviewNotes);
            pstmt.setInt(3, taskId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("TaskDAO.reviewTask error: " + e.getMessage());
        }
        return false;
    }

    // -------------------------------------------------------
    // Delete a task
    // -------------------------------------------------------
    public boolean delete(int id) {
        String sql = "DELETE FROM tasks WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("TaskDAO.delete error: " + e.getMessage());
        }
        return false;
    }

    // -------------------------------------------------------
    // Internal query helper
    // -------------------------------------------------------
    private List<Task> query(String sql, Integer employeeIdParam) {
        List<Task> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (employeeIdParam != null) pstmt.setInt(1, employeeIdParam);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            System.err.println("TaskDAO.query error: " + e.getMessage());
        }
        return list;
    }

    private Task map(ResultSet rs) throws SQLException {
        Task t = new Task();
        t.setId(rs.getInt("id"));
        t.setTitle(rs.getString("title"));
        t.setDescription(rs.getString("description"));
        t.setAssignedToEmployeeId(rs.getInt("assigned_to_employee_id"));
        t.setAssignedByUserId(rs.getInt("assigned_by_user_id"));
        Date d = rs.getDate("due_date");
        if (d != null) t.setDueDate(d.toLocalDate());
        t.setPriority(rs.getString("priority"));
        t.setStatus(rs.getString("status"));
        t.setSubmissionNotes(rs.getString("submission_notes"));
        t.setReviewNotes(rs.getString("review_notes"));
        Timestamp ca = rs.getTimestamp("created_at");
        if (ca != null) t.setCreatedAt(ca.toLocalDateTime());
        Timestamp ua = rs.getTimestamp("updated_at");
        if (ua != null) t.setUpdatedAt(ua.toLocalDateTime());
        t.setAssignedToName(rs.getString("assigned_to_name"));
        t.setAssignedByUsername(rs.getString("assigned_by_username"));
        t.setEmployeeCode(rs.getString("employee_code"));
        return t;
    }
}
