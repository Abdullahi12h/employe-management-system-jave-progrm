package com.ems.ui;

import com.ems.EmployeeManagementSystem;
import com.ems.dao.ActivityLogDAO;
import com.ems.dao.AttendanceDAO;
import com.ems.dao.NotificationDAO;
import com.ems.model.Attendance;
import com.ems.model.User;
import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.extras.FlatAnimatedLafChange;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class MainFrame extends javax.swing.JFrame {

    private CardLayout cardLayout;
    private JPanel cardPanel;
    private JLabel lblPageTitle;
    private JButton btnThemeToggle;
    private JButton btnClockInOut;
    private JLabel lblClockStatus;
    private JButton btnNotifications;
    private NotificationDAO notificationDAO;
    private AttendanceDAO attendanceDAO;
    private ActivityLogDAO logDAO;
    private User currentUser;

    // Redesign properties
    private String activeCardName = "DASHBOARD";
    private java.util.List<JButton> menuButtons = new java.util.ArrayList<>();

    public MainFrame() {
        currentUser = EmployeeManagementSystem.getCurrentUser();
        notificationDAO = new NotificationDAO();
        attendanceDAO = new AttendanceDAO();
        logDAO = new ActivityLogDAO();

        initComponents();
        
        // Build our beautiful MainFrame sidebar, header and layouts programmatically
        buildBeautifulMainFrame();
        
        updateClockInOutStatus();
        updateNotificationCount();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Employee Management System - Main");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 800, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 600, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void buildBeautifulMainFrame() {
        // Set properties
        setTitle("Employee Management System - Enterprise Inc.");
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1000, 700));

        // Reset content pane and set BorderLayout
        getContentPane().removeAll();
        JPanel container = new JPanel(new BorderLayout());

        // 1. Sidebar Panel (Styled with custom gradient)
        JPanel sidebar = new GradientSidebarPanel();
        sidebar.setLayout(new BorderLayout());

        // Sidebar Top (Logo)
        JPanel sidebarHeader = new JPanel(new GridBagLayout());
        sidebarHeader.setOpaque(false);
        sidebarHeader.setBorder(BorderFactory.createEmptyBorder(30, 20, 30, 20));
        
        JLabel lblTitle = new JLabel("Enterprise System");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        
        JLabel lblUserRole = new JLabel(currentUser.getRoleName() != null ? currentUser.getRoleName().toUpperCase() : "USER");
        lblUserRole.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblUserRole.setForeground(new Color(129, 140, 248)); // Light indigo color

        GridBagConstraints gbcHeader = new GridBagConstraints();
        gbcHeader.gridx = 0;
        gbcHeader.gridy = 0;
        gbcHeader.anchor = GridBagConstraints.WEST;
        sidebarHeader.add(lblTitle, gbcHeader);
        gbcHeader.gridy = 1;
        gbcHeader.insets = new Insets(4, 0, 0, 0);
        sidebarHeader.add(lblUserRole, gbcHeader);

        sidebar.add(sidebarHeader, BorderLayout.NORTH);

        // Sidebar Menu Buttons
        JPanel menuContainer = new JPanel();
        menuContainer.setOpaque(false);
        menuContainer.setLayout(new BoxLayout(menuContainer, BoxLayout.Y_AXIS));
        menuContainer.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        // Create Navigation panels
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        // Initialize modules
        DashboardPanel dashboardPanel = new DashboardPanel();
        EmployeePanel employeePanel = new EmployeePanel();
        DeptPosPanel deptPosPanel = new DeptPosPanel();
        AttendancePanel attendancePanel = new AttendancePanel();
        LeavePanel leavePanel = new LeavePanel();
        PayrollPanel payrollPanel = new PayrollPanel();
        AdminPanel adminPanel = new AdminPanel();
        TaskPanel taskPanel = new TaskPanel();
        MyTasksPanel myTasksPanel = new MyTasksPanel();

        cardPanel.add(dashboardPanel, "DASHBOARD");
        cardPanel.add(employeePanel, "EMPLOYEES");
        cardPanel.add(deptPosPanel, "DEPT_POS");
        cardPanel.add(attendancePanel, "ATTENDANCE");
        cardPanel.add(leavePanel, "LEAVES");
        cardPanel.add(payrollPanel, "PAYROLL");
        cardPanel.add(adminPanel, "ADMIN");
        cardPanel.add(taskPanel, "TASKS");
        cardPanel.add(myTasksPanel, "MY_TASKS");

        // Reset tracking lists
        menuButtons.clear();

        // Task management permissions
        boolean canManageTasks = EmployeeManagementSystem.hasPermission("MANAGE_EMPLOYEES")
                || EmployeeManagementSystem.hasPermission("APPROVE_LEAVES")
                || EmployeeManagementSystem.hasPermission("MANAGE_DEPARTMENTS");
        boolean hasEmployeeProfile = currentUser.getEmployeeId() != null;

        // Add Menu Items with check permissions
        addMenuItem(menuContainer, "Dashboard", "DASHBOARD", true);
        addMenuItem(menuContainer, "Employees", "EMPLOYEES", EmployeeManagementSystem.hasPermission("VIEW_EMPLOYEES"));
        addMenuItem(menuContainer, "Departments & Positions", "DEPT_POS", EmployeeManagementSystem.hasPermission("MANAGE_DEPARTMENTS"));
        addMenuItem(menuContainer, "Attendance Logs", "ATTENDANCE", EmployeeManagementSystem.hasPermission("MANAGE_ATTENDANCE") || hasEmployeeProfile);
        addMenuItem(menuContainer, "Leave Requests", "LEAVES", EmployeeManagementSystem.hasPermission("APPROVE_LEAVES") || EmployeeManagementSystem.hasPermission("MANAGE_LEAVES"));
        addMenuItem(menuContainer, "Payroll Processing", "PAYROLL", EmployeeManagementSystem.hasPermission("VIEW_PAYROLL") || EmployeeManagementSystem.hasPermission("MANAGE_PAYROLL") || hasEmployeeProfile);
        addMenuItem(menuContainer, "Task Management", "TASKS", canManageTasks);
        addMenuItem(menuContainer, "My Tasks", "MY_TASKS", hasEmployeeProfile);
        addMenuItem(menuContainer, "Admin Panel", "ADMIN", EmployeeManagementSystem.hasPermission("MANAGE_USERS") || EmployeeManagementSystem.hasPermission("VIEW_SYSTEM_SETTINGS"));

        // Initialize menu highlighting
        updateMenuStyles();

        sidebar.add(new JScrollPane(menuContainer) {
            {
                setOpaque(false);
                getViewport().setOpaque(false);
                setBorder(null);
                setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            }
        }, BorderLayout.CENTER);

        // Sidebar Footer (Theme toggle & Logout)
        JPanel sidebarFooter = new JPanel(new GridBagLayout());
        sidebarFooter.setOpaque(false);
        sidebarFooter.setBorder(BorderFactory.createEmptyBorder(15, 15, 20, 15));

        btnThemeToggle = new JButton("Light Mode");
        btnThemeToggle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnThemeToggle.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnThemeToggle.addActionListener(e -> toggleTheme());
        btnThemeToggle.putClientProperty(FlatClientProperties.STYLE, "background: #1e293b; foreground: #ffffff; arc: 10; borderWidth: 0;");

        JButton btnLogout = new JButton("Sign Out");
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.putClientProperty(FlatClientProperties.STYLE, "background: #ef4444; foreground: #ffffff; arc: 10; borderWidth: 0;");
        btnLogout.addActionListener(e -> performLogout());

        GridBagConstraints gbcFooter = new GridBagConstraints();
        gbcFooter.gridx = 0;
        gbcFooter.gridy = 0;
        gbcFooter.fill = GridBagConstraints.HORIZONTAL;
        gbcFooter.weightx = 1.0;
        gbcFooter.insets = new Insets(5, 0, 10, 0);
        sidebarFooter.add(btnThemeToggle, gbcFooter);

        gbcFooter.gridy = 1;
        sidebarFooter.add(btnLogout, gbcFooter);

        sidebar.add(sidebarFooter, BorderLayout.SOUTH);

        // 2. Top Navigation Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setPreferredSize(new Dimension(960, 65));
        
        topBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, UIManager.getColor("Component.borderColor")),
            BorderFactory.createEmptyBorder(0, 20, 0, 20)
        ));

        lblPageTitle = new JLabel("Dashboard");
        lblPageTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));

        // Right side of topBar (Clock in/out & notifications & user info)
        JPanel rightTop = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 12));
        rightTop.setOpaque(false);

        if (currentUser.getEmployeeId() != null) {
            lblClockStatus = new JLabel("Not Clocked In");
            lblClockStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lblClockStatus.setForeground(Color.GRAY);
            rightTop.add(lblClockStatus);

            btnClockInOut = new JButton("Clock In");
            btnClockInOut.setFont(new Font("Segoe UI", Font.BOLD, 12));
            btnClockInOut.putClientProperty(FlatClientProperties.STYLE, "background: #10b981; foreground: #ffffff; arc: 8; borderWidth: 0;");
            btnClockInOut.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnClockInOut.addActionListener(e -> performClockInOut());
            rightTop.add(btnClockInOut);
        }

        btnNotifications = new JButton("Notifications (0)");
        btnNotifications.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnNotifications.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnNotifications.addActionListener(e -> showNotifications());
        btnNotifications.putClientProperty(FlatClientProperties.STYLE, "arc: 8;");
        rightTop.add(btnNotifications);

        JLabel lblUserInfo = new JLabel(currentUser.getEmployeeName() != null ? currentUser.getEmployeeName() : currentUser.getUsername());
        lblUserInfo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        rightTop.add(lblUserInfo);

        topBar.add(lblPageTitle, BorderLayout.WEST);
        topBar.add(rightTop, BorderLayout.EAST);

        // Assemble Container
        container.add(sidebar, BorderLayout.WEST);
        container.add(topBar, BorderLayout.NORTH);
        
        // Add content margins
        JPanel contentMargin = new JPanel(new BorderLayout());
        contentMargin.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        contentMargin.add(cardPanel, BorderLayout.CENTER);
        
        container.add(contentMargin, BorderLayout.CENTER);
        setContentPane(container);
        
        revalidate();
    }

    private void addMenuItem(JPanel menuContainer, String label, String cardName, boolean visible) {
        if (!visible) return;

        JButton btn = new JButton(label);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(210, 42));
        btn.setPreferredSize(new Dimension(210, 42));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.putClientProperty("cardName", cardName);

        btn.addActionListener(e -> {
            activeCardName = cardName;
            cardLayout.show(cardPanel, cardName);
            lblPageTitle.setText(label);
            updateMenuStyles();
            
            // Re-render data if moving into modules
            Component currentPanel = getPanelByCardName(cardName);
            if (currentPanel instanceof ModulePanel) {
                ((ModulePanel) currentPanel).refreshData();
            }
        });

        menuButtons.add(btn);
        menuContainer.add(btn);
        menuContainer.add(Box.createRigidArea(new Dimension(0, 5)));
    }

    private void updateMenuStyles() {
        for (JButton btn : menuButtons) {
            String card = (String) btn.getClientProperty("cardName");
            if (activeCardName.equals(card)) {
                btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
                btn.setForeground(Color.WHITE);
                btn.setBackground(new Color(79, 70, 229)); // Indigo 600
                btn.setOpaque(true);
                btn.setContentAreaFilled(true);
                btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 4, 0, 0, new Color(20, 184, 166)), // Cyan indicator strip
                    BorderFactory.createEmptyBorder(0, 12, 0, 12)
                ));
                btn.putClientProperty(FlatClientProperties.STYLE, "arc: 8;");
            } else {
                btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                btn.setForeground(new Color(156, 163, 175)); // Gray 400
                btn.setBackground(new Color(0, 0, 0, 0));
                btn.setOpaque(false);
                btn.setContentAreaFilled(false);
                btn.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
                btn.putClientProperty(FlatClientProperties.STYLE, "arc: 8;");
            }
        }
    }

    private Component getPanelByCardName(String cardName) {
        for (Component comp : cardPanel.getComponents()) {
            if (comp.isVisible()) {
                return comp;
            }
        }
        return null;
    }

    private void toggleTheme() {
        FlatAnimatedLafChange.showSnapshot();
        try {
            if (FlatLaf.isLafDark()) {
                UIManager.setLookAndFeel(new FlatLightLaf());
                btnThemeToggle.setText("Dark Mode");
                btnThemeToggle.putClientProperty(FlatClientProperties.STYLE, "background: #e2e8f0; foreground: #0f172a; arc: 10; borderWidth: 0;");
            } else {
                UIManager.setLookAndFeel(new FlatDarkLaf());
                btnThemeToggle.setText("Light Mode");
                btnThemeToggle.putClientProperty(FlatClientProperties.STYLE, "background: #1e293b; foreground: #ffffff; arc: 10; borderWidth: 0;");
            }
            FlatLaf.updateUI();
            updateMenuStyles(); // Refresh sidebar styling
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        FlatAnimatedLafChange.hideSnapshotWithAnimation();
    }

    private void updateClockInOutStatus() {
        if (currentUser.getEmployeeId() == null) return;
        
        SwingWorker<Attendance, Void> worker = new SwingWorker<Attendance, Void>() {
            @Override
            protected Attendance doInBackground() throws Exception {
                return attendanceDAO.getByEmployeeAndDate(currentUser.getEmployeeId(), LocalDate.now());
            }

            @Override
            protected void done() {
                try {
                    Attendance att = get();
                    if (att == null) {
                        lblClockStatus.setText("Not Clocked In");
                        lblClockStatus.setForeground(Color.GRAY);
                        btnClockInOut.setText("Clock In");
                        btnClockInOut.putClientProperty(FlatClientProperties.STYLE, "background: #10b981; foreground: #ffffff; arc: 8; borderWidth: 0;");
                    } else if (att.getCheckOut() != null) {
                        lblClockStatus.setText("Clocked Out at " + att.getCheckOut().format(DateTimeFormatter.ofPattern("hh:mm a")));
                        lblClockStatus.setForeground(new Color(239, 68, 68)); // Rose 500
                        btnClockInOut.setEnabled(false);
                        btnClockInOut.setText("Done for Day");
                        btnClockInOut.putClientProperty(FlatClientProperties.STYLE, "background: #374151; foreground: #9ca3af; arc: 8; borderWidth: 0;");
                    } else {
                        lblClockStatus.setText("Clocked In at " + att.getCheckIn().format(DateTimeFormatter.ofPattern("hh:mm a")));
                        lblClockStatus.setForeground(new Color(16, 185, 129)); // Emerald 500
                        btnClockInOut.setText("Clock Out");
                        btnClockInOut.putClientProperty(FlatClientProperties.STYLE, "background: #f59e0b; foreground: #ffffff; arc: 8; borderWidth: 0;");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void performClockInOut() {
        if (currentUser.getEmployeeId() == null) return;

        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                Attendance att = attendanceDAO.getByEmployeeAndDate(currentUser.getEmployeeId(), today);
                if (att == null) {
                    // Clock in
                    String status = "PRESENT";
                    if (now.isAfter(LocalTime.of(9, 15))) {
                        status = "LATE";
                    }
                    boolean success = attendanceDAO.clockIn(currentUser.getEmployeeId(), today, now, status);
                    if (success) {
                        logDAO.log(currentUser.getId(), "CLOCK_IN", "Employee clocked in. Status: " + status, "127.0.0.1");
                    }
                    return success;
                } else if (att.getCheckOut() == null) {
                    // Clock out
                    boolean success = attendanceDAO.clockOut(currentUser.getEmployeeId(), today, now);
                    if (success) {
                        logDAO.log(currentUser.getId(), "CLOCK_OUT", "Employee clocked out.", "127.0.0.1");
                    }
                    return success;
                }
                return false;
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        updateClockInOutStatus();
                        JOptionPane.showMessageDialog(MainFrame.this, "Attendance logged successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        
                        // Force refresh active dashboard chart
                        for (Component comp : cardPanel.getComponents()) {
                            if (comp instanceof DashboardPanel) {
                                ((DashboardPanel) comp).refreshData();
                            }
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    public void updateNotificationCount() {
        SwingWorker<Integer, Void> worker = new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() throws Exception {
                return notificationDAO.getUnreadCount(currentUser.getId());
            }

            @Override
            protected void done() {
                try {
                    int count = get();
                    btnNotifications.setText("Notifications (" + count + ")");
                    if (count > 0) {
                        btnNotifications.putClientProperty(FlatClientProperties.STYLE, "background: #f59e0b; foreground: #ffffff; arc: 8; borderWidth: 0;");
                    } else {
                        btnNotifications.putClientProperty(FlatClientProperties.STYLE, "arc: 8;");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void showNotifications() {
        NotificationListDialog dialog = new NotificationListDialog(this);
        dialog.setVisible(true);
    }

    private void performLogout() {
        int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to sign out?", "Confirm Sign Out", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            logDAO.log(currentUser.getId(), "USER_LOGOUT", "User logged out: " + currentUser.getUsername(), "127.0.0.1");
            EmployeeManagementSystem.setCurrentUser(null);
            EmployeeManagementSystem.setCurrentPermissions(null);
            
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
            dispose();
        }
    }

    // Custom JPanel for sidebar premium gradient painting
    private static class GradientSidebarPanel extends JPanel {
        public GradientSidebarPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(240, 800));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Slate 900 to Slate 800 deep dark gradient
            GradientPaint gp = new GradientPaint(
                    0, 0, new Color(15, 23, 42),
                    w, h, new Color(30, 41, 59)
            );
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, w, h);

            super.paintComponent(g);
            g2d.dispose();
        }
    }
}
