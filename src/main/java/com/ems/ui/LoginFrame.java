package com.ems.ui;

import com.ems.EmployeeManagementSystem;
import com.ems.dao.ActivityLogDAO;
import com.ems.dao.UserDAO;
import com.ems.model.User;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;

public class LoginFrame extends javax.swing.JFrame {

    private UserDAO userDAO;
    private ActivityLogDAO logDAO;

    public LoginFrame() {
        userDAO = new UserDAO();
        logDAO = new ActivityLogDAO();
        initComponents();
        
        // Custom UI layout reconstruction for premium runtime design
        reconstructLayout();
        
        setLocationRelativeTo(null);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitle = new javax.swing.JLabel();
        lblUsername = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        lblPassword = new javax.swing.JLabel();
        txtPassword = new javax.swing.JPasswordField();
        lblRole = new javax.swing.JLabel();
        cbRole = new javax.swing.JComboBox<>();
        btnLogin = new javax.swing.JButton();
        lblMessage = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("EMS - Login");
        getContentPane().setLayout(null);

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTitle.setText("System Login");
        getContentPane().add(lblTitle);
        lblTitle.setBounds(320, 50, 160, 40);

        lblUsername.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblUsername.setText("Username:");
        getContentPane().add(lblUsername);
        lblUsername.setBounds(240, 130, 100, 30);
        getContentPane().add(txtUsername);
        txtUsername.setBounds(350, 130, 220, 30);

        lblPassword.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblPassword.setText("Password:");
        getContentPane().add(lblPassword);
        lblPassword.setBounds(240, 180, 100, 30);
        getContentPane().add(txtPassword);
        txtPassword.setBounds(350, 180, 220, 30);

        lblRole.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblRole.setText("Login As:");
        getContentPane().add(lblRole);
        lblRole.setBounds(240, 230, 100, 30);

        cbRole.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Admin", "Manager", "Employee" }));
        getContentPane().add(cbRole);
        cbRole.setBounds(350, 230, 220, 30);

        btnLogin.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnLogin.setText("Login");
        btnLogin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLoginActionPerformed(evt);
            }
        });
        getContentPane().add(btnLogin);
        btnLogin.setBounds(390, 320, 120, 40);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoginActionPerformed
        performLogin();
    }//GEN-LAST:event_btnLoginActionPerformed

    private void reconstructLayout() {
        // Set standard preferred size and properties
        setPreferredSize(new java.awt.Dimension(800, 500));
        setResizable(false);

        // Remove all components from absolute layout
        getContentPane().removeAll();
        getContentPane().setLayout(new BorderLayout());

        // Create Left Panel - Gradient and Branding
        JPanel leftPanel = new GradientWelcomePanel();
        leftPanel.setPreferredSize(new Dimension(340, 500));
        
        // Left Panel Layout
        GridBagConstraints gbcLeft = new GridBagConstraints();
        gbcLeft.gridx = 0;
        gbcLeft.fill = GridBagConstraints.HORIZONTAL;
        gbcLeft.anchor = GridBagConstraints.CENTER;

        // Logo
        VectorLogo logo = new VectorLogo();
        gbcLeft.gridy = 0;
        gbcLeft.insets = new Insets(50, 20, 15, 20);
        leftPanel.add(logo, gbcLeft);

        // App Title
        JLabel lblAppTitle = new JLabel("EMS");
        lblAppTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblAppTitle.setForeground(Color.WHITE);
        lblAppTitle.setHorizontalAlignment(SwingConstants.CENTER);
        gbcLeft.gridy = 1;
        gbcLeft.insets = new Insets(5, 20, 5, 20);
        leftPanel.add(lblAppTitle, gbcLeft);

        // App Subtitle
        JLabel lblAppSubtitle = new JLabel("Employee Management System");
        lblAppSubtitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblAppSubtitle.setForeground(new Color(224, 231, 255)); // Indigo 100
        lblAppSubtitle.setHorizontalAlignment(SwingConstants.CENTER);
        gbcLeft.gridy = 2;
        gbcLeft.insets = new Insets(0, 20, 10, 20);
        leftPanel.add(lblAppSubtitle, gbcLeft);

        // Tagline
        JLabel lblTagline = new JLabel("Workforce & Talent Management Simplified");
        lblTagline.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTagline.setForeground(new Color(165, 180, 252)); // Indigo 300
        lblTagline.setHorizontalAlignment(SwingConstants.CENTER);
        gbcLeft.gridy = 3;
        gbcLeft.insets = new Insets(0, 20, 40, 20);
        leftPanel.add(lblTagline, gbcLeft);

        // Pusher to push footer down
        gbcLeft.gridy = 4;
        gbcLeft.weighty = 1.0;
        leftPanel.add(new JLabel(), gbcLeft);

        // Footer
        JLabel lblFooter = new JLabel("© 2026 EMS Corp. All rights reserved.");
        lblFooter.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblFooter.setForeground(new Color(129, 140, 248, 180)); // Light translucent indigo
        lblFooter.setHorizontalAlignment(SwingConstants.CENTER);
        gbcLeft.gridy = 5;
        gbcLeft.weighty = 0.0;
        gbcLeft.insets = new Insets(10, 20, 20, 20);
        leftPanel.add(lblFooter, gbcLeft);
        
        // Right Panel - Login Form Panel
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        
        // Style existing components (re-use components created by NetBeans)
        lblTitle.setText("Welcome Back");
        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 26));
        
        JLabel lblSub = new JLabel("Please sign in to your account");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSub.setForeground(new Color(156, 163, 175)); // Slate 400

        lblUsername.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblUsername.setForeground(new Color(209, 213, 219)); // Slate 300

        txtUsername.setFont(new java.awt.Font("Segoe UI", 0, 14));
        txtUsername.setPreferredSize(new Dimension(280, 38));
        txtUsername.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter your username");
        txtUsername.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, new VectorIcon("user", new Color(156, 163, 175)));
        txtUsername.putClientProperty(FlatClientProperties.STYLE, "arc: 10; showClearButton: true;");

        lblPassword.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblPassword.setForeground(new Color(209, 213, 219));

        txtPassword.setFont(new java.awt.Font("Segoe UI", 0, 14));
        txtPassword.setPreferredSize(new Dimension(280, 38));
        txtPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter your password");
        txtPassword.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true; arc: 10;");
        txtPassword.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, new VectorIcon("lock", new Color(156, 163, 175)));

        lblRole.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblRole.setForeground(new Color(209, 213, 219));

        cbRole.setFont(new java.awt.Font("Segoe UI", 0, 13));
        cbRole.setPreferredSize(new Dimension(280, 38));
        cbRole.putClientProperty(FlatClientProperties.STYLE, "arc: 10;");

        btnLogin.setText("Login");
        btnLogin.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnLogin.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnLogin.setPreferredSize(new Dimension(280, 40));
        btnLogin.putClientProperty(FlatClientProperties.STYLE, "background: #4f46e5; foreground: #ffffff; arc: 10; hoverBackground: #4338ca; pressedBackground: #3730a3;");

        // Action listeners: NetBeans registers them, but we add custom enter key support
        for (java.awt.event.ActionListener al : txtUsername.getActionListeners()) {
            txtUsername.removeActionListener(al);
        }
        for (java.awt.event.ActionListener al : txtPassword.getActionListeners()) {
            txtPassword.removeActionListener(al);
        }
        txtUsername.addActionListener(evt -> txtPassword.requestFocusInWindow());
        txtPassword.addActionListener(evt -> performLogin());

        // Layout elements in right panel using GridBagLayout
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        // Title
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 5, 0);
        rightPanel.add(lblTitle, gbc);

        // Subtitle
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 25, 0);
        rightPanel.add(lblSub, gbc);

        // Username Label
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 5, 0);
        rightPanel.add(lblUsername, gbc);

        // Username Input
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 15, 0);
        rightPanel.add(txtUsername, gbc);

        // Password Label
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 5, 0);
        rightPanel.add(lblPassword, gbc);

        // Password Input
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 15, 0);
        rightPanel.add(txtPassword, gbc);

        // Role Label
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 5, 0);
        rightPanel.add(lblRole, gbc);

        // Role Dropdown
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 25, 0);
        rightPanel.add(cbRole, gbc);

        // Login Button
        gbc.gridy = 8;
        gbc.insets = new Insets(0, 0, 15, 0);
        rightPanel.add(btnLogin, gbc);

        // Error message label
        lblMessage.setText("");
        lblMessage.setForeground(new java.awt.Color(239, 68, 68)); // Slate Red 500
        lblMessage.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        gbc.gridy = 9;
        gbc.insets = new Insets(0, 0, 0, 0);
        rightPanel.add(lblMessage, gbc);

        // Add both panels to frame
        getContentPane().add(leftPanel, BorderLayout.WEST);
        getContentPane().add(rightPanel, BorderLayout.CENTER);

        pack();
    }

    private void performLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            lblMessage.setForeground(new java.awt.Color(239, 68, 68));
            lblMessage.setText("Please enter both username and password.");
            return;
        }

        btnLogin.setEnabled(false);
        lblMessage.setForeground(new java.awt.Color(34, 197, 94)); // Clean success green
        lblMessage.setText("Authenticating...");

        javax.swing.SwingWorker<User, Void> worker = new javax.swing.SwingWorker<User, Void>() {
            @Override
            protected User doInBackground() throws Exception {
                return userDAO.authenticate(username, password);
            }

            @Override
            protected void done() {
                try {
                    User user = get();
                    if (user != null) {
                        EmployeeManagementSystem.setCurrentUser(user);
                        EmployeeManagementSystem.setCurrentPermissions(userDAO.getPermissionsForUser(user.getId()));
                        logDAO.log(user.getId(), "USER_LOGIN", "User logged in: " + username, "127.0.0.1");

                        MainFrame mainFrame = new MainFrame();
                        mainFrame.setVisible(true);
                        dispose();
                    } else {
                        lblMessage.setForeground(new java.awt.Color(239, 68, 68));
                        lblMessage.setText("Invalid username or password.");
                        btnLogin.setEnabled(true);
                    }
                } catch (Exception ex) {
                    lblMessage.setForeground(new java.awt.Color(239, 68, 68));
                    lblMessage.setText("Connection error. Is MySQL running?");
                    btnLogin.setEnabled(true);
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new LoginFrame().setVisible(true);
            }
        });
    }

    // Custom panel for Gradient background and branding
    private static class GradientWelcomePanel extends JPanel {
        public GradientWelcomePanel() {
            setLayout(new GridBagLayout());
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Modern slate deep blue gradient
            GradientPaint gp = new GradientPaint(
                    0, 0, new Color(20, 24, 46),
                    w, h, new Color(42, 54, 107)
            );
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, w, h);

            // Draw glowing translucent circles (glassmorphism/layer effect)
            g2d.setColor(new Color(255, 255, 255, 6)); // White overlay glow
            g2d.fillOval(-100, -100, w + 100, w + 100);
            
            g2d.setColor(new Color(99, 102, 241, 15)); // Indigo Glow
            g2d.fillOval(w - 150, h - 200, 300, 300);

            // Draw premium concentric geometric rings
            g2d.setColor(new Color(255, 255, 255, 12));
            g2d.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1.0f, new float[]{4.0f, 4.0f}, 0.0f));
            g2d.drawOval(-50, -50, 200, 200);
            g2d.drawOval(-50, -50, 300, 300);
            g2d.drawOval(-50, -50, 400, 400);

            g2d.setColor(new Color(99, 102, 241, 20));
            g2d.drawOval(w - 100, h - 100, 200, 200);
            g2d.drawOval(w - 150, h - 150, 300, 300);

            super.paintComponent(g);
            g2d.dispose();
        }
    }

    // Custom Component to draw vector overlapping circles logo
    private static class VectorLogo extends JComponent {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int cx = w / 2;
            int cy = h / 2;
            int r = Math.min(w, h) / 3;

            g2d.setColor(new Color(99, 102, 241, 180));
            g2d.fillOval(cx - r - 5, cy - r, r * 2, r * 2);

            g2d.setColor(new Color(20, 184, 166, 180));
            g2d.fillOval(cx - 5, cy - r, r * 2, r * 2);

            Area area1 = new Area(new Ellipse2D.Double(cx - r - 5, cy - r, r * 2, r * 2));
            Area area2 = new Area(new Ellipse2D.Double(cx - 5, cy - r, r * 2, r * 2));
            area1.intersect(area2);
            g2d.setColor(new Color(255, 255, 255, 220));
            g2d.fill(area1);

            g2d.dispose();
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(80, 80);
        }
    }

    // Vector Icon Renderer for text field prefixes
    private static class VectorIcon implements Icon {
        private final String type;
        private final Color color;

        public VectorIcon(String type, Color color) {
            this.type = type;
            this.color = color;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(color);
            g2d.translate(x, y);

            if ("user".equals(type)) {
                g2d.fillOval(5, 2, 6, 6);
                g2d.setStroke(new BasicStroke(1.8f));
                g2d.drawArc(2, 9, 12, 10, 0, 180);
            } else if ("lock".equals(type)) {
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.drawRoundRect(3, 7, 10, 7, 2, 2);
                g2d.drawArc(5, 3, 6, 8, 0, 180);
            }
            g2d.dispose();
        }

        @Override
        public int getIconWidth() {
            return 16;
        }

        @Override
        public int getIconHeight() {
            return 16;
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblMessage;
    private javax.swing.JButton btnLogin;
    private javax.swing.JComboBox<String> cbRole;
    private javax.swing.JLabel lblPassword;
    private javax.swing.JLabel lblRole;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblUsername;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}
