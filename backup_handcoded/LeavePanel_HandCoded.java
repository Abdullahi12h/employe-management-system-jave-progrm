package com.ems.ui;

import com.ems.EmployeeManagementSystem;
import com.ems.dao.LeaveRequestDAO;
import com.ems.dao.NotificationDAO;
import com.ems.model.LeaveRequest;
import com.ems.model.Notification;
import com.ems.model.User;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class LeavePanel extends JPanel implements ModulePanel {

    private JTable tblLeaves;
    private DefaultTableModel tableModel;
    
    // Employee controls
    private JComboBox<String> cbLeaveType;
    private JTextField txtStartDate; // yyyy-MM-dd
    private JTextField txtEndDate;   // yyyy-MM-dd
    private JTextArea txtReason;
    private JButton btnSubmit;
    private JPanel employeeFormPanel;

    // Manager controls
    private JButton btnApprove;
    private JButton btnReject;
    private JToggleButton btnToggleQueue; // Toggle between Pending Queue and All History
    private JPanel managerControlsPanel;

    private LeaveRequestDAO leaveRequestDAO;
    private NotificationDAO notificationDAO;
    private User currentUser;
    private List<LeaveRequest> currentLeaveList;
    private boolean showingQueueOnly = true;

    public LeavePanel() {
        currentUser = EmployeeManagementSystem.getCurrentUser();
        leaveRequestDAO = new LeaveRequestDAO();
        notificationDAO = new NotificationDAO();
        currentLeaveList = new ArrayList<>();

        setLayout(new BorderLayout(12, 12));
        initComponents();
        refreshData();
    }

    private void initComponents() {
        boolean canApprove = EmployeeManagementSystem.hasPermission("APPROVE_LEAVES");

        // 1. Top Controls Bar
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        if (canApprove) {
            managerControlsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            
            btnToggleQueue = new JToggleButton("Show Processed History", false);
            btnToggleQueue.addActionListener(e -> {
                showingQueueOnly = !btnToggleQueue.isSelected();
                btnToggleQueue.setText(showingQueueOnly ? "Show Processed History" : "Show Pending Queue");
                btnApprove.setVisible(showingQueueOnly);
                btnReject.setVisible(showingQueueOnly);
                loadManagerData();
            });
            managerControlsPanel.add(btnToggleQueue);

            btnApprove = new JButton("Approve");
            btnApprove.putClientProperty(FlatClientProperties.STYLE, "background: #27ae60; foreground: #ffffff; arc: 5; borderWidth: 0");
            btnApprove.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnApprove.addActionListener(e -> processLeave(true));
            managerControlsPanel.add(btnApprove);

            btnReject = new JButton("Reject");
            btnReject.putClientProperty(FlatClientProperties.STYLE, "background: #e74c3c; foreground: #ffffff; arc: 5; borderWidth: 0");
            btnReject.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnReject.addActionListener(e -> processLeave(false));
            managerControlsPanel.add(btnReject);

            topPanel.add(managerControlsPanel, BorderLayout.WEST);
        } else {
            JLabel lblEmpHeader = new JLabel("Apply for Leave / Check History");
            lblEmpHeader.setFont(new Font("Inter", Font.BOLD, 15));
            topPanel.add(lblEmpHeader, BorderLayout.WEST);
        }
        add(topPanel, BorderLayout.NORTH);

        // 2. Center Content Split (Table in center)
        String[] columns = {"ID", "Employee", "Type", "Start Date", "End Date", "Status", "Reason", "Approver Comment"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblLeaves = new JTable(tableModel);
        tblLeaves.setRowHeight(25);
        tblLeaves.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane scrollTable = new JScrollPane(tblLeaves);
        
        // 3. If Employee, add Request Form on left
        if (!canApprove && currentUser.getEmployeeId() != null) {
            employeeFormPanel = new JPanel(new GridBagLayout());
            employeeFormPanel.setBorder(BorderFactory.createTitledBorder("Request Leave"));
            employeeFormPanel.setPreferredSize(new Dimension(320, 500));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(6, 8, 6, 8);
            gbc.weightx = 1.0;

            gbc.gridx = 0; gbc.gridy = 0;
            employeeFormPanel.add(new JLabel("Leave Type:"), gbc);
            cbLeaveType = new JComboBox<>(new String[]{"ANNUAL", "SICK", "EMERGENCY", "UNPAID"});
            gbc.gridy = 1;
            employeeFormPanel.add(cbLeaveType, gbc);

            gbc.gridy = 2;
            employeeFormPanel.add(new JLabel("Start Date (yyyy-MM-dd):"), gbc);
            txtStartDate = new JTextField();
            txtStartDate.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            gbc.gridy = 3;
            employeeFormPanel.add(txtStartDate, gbc);

            gbc.gridy = 4;
            employeeFormPanel.add(new JLabel("End Date (yyyy-MM-dd):"), gbc);
            txtEndDate = new JTextField();
            txtEndDate.setText(LocalDate.now().plusDays(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            gbc.gridy = 5;
            employeeFormPanel.add(txtEndDate, gbc);

            gbc.gridy = 6;
            employeeFormPanel.add(new JLabel("Reason:"), gbc);
            txtReason = new JTextArea(4, 20);
            txtReason.setLineWrap(true);
            txtReason.setWrapStyleWord(true);
            gbc.gridy = 7;
            employeeFormPanel.add(new JScrollPane(txtReason), gbc);

            btnSubmit = new JButton("Submit Request");
            btnSubmit.setFont(new Font("Inter", Font.BOLD, 12));
            btnSubmit.putClientProperty(FlatClientProperties.STYLE, "background: #003366; foreground: #ffffff; arc: 5; borderWidth: 0");
            btnSubmit.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnSubmit.addActionListener(e -> submitRequest());
            
            gbc.gridy = 8;
            gbc.insets = new Insets(15, 8, 5, 8);
            employeeFormPanel.add(btnSubmit, gbc);

            JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, employeeFormPanel, scrollTable);
            split.setDividerLocation(330);
            add(split, BorderLayout.CENTER);
        } else {
            add(scrollTable, BorderLayout.CENTER);
        }
    }

    @Override
    public void refreshData() {
        if (EmployeeManagementSystem.hasPermission("APPROVE_LEAVES")) {
            loadManagerData();
        } else if (currentUser.getEmployeeId() != null) {
            loadEmployeeData();
        }
    }

    private void loadEmployeeData() {
        SwingWorker<List<LeaveRequest>, Void> worker = new SwingWorker<List<LeaveRequest>, Void>() {
            @Override
            protected List<LeaveRequest> doInBackground() throws Exception {
                return leaveRequestDAO.getByEmployee(currentUser.getEmployeeId());
            }

            @Override
            protected void done() {
                try {
                    currentLeaveList = get();
                    populateTable();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void loadManagerData() {
        SwingWorker<List<LeaveRequest>, Void> worker = new SwingWorker<List<LeaveRequest>, Void>() {
            @Override
            protected List<LeaveRequest> doInBackground() throws Exception {
                if (showingQueueOnly) {
                    return leaveRequestDAO.getPending();
                } else {
                    return leaveRequestDAO.getAll();
                }
            }

            @Override
            protected void done() {
                try {
                    currentLeaveList = get();
                    populateTable();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void populateTable() {
        tableModel.setRowCount(0);
        for (LeaveRequest lr : currentLeaveList) {
            tableModel.addRow(new Object[]{
                lr.getId(),
                lr.getEmployeeName(),
                lr.getLeaveType(),
                lr.getStartDate().toString(),
                lr.getEndDate().toString(),
                lr.getStatus(),
                lr.getReason(),
                lr.getComment() != null ? lr.getComment() : ""
            });
        }
    }

    private void submitRequest() {
        String type = cbLeaveType.getSelectedItem().toString();
        String startStr = txtStartDate.getText().trim();
        String endStr = txtEndDate.getText().trim();
        String reason = txtReason.getText().trim();

        if (startStr.isEmpty() || endStr.isEmpty() || reason.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all request fields.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        LocalDate start, end;
        try {
            start = LocalDate.parse(startStr, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            end = LocalDate.parse(endStr, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Dates must be in yyyy-MM-dd format.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (end.isBefore(start)) {
            JOptionPane.showMessageDialog(this, "End date cannot be before start date.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        LeaveRequest req = new LeaveRequest();
        req.setEmployeeId(currentUser.getEmployeeId());
        req.setLeaveType(type);
        req.setStartDate(start);
        req.setEndDate(end);
        req.setReason(reason);
        req.setStatus("PENDING");

        btnSubmit.setEnabled(false);

        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                boolean success = leaveRequestDAO.insert(req);
                if (success) {
                    // Send notification to HR/Managers (simplified: put global notification)
                    Notification n = new Notification();
                    n.setTitle("New Leave Request: " + currentUser.getEmployeeName());
                    n.setMessage("Employee requested " + type + " leave from " + startStr + " to " + endStr + ". Reason: " + reason);
                    n.setRead(false);
                    notificationDAO.insert(n);
                }
                return success;
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(LeavePanel.this, "Leave request submitted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        txtReason.setText("");
                        loadEmployeeData();
                    } else {
                        JOptionPane.showMessageDialog(LeavePanel.this, "Failed to submit leave request.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    btnSubmit.setEnabled(true);
                }
            }
        };
        worker.execute();
    }

    private void processLeave(boolean approve) {
        int row = tblLeaves.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a leave request from the table.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int requestId = (int) tblLeaves.getValueAt(row, 0);
        LeaveRequest selectedReq = null;
        for (LeaveRequest lr : currentLeaveList) {
            if (lr.getId() == requestId) {
                selectedReq = lr;
                break;
            }
        }

        if (selectedReq == null) return;

        String action = approve ? "APPROVED" : "REJECTED";
        String comment = JOptionPane.showInputDialog(this, "Enter decision comment (Optional):", "Add Comment", JOptionPane.PLAIN_MESSAGE);
        if (comment == null) return; // cancelled dialog

        final LeaveRequest finalReq = selectedReq;
        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                boolean success = leaveRequestDAO.approveOrReject(requestId, currentUser.getId(), action, comment);
                if (success) {
                    // Send notification to employee
                    // We must find the user account for this employee
                    int empUserId = -1;
                    try (java.sql.Connection conn = com.ems.util.DatabaseConnection.getConnection();
                         java.sql.PreparedStatement pstmt = conn.prepareStatement("SELECT id FROM users WHERE employee_id = ?")) {
                        pstmt.setInt(1, finalReq.getEmployeeId());
                        try (java.sql.ResultSet rs = pstmt.executeQuery()) {
                            if (rs.next()) {
                                empUserId = rs.getInt("id");
                            }
                        }
                    }

                    if (empUserId != -1) {
                        Notification n = new Notification();
                        n.setUserId(empUserId);
                        n.setTitle("Leave Request " + action);
                        n.setMessage("Your request for " + finalReq.getLeaveType() + " leave (" + finalReq.getStartDate() + " to " + finalReq.getEndDate() + ") was " + action.toLowerCase() + ". Comment: " + comment);
                        n.setRead(false);
                        notificationDAO.insert(n);
                    }
                }
                return success;
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(LeavePanel.this, "Leave request processed successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                        loadManagerData();
                    } else {
                        JOptionPane.showMessageDialog(LeavePanel.this, "Failed to process leave request.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }
}
