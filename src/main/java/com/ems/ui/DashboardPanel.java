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
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DashboardPanel extends JPanel implements ModulePanel {

    private JLabel lblTotalEmployees;
    private JLabel lblTotalDepts;
    private JLabel lblPendingLeaves;
    private JLabel lblTodayPresent;
    private JPanel pnlActivityFeed; // Redesigned activity feed panel
    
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

        initComponents();
        
        // Build our beautiful dashboard programmatically
        buildBeautifulDashboard();
        
        refreshData();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    private void buildBeautifulDashboard() {
        boolean hasAccess = com.ems.EmployeeManagementSystem.hasPermission("VIEW_EMPLOYEES");
        
        // Reset layout of this panel
        removeAll();
        setLayout(new BorderLayout(15, 15));

        // 1. Stats Cards Grid
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 15, 15));
        statsPanel.setOpaque(false);

        if (hasAccess) {
            statsPanel.add(createStatCard("Total Employees", lblTotalEmployees = new JLabel("0"), new Color(59, 130, 246))); // Blue
            statsPanel.add(createStatCard("Active Departments", lblTotalDepts = new JLabel("0"), new Color(168, 85, 247))); // Purple
            statsPanel.add(createStatCard("Pending Leaves", lblPendingLeaves = new JLabel("0"), new Color(249, 115, 22))); // Orange
            statsPanel.add(createStatCard("Clocked In Today", lblTodayPresent = new JLabel("0"), new Color(16, 185, 129))); // Emerald Green
        } else {
            statsPanel.add(createStatCard("My Monthly Salary", lblTotalEmployees = new JLabel("$0.00"), new Color(59, 130, 246)));
            statsPanel.add(createStatCard("My Attendance Rate", lblTotalDepts = new JLabel("0%"), new Color(168, 85, 247)));
            statsPanel.add(createStatCard("My Pending Leaves", lblPendingLeaves = new JLabel("0"), new Color(249, 115, 22)));
            statsPanel.add(createStatCard("Today's Status", lblTodayPresent = new JLabel("Not Clocked In"), new Color(16, 185, 129)));
        }

        add(statsPanel, BorderLayout.NORTH);

        // 2. Center Content Split (Donut Chart on left, Activity Cards on right)
        JPanel mainContent = new JPanel(new GridLayout(1, 2, 15, 15));
        mainContent.setOpaque(false);

        // Attendance Chart Card
        JPanel chartCard = new JPanel(new BorderLayout(10, 10));
        chartCard.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        chartCard.putClientProperty(FlatClientProperties.STYLE, "background: @panel.background; arc: 16; borderWidth: 1; borderColor: @component.borderColor");
        
        JLabel lblChartTitle = new JLabel(hasAccess ? "Today's Attendance Summary" : "My Attendance Summary (This Month)");
        lblChartTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        chartCard.add(lblChartTitle, BorderLayout.NORTH);

        // Donut Chart Component
        JComponent chartComponent = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                
                if (totalToday == 0) {
                    g2d.setColor(new Color(156, 163, 175));
                    g2d.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                    String noDataMsg = hasAccess ? "No attendance data logged for today." : "No personal attendance data logged for this month.";
                    FontMetrics fm = g2d.getFontMetrics();
                    g2d.drawString(noDataMsg, (w - fm.stringWidth(noDataMsg)) / 2, h / 2);
                    g2d.dispose();
                    return;
                }

                // Size of the donut ring
                int size = Math.min(w, h) - 100;
                if (size < 120) size = 120;
                if (size > 170) size = 170;
                
                int x = (w - size) / 2;
                int y = (h - size) / 2 - 20;

                double pPct = (double) presentCount / totalToday;
                double lPct = (double) lateCount / totalToday;
                double aPct = (double) absentCount / totalToday;

                int pAngle = (int) Math.round(pPct * 360);
                int lAngle = (int) Math.round(lPct * 360);
                int aAngle = 360 - pAngle - lAngle;

                g2d.setStroke(new BasicStroke(16, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                int startAngle = 90; // Start at the top

                // Present (Emerald Green)
                if (pAngle > 0) {
                    g2d.setColor(new Color(16, 185, 129));
                    g2d.drawArc(x + 8, y + 8, size - 16, size - 16, startAngle, -pAngle);
                    startAngle -= pAngle;
                }

                // Late (Amber Orange)
                if (lAngle > 0) {
                    g2d.setColor(new Color(245, 158, 11));
                    g2d.drawArc(x + 8, y + 8, size - 16, size - 16, startAngle, -lAngle);
                    startAngle -= lAngle;
                }

                // Absent (Rose Red)
                if (aAngle > 0) {
                    g2d.setColor(new Color(239, 68, 68));
                    g2d.drawArc(x + 8, y + 8, size - 16, size - 16, startAngle, -aAngle);
                }

                // Draw Inner Center Text (Total count and label)
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 26));
                g2d.setColor(UIManager.getColor("Label.foreground"));
                String countStr = String.valueOf(totalToday);
                FontMetrics fmCount = g2d.getFontMetrics();
                g2d.drawString(countStr, x + (size - fmCount.stringWidth(countStr)) / 2, y + (size / 2) + 2);

                g2d.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                g2d.setColor(new Color(156, 163, 175));
                String labelStr = hasAccess ? "Total Logs" : "Total Days";
                FontMetrics fmLabel = g2d.getFontMetrics();
                g2d.drawString(labelStr, x + (size - fmLabel.stringWidth(labelStr)) / 2, y + (size / 2) + 18);

                // Draw Legends centered horizontally at bottom
                g2d.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                int legendY = y + size + 35;
                
                int totalLegendWidth = 320;
                int startLegendX = (w - totalLegendWidth) / 2;

                // Present Legend
                g2d.setColor(new Color(16, 185, 129));
                g2d.fillOval(startLegendX, legendY - 9, 10, 10);
                g2d.setColor(UIManager.getColor("Label.foreground"));
                g2d.drawString(String.format("On Time (%d)", presentCount), startLegendX + 15, legendY);

                // Late Legend
                g2d.setColor(new Color(245, 158, 11));
                g2d.fillOval(startLegendX + 115, legendY - 9, 10, 10);
                g2d.setColor(UIManager.getColor("Label.foreground"));
                g2d.drawString(String.format("Late (%d)", lateCount), startLegendX + 130, legendY);

                // Absent Legend
                g2d.setColor(new Color(239, 68, 68));
                g2d.fillOval(startLegendX + 220, legendY - 9, 10, 10);
                g2d.setColor(UIManager.getColor("Label.foreground"));
                g2d.drawString(String.format("Absent (%d)", absentCount), startLegendX + 235, legendY);

                g2d.dispose();
            }
        };
        chartCard.add(chartComponent, BorderLayout.CENTER);
        mainContent.add(chartCard);

        // Activity Feed Card
        JPanel activityCard = new JPanel(new BorderLayout(10, 10));
        activityCard.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        activityCard.putClientProperty(FlatClientProperties.STYLE, "background: @panel.background; arc: 16; borderWidth: 1; borderColor: @component.borderColor");

        JLabel lblActivityTitle = new JLabel(hasAccess ? "Recent System Logs" : "My Recent Activity");
        lblActivityTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        activityCard.add(lblActivityTitle, BorderLayout.NORTH);

        pnlActivityFeed = new JPanel();
        pnlActivityFeed.setLayout(new BoxLayout(pnlActivityFeed, BoxLayout.Y_AXIS));
        pnlActivityFeed.setOpaque(false);

        JScrollPane scrollActivity = new JScrollPane(pnlActivityFeed);
        scrollActivity.setBorder(null);
        scrollActivity.setOpaque(false);
        scrollActivity.getViewport().setOpaque(false);
        scrollActivity.getVerticalScrollBar().setUnitIncrement(16);
        activityCard.add(scrollActivity, BorderLayout.CENTER);

        mainContent.add(activityCard);

        add(mainContent, BorderLayout.CENTER);
        
        revalidate();
    }

    private JPanel createStatCard(String title, JLabel lblValue, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(15, 10));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        card.putClientProperty(FlatClientProperties.STYLE, "background: @panel.background; arc: 16; borderWidth: 1; borderColor: @component.borderColor");

        // Text wrapper (left side)
        JPanel textPanel = new JPanel(new GridLayout(2, 1, 2, 2));
        textPanel.setOpaque(false);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblTitle.setForeground(new Color(156, 163, 175)); // Slate 400

        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblValue.setForeground(UIManager.getColor("Label.foreground")); // Uses theme default white/black

        textPanel.add(lblTitle);
        textPanel.add(lblValue);
        card.add(textPanel, BorderLayout.CENTER);

        // Icon Badge wrapper (right side)
        JPanel iconContainer = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();

                // Translucent circle background (15% opacity)
                g2d.setColor(new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 38));
                g2d.fillOval(0, 0, w, h);

                // Draw sleek outline icon
                g2d.setColor(accentColor);
                g2d.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = w / 2;
                int cy = h / 2;

                if (title.contains("Employees") || title.contains("Salary")) {
                    if (title.contains("Salary")) {
                        g2d.setFont(new Font("Segoe UI", Font.BOLD, 18));
                        g2d.drawString("$", cx - 5, cy + 6);
                    } else {
                        g2d.drawOval(cx - 5, cy - 8, 10, 10);
                        g2d.drawArc(cx - 10, cy + 2, 20, 10, 0, 180);
                    }
                } else if (title.contains("Departments") || title.contains("Rate")) {
                    g2d.drawRoundRect(cx - 8, cy - 8, 7, 7, 2, 2);
                    g2d.drawRoundRect(cx + 1, cy - 8, 7, 7, 2, 2);
                    g2d.drawRoundRect(cx - 8, cy + 1, 7, 7, 2, 2);
                    g2d.drawRoundRect(cx + 1, cy + 1, 7, 7, 2, 2);
                } else if (title.contains("Leaves")) {
                    g2d.drawRoundRect(cx - 8, cy - 7, 16, 15, 3, 3);
                    g2d.drawLine(cx - 8, cy - 2, cx + 8, cy - 2);
                    g2d.drawLine(cx - 3, cy - 7, cx - 3, cy - 4);
                    g2d.drawLine(cx + 3, cy - 7, cx + 3, cy - 4);
                } else {
                    g2d.drawOval(cx - 9, cy - 9, 18, 18);
                    g2d.drawLine(cx, cy, cx, cy - 5);
                    g2d.drawLine(cx, cy, cx + 4, cy);
                }
                g2d.dispose();
            }
        };
        iconContainer.setPreferredSize(new Dimension(46, 46));
        iconContainer.setOpaque(false);
        card.add(iconContainer, BorderLayout.EAST);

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

                    // Render activity feed cards
                    pnlActivityFeed.removeAll();
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                    int maxLogs = Math.min(logs.size(), 12);
                    for (int i = 0; i < maxLogs; i++) {
                        ActivityLog log = logs.get(i);
                        
                        JPanel logItem = new JPanel(new BorderLayout(10, 5));
                        logItem.setOpaque(false);
                        logItem.setBorder(BorderFactory.createEmptyBorder(8, 5, 8, 5));
                        
                        JPanel dot = new JPanel() {
                            @Override
                            protected void paintComponent(Graphics g) {
                                super.paintComponent(g);
                                Graphics2D g2d = (Graphics2D) g.create();
                                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                                
                                Color c = new Color(99, 102, 241); // Indigo
                                String act = log.getAction();
                                if (act != null) {
                                    if (act.contains("LOGIN") || act.contains("CLOCK_IN")) {
                                        c = new Color(16, 185, 129); // Green
                                    } else if (act.contains("LOGOUT") || act.contains("CLOCK_OUT")) {
                                        c = new Color(245, 158, 11); // Orange
                                    } else if (act.contains("ERROR") || act.contains("DELETE")) {
                                        c = new Color(239, 68, 68); // Red
                                    }
                                }
                                g2d.setColor(c);
                                g2d.fillOval(4, 8, 8, 8);
                                g2d.dispose();
                            }
                        };
                        dot.setPreferredSize(new Dimension(16, 24));
                        dot.setOpaque(false);
                        logItem.add(dot, BorderLayout.WEST);
                        
                        JPanel textPane = new JPanel(new GridBagLayout());
                        textPane.setOpaque(false);
                        GridBagConstraints gbcLog = new GridBagConstraints();
                        gbcLog.gridx = 0;
                        gbcLog.fill = GridBagConstraints.HORIZONTAL;
                        gbcLog.weightx = 1.0;
                        
                        String userStr = log.getUsername() != null ? log.getUsername() : "System";
                        String timeStr = log.getCreatedAt().format(formatter);
                        
                        JLabel lblLogHeader = new JLabel(userStr + "  •  " + timeStr);
                        lblLogHeader.setFont(new Font("Segoe UI", Font.BOLD, 12));
                        lblLogHeader.setForeground(new Color(156, 163, 175));
                        
                        gbcLog.gridy = 0;
                        gbcLog.insets = new Insets(0, 0, 2, 0);
                        textPane.add(lblLogHeader, gbcLog);
                        
                        JLabel lblLogDetails = new JLabel(log.getDetails());
                        lblLogDetails.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                        lblLogDetails.setForeground(UIManager.getColor("Label.foreground"));
                        
                        gbcLog.gridy = 1;
                        gbcLog.insets = new Insets(0, 0, 0, 0);
                        textPane.add(lblLogDetails, gbcLog);
                        
                        logItem.add(textPane, BorderLayout.CENTER);
                        
                        if (i < maxLogs - 1) {
                            logItem.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(156, 163, 175, 50)),
                                BorderFactory.createEmptyBorder(8, 5, 8, 5)
                            ));
                        }
                        
                        pnlActivityFeed.add(logItem);
                    }
                    
                    pnlActivityFeed.revalidate();
                    pnlActivityFeed.repaint();
                    
                    // Repaint custom donut chart
                    repaint();

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }
}
