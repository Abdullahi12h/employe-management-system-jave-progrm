package com.ems.model;

import java.time.LocalDateTime;

public class User {
    private int id;
    private Integer employeeId; // Nullable
    private String username;
    private String passwordHash;
    private String email;
    private String status; // ACTIVE, INACTIVE
    private LocalDateTime createdAt;
    
    // Joint fields
    private String employeeName;
    private String roleName; // From mapping

    public User() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Integer getEmployeeId() { return employeeId; }
    public void setEmployeeId(Integer employeeId) { this.employeeId = employeeId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }

    public String getRoleName() { return roleName; }
    public void setRoleName(String roleName) { this.roleName = roleName; }

    @Override
    public String toString() {
        return username + (roleName != null ? " (" + roleName + ")" : "");
    }
}
