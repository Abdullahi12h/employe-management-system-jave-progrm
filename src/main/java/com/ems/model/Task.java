package com.ems.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Task {
    private int id;
    private String title;
    private String description;
    private int assignedToEmployeeId;   // employee who must do the task
    private int assignedByUserId;       // user (manager/admin) who assigned it
    private LocalDate dueDate;
    private String priority;            // LOW, MEDIUM, HIGH, URGENT
    private String status;              // PENDING, IN_PROGRESS, SUBMITTED, COMPLETED, REJECTED
    private String submissionNotes;     // notes from employee when submitting
    private String reviewNotes;         // feedback from manager after review
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Joint fields (populated from JOINs)
    private String assignedToName;
    private String assignedByUsername;
    private String employeeCode;

    public Task() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getAssignedToEmployeeId() { return assignedToEmployeeId; }
    public void setAssignedToEmployeeId(int assignedToEmployeeId) { this.assignedToEmployeeId = assignedToEmployeeId; }

    public int getAssignedByUserId() { return assignedByUserId; }
    public void setAssignedByUserId(int assignedByUserId) { this.assignedByUserId = assignedByUserId; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getSubmissionNotes() { return submissionNotes; }
    public void setSubmissionNotes(String submissionNotes) { this.submissionNotes = submissionNotes; }

    public String getReviewNotes() { return reviewNotes; }
    public void setReviewNotes(String reviewNotes) { this.reviewNotes = reviewNotes; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getAssignedToName() { return assignedToName; }
    public void setAssignedToName(String assignedToName) { this.assignedToName = assignedToName; }

    public String getAssignedByUsername() { return assignedByUsername; }
    public void setAssignedByUsername(String assignedByUsername) { this.assignedByUsername = assignedByUsername; }

    public String getEmployeeCode() { return employeeCode; }
    public void setEmployeeCode(String employeeCode) { this.employeeCode = employeeCode; }

    @Override
    public String toString() {
        return title + " [" + priority + "] -> " + status;
    }
}
