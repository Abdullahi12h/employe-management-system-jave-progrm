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

public class MainFrame extends JFrame {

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

    public MainFrame() {
        currentUser = EmployeeManagementSystem.getCurrentUser();
        notificationDAO = new NotificationDAO();
        attendanceDAO = new AttendanceDAO();
        logDAO = new ActivityLogDAO();

        setTitle("Employee Management System - Enterprise Inc.");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1000, 700));

        initComponents();
        updateClockInOutStatus();
        updateNotificationCount();
    }

    private void initComponents() {
        JPanel container = new JPanel(new BorderLayout());

        // 1. Sidebar Panel
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(240, 800));
        sidebar.putClientProperty(FlatClientProperties.STYLE, "background: #001f3f"); // Navy Blue background
        sidebar.setLayout(new BorderLayout());

        // Sidebar Top (Logo)
        JPanel sidebarHeader = new JPanel(new GridBagLayout());
        sidebarHeader.setOpaque(false);
        sidebarHeader.setBorder(BorderFactory.createEmptyBorder(25, 20, 25, 20));
        
        JLabel lblTitle = new JLabel("Enterprise System");
        lblTitle.setFont(new Font("Inter", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        
        JLabel lblUserRole = new JLabel(currentUser.getRoleName() != null ? currentUser.getRoleName() : "USER");
        lblUserRole.setFont(new Font("Inter", Font.PLAIN, 11));
        lblUserRole.setForeground(new Color(170, 190, 220));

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

        cardPanel.add(dashboardPanel, "DASHBOARD");
        cardPanel.add(employeePanel, "EMPLOYEES");
        cardPanel.add(deptPosPanel, "DEPT_POS");
        cardPanel.add(attendancePanel, "ATTENDANCE");
        cardPanel.add(leavePanel, "LEAVES");
        cardPanel.add(payrollPanel, "PAYROLL");
        cardPanel.add(adminPanel, "ADMIN");

        // Add Menu Items with check permissions
        addMenuItem(menuContainer, "Dashboard", "DASHBOARD", true);
        addMenuItem(menuContainer, "Employees", "EMPLOYEES", EmployeeManagementSystem.hasPermission("VIEW_EMPLOYEES"));
        addMenuItem(menuContainer, "Departments & Positions", "DEPT_POS", EmployeeManagementSystem.hasPermission("MANAGE_DEPARTMENTS"));
        addMenuItem(menuContainer, "Attendance Logs", "ATTENDANCE", EmployeeManagementSystem.hasPermission("MANAGE_ATTENDANCE") || currentUser.getEmployeeId() != null);
        addMenuItem(menuContainer, "Leave Requests", "LEAVES", EmployeeManagementSystem.hasPermission("APPROVE_LEAVES") || EmployeeManagementSystem.hasPermission("MANAGE_LEAVES"));
        addMenuItem(menuContainer, "Payroll Processing", "PAYROLL", EmployeeManagementSystem.hasPermission("VIEW_PAYROLL") || EmployeeManagementSystem.hasPermission("MANAGE_PAYROLL") || currentUser.getEmployeeId() != null);
        addMenuItem(menuContainer, "Admin Panel", "ADMIN", EmployeeManagementSystem.hasPermission("MANAGE_USERS") || EmployeeManagementSystem.hasPermission("VIEW_SYSTEM_SETTINGS"));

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
        btnThemeToggle.setFont(new Font("Inter", Font.PLAIN, 12));
        btnThemeToggle.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnThemeToggle.addActionListener(e -> toggleTheme());
        btnThemeToggle.putClientProperty(FlatClientProperties.STYLE, "background: #112a45; foreground: #ffffff; arc: 5; borderWidth: 0");

        JButton btnLogout = new JButton("Sign Out");
        btnLogout.setFont(new Font("Inter", Font.BOLD, 12));
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.putClientProperty(FlatClientProperties.STYLE, "background: #c0392b; foreground: #ffffff; arc: 5; borderWidth: 0");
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
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UIManager.getColor("Component.borderColor")));
        topBar.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));

        lblPageTitle = new JLabel("Dashboard");
        lblPageTitle.setFont(new Font("Inter", Font.BOLD, 22));

        // Right side of topBar (Clock in/out & notifications & user info)
        JPanel rightTop = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        rightTop.setOpaque(false);

        if (currentUser.getEmployeeId() != null) {
            lblClockStatus = new JLabel("Not Clocked In");
            lblClockStatus.setFont(new Font("Inter", Font.PLAIN, 12));
            lblClockStatus.setForeground(Color.GRAY);
            rightTop.add(lblClockStatus);

            btnClockInOut = new JButton("Clock In");
            btnClockInOut.setFont(new Font("Inter", Font.BOLD, 12));
            btnClockInOut.putClientProperty(FlatClientProperties.STYLE, "background: #27ae60; foreground: #ffffff; arc: 5; borderWidth: 0");
            btnClockInOut.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnClockInOut.addActionListener(e -> performClockInOut());
            rightTop.add(btnClockInOut);
        }

        btnNotifications = new JButton("Notifications (0)");
        btnNotifications.setFont(new Font("Inter", Font.PLAIN, 12));
        btnNotifications.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnNotifications.addActionListener(e -> showNotifications());
        rightTop.add(btnNotifications);

        JLabel lblUserInfo = new JLabel(currentUser.getEmployeeName() != null ? currentUser.getEmployeeName() : currentUser.getUsername());
        lblUserInfo.setFont(new Font("Inter", Font.BOLD, 13));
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
        add(container);
    }

    private void addMenuItem(JPanel menuContainer, String label, String cardName, boolean visible) {
        if (!visible) return;

        JButton btn = new JButton(label);
        btn.setFont(new Font("Inter", Font.PLAIN, 14));
        btn.setForeground(new Color(220, 230, 245));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("JButton.buttonType", "toolBarButton");
        btn.setMaximumSize(new Dimension(210, 40));
        btn.setPreferredSize(new Dimension(210, 40));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);

        btn.addActionListener(e -> {
            cardLayout.show(cardPanel, cardName);
            lblPageTitle.setText(label);
            
            // Re-render data if moving into modules
            Component currentPanel = getPanelByCardName(cardName);
            if (currentPanel instanceof ModulePanel) {
                ((ModulePanel) currentPanel).refreshData();
            }
        });

        menuContainer.add(btn);
        menuContainer.add(Box.createRigidArea(new Dimension(0, 5)));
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
            } else {
                UIManager.setLookAndFeel(new FlatDarkLaf());
                btnThemeToggle.setText("Light Mode");
            }
            FlatLaf.updateUI();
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
                        btnClockInOut.putClientProperty(FlatClientProperties.STYLE, "background: #27ae60; foreground: #ffffff; arc: 5; borderWidth: 0");
                    } else if (att.getCheckOut() != null) {
                        lblClockStatus.setText("Clocked Out at " + att.getCheckOut().format(DateTimeFormatter.ofPattern("hh:mm a")));
                        lblClockStatus.setForeground(Color.RED);
                        btnClockInOut.setEnabled(false);
                        btnClockInOut.setText("Done for Day");
                    } else {
                        lblClockStatus.setText("Clocked In at " + att.getCheckIn().format(DateTimeFormatter.ofPattern("hh:mm a")));
                        lblClockStatus.setForeground(new Color(39, 174, 96));
                        btnClockInOut.setText("Clock Out");
                        btnClockInOut.putClientProperty(FlatClientProperties.STYLE, "background: #e67e22; foreground: #ffffff; arc: 5; borderWidth: 0");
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
                        btnNotifications.putClientProperty(FlatClientProperties.STYLE, "background: #f1c40f; foreground: #000000; arc: 5; borderWidth: 0");
                    } else {
                        btnNotifications.putClientProperty(FlatClientProperties.STYLE, "");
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
}
