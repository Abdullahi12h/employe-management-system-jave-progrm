package com.ems.ui;

import com.ems.dao.ActivityLogDAO;
import com.ems.dao.AttendanceDAO;
import com.ems.dao.DepartmentDAO;
import com.ems.dao.EmployeeDAO;
import com.ems.model.ActivityLog;
import com.ems.model.Attendance;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DashboardPanel extends JPanel implements ModulePanel {

    private JLabel lblTotalEmployees;
    private JLabel lblTotalDepts;
    private JLabel lblPendingLeaves;
    private JLabel lblTodayPresent;
    private JTextArea txtActivityFeed;
    
    private EmployeeDAO employeeDAO;
    private DepartmentDAO departmentDAO;
    private AttendanceDAO attendanceDAO;
    private ActivityLogDAO logDAO;
    
    // Custom attendance chart variables
    private int presentCount = 0;
    private int lateCount = 0;
    private int absentCount = 0;
    private int totalToday = 0;

    public DashboardPanel() {
        employeeDAO = new EmployeeDAO();
        departmentDAO = new DepartmentDAO();
        attendanceDAO = new AttendanceDAO();
        logDAO = new ActivityLogDAO();

        setLayout(new BorderLayout(15, 15));
        initComponents();
        refreshData();
    }

    private void initComponents() {
        boolean hasAccess = com.ems.EmployeeManagementSystem.hasPermission("VIEW_EMPLOYEES");

        // 1. Stats Cards Grid
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 15, 15));
        statsPanel.setOpaque(false);

        if (hasAccess) {
            statsPanel.add(createStatCard("Total Employees", lblTotalEmployees = new JLabel("0"), new Color(0, 51, 102)));
            statsPanel.add(createStatCard("Active Departments", lblTotalDepts = new JLabel("0"), new Color(153, 51, 153)));
            statsPanel.add(createStatCard("Pending Leaves", lblPendingLeaves = new JLabel("0"), new Color(204, 102, 0)));
            statsPanel.add(createStatCard("Clocked In Today", lblTodayPresent = new JLabel("0"), new Color(0, 102, 51)));
        } else {
            statsPanel.add(createStatCard("My Monthly Salary", lblTotalEmployees = new JLabel("$0.00"), new Color(0, 51, 102)));
            statsPanel.add(createStatCard("My Attendance Rate", lblTotalDepts = new JLabel("0%"), new Color(153, 51, 153)));
            statsPanel.add(createStatCard("My Pending Leaves", lblPendingLeaves = new JLabel("0"), new Color(204, 102, 0)));
            statsPanel.add(createStatCard("Today's Status", lblTodayPresent = new JLabel("Not Clocked In"), new Color(0, 102, 51)));
        }

        add(statsPanel, BorderLayout.NORTH);

        // 2. Center Content Split (Chart on the left, Activity on the right)
        JPanel mainContent = new JPanel(new GridLayout(1, 2, 15, 15));
        mainContent.setOpaque(false);

        // Attendance Chart Card
        JPanel chartCard = new JPanel(new BorderLayout(10, 10));
        chartCard.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        chartCard.putClientProperty(FlatClientProperties.STYLE, "background: @panel.background; arc: 10; borderWidth: 1; borderColor: @component.borderColor");
        
        JLabel lblChartTitle = new JLabel(hasAccess ? "Today's Attendance Summary" : "My Attendance Summary (This Month)");
        lblChartTitle.setFont(new Font("Inter", Font.BOLD, 16));
        chartCard.add(lblChartTitle, BorderLayout.NORTH);

        // Custom chart drawing component
        JComponent chartComponent = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                
                if (totalToday == 0) {
                    g2d.setColor(Color.GRAY);
                    g2d.drawString(hasAccess ? "No attendance data logged for today." : "No personal attendance data logged for this month.", w / 2 - 120, h / 2);
                    return;
                }

                // Draw Stacked Bar
                int barHeight = 35;
                int barY = h / 2 - 30;
                int barX = 20;
                int maxBarWidth = w - 40;

                double pPct = (double) presentCount / totalToday;
                double lPct = (double) lateCount / totalToday;
                double aPct = (double) absentCount / totalToday;

                int pWidth = (int) (maxBarWidth * pPct);
                int lWidth = (int) (maxBarWidth * lPct);
                int aWidth = maxBarWidth - pWidth - lWidth; // fill remaining

                // Present (Green)
                g2d.setColor(new Color(39, 174, 96));
                g2d.fillRoundRect(barX, barY, pWidth + lWidth + aWidth, barHeight, 10, 10); // base rounded back

                g2d.setColor(new Color(39, 174, 96));
                g2d.fillRect(barX, barY, pWidth, barHeight);

                // Late (Orange)
                g2d.setColor(new Color(230, 126, 34));
                g2d.fillRect(barX + pWidth, barY, lWidth, barHeight);

                // Absent (Red)
                g2d.setColor(new Color(231, 76, 60));
                // Round the right corners
                g2d.fillRect(barX + pWidth + lWidth, barY, aWidth, barHeight);
                
                // Redraw outline round rect to smooth edges
                g2d.setColor(UIManager.getColor("Component.borderColor"));
                g2d.drawRoundRect(barX, barY, maxBarWidth, barHeight, 10, 10);

                // Draw Legends
                int legendY = barY + barHeight + 30;
                
                // Present Legend
                g2d.setColor(new Color(39, 174, 96));
                g2d.fillOval(barX, legendY - 10, 12, 12);
                g2d.setColor(UIManager.getColor("Label.foreground"));
                g2d.drawString(String.format("On Time: %d (%.0f%%)", presentCount, pPct * 100), barX + 20, legendY);

                // Late Legend
                g2d.setColor(new Color(230, 126, 34));
                g2d.fillOval(barX + 130, legendY - 10, 12, 12);
                g2d.setColor(UIManager.getColor("Label.foreground"));
                g2d.drawString(String.format("Late: %d (%.0f%%)", lateCount, lPct * 100), barX + 150, legendY);

                // Absent Legend
                g2d.setColor(new Color(231, 76, 60));
                g2d.fillOval(barX + 240, legendY - 10, 12, 12);
                g2d.setColor(UIManager.getColor("Label.foreground"));
                g2d.drawString(String.format("Absent: %d (%.0f%%)", absentCount, aPct * 100), barX + 260, legendY);
            }
        };
        chartCard.add(chartComponent, BorderLayout.CENTER);
        mainContent.add(chartCard);

        // Activity Feed Card
        JPanel activityCard = new JPanel(new BorderLayout(10, 10));
        activityCard.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        activityCard.putClientProperty(FlatClientProperties.STYLE, "background: @panel.background; arc: 10; borderWidth: 1; borderColor: @component.borderColor");

        JLabel lblActivityTitle = new JLabel(hasAccess ? "Recent System Logs" : "My Recent Activity");
        lblActivityTitle.setFont(new Font("Inter", Font.BOLD, 16));
        activityCard.add(lblActivityTitle, BorderLayout.NORTH);

        txtActivityFeed = new JTextArea();
        txtActivityFeed.setEditable(false);
        txtActivityFeed.setFont(new Font("Inter", Font.PLAIN, 12));
        txtActivityFeed.setLineWrap(true);
        txtActivityFeed.setWrapStyleWord(true);
        txtActivityFeed.setMargin(new Insets(5, 5, 5, 5));

        JScrollPane scrollActivity = new JScrollPane(txtActivityFeed);
        scrollActivity.setBorder(null);
        activityCard.add(scrollActivity, BorderLayout.CENTER);

        mainContent.add(activityCard);

        add(mainContent, BorderLayout.CENTER);
    }

    private JPanel createStatCard(String title, JLabel lblValue, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        card.setPreferredSize(new Dimension(200, 100));
        card.putClientProperty(FlatClientProperties.STYLE, "background: @panel.background; arc: 10; borderWidth: 1; borderColor: @component.borderColor");

        // Color Accent strip at top
        JPanel accentStrip = new JPanel();
        accentStrip.setPreferredSize(new Dimension(200, 4));
        accentStrip.setBackground(accentColor);
        card.add(accentStrip, BorderLayout.NORTH);

        JPanel inner = new JPanel(new GridLayout(2, 1, 2, 2));
        inner.setOpaque(false);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Inter", Font.PLAIN, 13));
        lblTitle.setForeground(UIManager.getColor("Label.disabledForeground"));

        lblValue.setFont(new Font("Inter", Font.BOLD, 28));
        lblValue.setForeground(accentColor);

        inner.add(lblTitle);
        inner.add(lblValue);
        card.add(inner, BorderLayout.CENTER);

        return card;
    }

    @Override
    public void refreshData() {
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            private int totalEmployees;
            private int totalDepts;
            private int pendingLeaves;
            private int loggedToday;
            private List<ActivityLog> logs;
            private List<Attendance> attendanceToday;

            // Employee personal info
            private double basicSalary = 0.0;
            private double attendanceRate = 0.0;
            private String todayStatus = "Not Clocked In";
            private int personalPresentCount = 0;
            private int personalLateCount = 0;
            private int personalAbsentCount = 0;
            private int personalTotalDays = 0;

            @Override
            protected Void doInBackground() throws Exception {
                boolean hasAccess = com.ems.EmployeeManagementSystem.hasPermission("VIEW_EMPLOYEES");
                com.ems.model.User user = com.ems.EmployeeManagementSystem.getCurrentUser();

                if (hasAccess) {
                    totalEmployees = employeeDAO.getAll().size();
                    totalDepts = departmentDAO.getAll().size();
                    
                    // Get pending leaves count
                    String leaveSql = "SELECT COUNT(*) FROM leave_requests WHERE status = 'PENDING'";
                    try (java.sql.Connection conn = com.ems.util.DatabaseConnection.getConnection();
                         java.sql.Statement stmt = conn.createStatement();
                         java.sql.ResultSet rs = stmt.executeQuery(leaveSql)) {
                        if (rs.next()) {
                            pendingLeaves = rs.getInt(1);
                        }
                    }

                    attendanceToday = attendanceDAO.getByDate(LocalDate.now());
                    loggedToday = attendanceToday.size();
                    logs = logDAO.getAll();
                } else {
                    Integer empId = user.getEmployeeId();

                    // 1. Basic Salary
                    if (empId != null) {
                        String salarySql = "SELECT p.basic_salary FROM positions p JOIN employees e ON p.id = e.position_id WHERE e.id = ?";
                        try (java.sql.Connection conn = com.ems.util.DatabaseConnection.getConnection();
                             java.sql.PreparedStatement pstmt = conn.prepareStatement(salarySql)) {
                            pstmt.setInt(1, empId);
                            try (java.sql.ResultSet rs = pstmt.executeQuery()) {
                                if (rs.next()) {
                                    basicSalary = rs.getDouble("basic_salary");
                                }
                            }
                        }
                    }

                    // 2. Personal Pending Leaves
                    if (empId != null) {
                        String leaveSql = "SELECT COUNT(*) FROM leave_requests WHERE employee_id = ? AND status = 'PENDING'";
                        try (java.sql.Connection conn = com.ems.util.DatabaseConnection.getConnection();
                             java.sql.PreparedStatement pstmt = conn.prepareStatement(leaveSql)) {
                            pstmt.setInt(1, empId);
                            try (java.sql.ResultSet rs = pstmt.executeQuery()) {
                                if (rs.next()) {
                                    pendingLeaves = rs.getInt(1);
                                }
                            }
                        }
                    }

                    // 3. Personal Attendance stats for the current month
                    if (empId != null) {
                        String attSql = "SELECT status, COUNT(*) as cnt FROM attendance WHERE employee_id = ? AND MONTH(date) = MONTH(CURRENT_DATE()) GROUP BY status";
                        try (java.sql.Connection conn = com.ems.util.DatabaseConnection.getConnection();
                             java.sql.PreparedStatement pstmt = conn.prepareStatement(attSql)) {
                            pstmt.setInt(1, empId);
                            try (java.sql.ResultSet rs = pstmt.executeQuery()) {
                                int totalDays = 0;
                                int presentDays = 0;
                                int lateDays = 0;
                                int absentDays = 0;
                                while (rs.next()) {
                                    String status = rs.getString("status");
                                    int count = rs.getInt("cnt");
                                    totalDays += count;
                                    switch (status) {
                                        case "PRESENT":
                                            presentDays += count;
                                            break;
                                        case "LATE":
                                            lateDays += count;
                                            break;
                                        case "ABSENT":
                                            absentDays += count;
                                            break;
                                        case "HALFDAY":
                                            presentDays += count;
                                            break;
                                    }
                                }

                                personalPresentCount = presentDays;
                                personalLateCount = lateDays;
                                personalAbsentCount = absentDays;
                                personalTotalDays = totalDays;

                                if (totalDays > 0) {
                                    attendanceRate = ((double) (presentDays + lateDays) / totalDays) * 100;
                                } else {
                                    attendanceRate = 0.0;
                                }
                            }
                        }

                        // Today's personal clock in status
                        String todaySql = "SELECT check_in, status FROM attendance WHERE employee_id = ? AND date = CURRENT_DATE()";
                        try (java.sql.Connection conn = com.ems.util.DatabaseConnection.getConnection();
                             java.sql.PreparedStatement pstmt = conn.prepareStatement(todaySql)) {
                            pstmt.setInt(1, empId);
                            try (java.sql.ResultSet rs = pstmt.executeQuery()) {
                                if (rs.next()) {
                                    java.sql.Time checkIn = rs.getTime("check_in");
                                    String status = rs.getString("status");
                                    todayStatus = (checkIn != null) ? "Clocked In (" + status + ")" : "Absent";
                                } else {
                                    todayStatus = "Not Clocked In";
                                }
                            }
                        }
                    }

                    // 4. Fetch personal activity logs
                    logs = new java.util.ArrayList<>();
                    String logSql = "SELECT al.*, u.username FROM activity_logs al " +
                                    "LEFT JOIN users u ON al.user_id = u.id " +
                                    "WHERE al.user_id = ? " +
                                    "ORDER BY al.created_at DESC LIMIT 100";
                    try (java.sql.Connection conn = com.ems.util.DatabaseConnection.getConnection();
                         java.sql.PreparedStatement pstmt = conn.prepareStatement(logSql)) {
                        pstmt.setInt(1, user.getId());
                        try (java.sql.ResultSet rs = pstmt.executeQuery()) {
                            while (rs.next()) {
                                com.ems.model.ActivityLog log = new com.ems.model.ActivityLog();
                                log.setId(rs.getInt("id"));
                                log.setAction(rs.getString("action"));
                                log.setDetails(rs.getString("details"));
                                log.setIpAddress(rs.getString("ip_address"));
                                java.sql.Timestamp ts = rs.getTimestamp("created_at");
                                if (ts != null) log.setCreatedAt(ts.toLocalDateTime());
                                log.setUsername(rs.getString("username"));
                                logs.add(log);
                            }
                        }
                    }
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    boolean hasAccess = com.ems.EmployeeManagementSystem.hasPermission("VIEW_EMPLOYEES");

                    if (hasAccess) {
                        lblTotalEmployees.setText(String.valueOf(totalEmployees));
                        lblTotalDepts.setText(String.valueOf(totalDepts));
                        lblPendingLeaves.setText(String.valueOf(pendingLeaves));
                        lblTodayPresent.setText(String.valueOf(loggedToday));

                        // Calculate Attendance Summary stats
                        presentCount = 0;
                        lateCount = 0;
                        absentCount = 0;
                        totalToday = loggedToday;

                        if (attendanceToday != null) {
                            for (Attendance att : attendanceToday) {
                                switch (att.getStatus()) {
                                    case "PRESENT":
                                        presentCount++;
                                        break;
                                    case "LATE":
                                        lateCount++;
                                        break;
                                    case "ABSENT":
                                        absentCount++;
                                        break;
                                    case "HALFDAY":
                                        presentCount++;
                                        break;
                                }
                            }
                        }
                    } else {
                        lblTotalEmployees.setText(String.format("$%,.2f", basicSalary));
                        lblTotalDepts.setText(String.format("%.1f%%", attendanceRate));
                        lblPendingLeaves.setText(String.valueOf(pendingLeaves));
                        lblTodayPresent.setText(todayStatus);

                        presentCount = personalPresentCount;
                        lateCount = personalLateCount;
                        absentCount = personalAbsentCount;
                        totalToday = personalTotalDays;
                    }

                    // Build activity feed string
                    StringBuilder sb = new StringBuilder();
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                    int maxLogs = Math.min(logs.size(), 12);
                    for (int i = 0; i < maxLogs; i++) {
                        ActivityLog log = logs.get(i);
                        sb.append("[").append(log.getCreatedAt().format(formatter)).append("] ")
                          .append(log.getUsername() != null ? log.getUsername() : "System")
                          .append(": ").append(log.getDetails()).append("\n\n");
                    }
                    txtActivityFeed.setText(sb.toString());

                    // Trigger repaint of the custom chart
                    repaint();

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }
}
