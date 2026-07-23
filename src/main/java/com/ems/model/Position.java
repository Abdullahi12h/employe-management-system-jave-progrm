package com.ems.model;

import java.time.LocalDateTime;

public class Position {
    private int id;
    private String title;
    private int departmentId;
    private double basicSalary;
    private LocalDateTime createdAt;
    
    // Joint fields
    private String departmentName;

    public Position() {}

    public Position(int id, String title, int departmentId, double basicSalary, LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.departmentId = departmentId;
        this.basicSalary = basicSalary;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public int getDepartmentId() { return departmentId; }
    public void setDepartmentId(int departmentId) { this.departmentId = departmentId; }

    public double getBasicSalary() { return basicSalary; }
    public void setBasicSalary(double basicSalary) { this.basicSalary = basicSalary; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

    @Override
    public String toString() {
        return title;
    }
}
