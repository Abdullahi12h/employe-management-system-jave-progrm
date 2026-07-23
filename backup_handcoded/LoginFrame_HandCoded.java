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
import java.awt.geom.RoundRectangle2D;

public class LoginFrame extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JLabel lblMessage;
    private UserDAO userDAO;
    private ActivityLogDAO logDAO;

    public LoginFrame() {
        userDAO = new UserDAO();
        logDAO = new ActivityLogDAO();

        setTitle("EMS - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);
        setResizable(false);

        initComponents();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createLineBorder(UIManager.getColor("Component.borderColor"), 1));

        // 1. Left Panel (Logo / Decorative Gradient)
        JPanel leftPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Premium deep purple to indigo gradient
                GradientPaint gp = new GradientPaint(0, 0, new Color(15, 23, 42), getWidth(), getHeight(), new Color(67, 56, 202));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());

                // Glowing background circles
                g2d.setColor(new Color(99, 102, 241, 40));
                g2d.fillOval(-100, -100, 350, 350);
                g2d.setColor(new Color(236, 72, 153, 30));
                g2d.fillOval(getWidth() - 180, getHeight() - 250, 300, 300);

                // Tech grid dots
                g2d.setColor(new Color(255, 255, 255, 15));
                for (int i = 0; i < 8; i++) {
                    for (int j = 0; j < 8; j++) {
                        g2d.fillOval(40 + i * 35, 120 + j * 35, 3, 3);
                    }
                }
            }
        };
        leftPanel.setPreferredSize(new Dimension(350, 500));
        leftPanel.setLayout(new GridBagLayout());

        JLabel lblLogoText = new JLabel("Enterprise Inc.");
        lblLogoText.setFont(new Font("Inter", Font.BOLD, 32));
        lblLogoText.setForeground(Color.WHITE);

        JLabel lblSystemText = new JLabel("WORKFORCE PORTAL");
        lblSystemText.setFont(new Font("Inter", Font.BOLD, 12));
        lblSystemText.setForeground(new Color(165, 180, 252)); // Modern light indigo

        GridBagConstraints gbcLeft = new GridBagConstraints();
        gbcLeft.gridx = 0;
        gbcLeft.gridy = 0;
        gbcLeft.anchor = GridBagConstraints.WEST;
        gbcLeft.insets = new Insets(0, 40, 5, 40);
        leftPanel.add(lblLogoText, gbcLeft);

        gbcLeft.gridy = 1;
        leftPanel.add(lblSystemText, gbcLeft);

        // 2. Right Panel (Form inputs)
        JPanel rightPanel = new JPanel();
        rightPanel.setBackground(UIManager.getColor("Panel.background"));
        rightPanel.setLayout(new GridBagLayout());
        
        // Close Button
        JButton btnClose = new JButton("×");
        btnClose.setFont(new Font("Segoe UI", Font.BOLD, 22));
        btnClose.setBorderPainted(false);
        btnClose.setContentAreaFilled(false);
        btnClose.setFocusPainted(false);
        btnClose.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnClose.addActionListener(e -> System.exit(0));

        JLabel lblWelcome = new JLabel("Welcome Back");
        lblWelcome.setFont(new Font("Inter", Font.BOLD, 28));
        
        JLabel lblSignIn = new JLabel("Sign in to your account to continue");
        lblSignIn.setFont(new Font("Inter", Font.PLAIN, 13));
        lblSignIn.setForeground(UIManager.getColor("Label.disabledForeground"));

        txtUsername = new JTextField(20);
        txtUsername.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Username");
        txtUsername.putClientProperty(FlatClientProperties.STYLE, "arc: 12; showClearButton: true; outlineWidth: 1;");
        java.net.URL userIconUrl = getClass().getResource("/icons/user.png");
        if (userIconUrl != null) {
            txtUsername.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, new ImageIcon(userIconUrl));
        }
        txtUsername.setFont(new Font("Inter", Font.PLAIN, 14));

        txtPassword = new JPasswordField(20);
        txtPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Password");
        txtPassword.putClientProperty(FlatClientProperties.STYLE, "arc: 12; showRevealButton: true; outlineWidth: 1;");
        txtPassword.setFont(new Font("Inter", Font.PLAIN, 14));

        btnLogin = new JButton("Sign In");
        btnLogin.setFont(new Font("Inter", Font.BOLD, 14));
        btnLogin.putClientProperty(FlatClientProperties.STYLE, "background: #4338ca; foreground: #ffffff; arc: 12; hoverBackground: #3730a3; pressedBackground: #312e81;");
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));

        lblMessage = new JLabel("");
        lblMessage.setFont(new Font("Inter", Font.PLAIN, 12));
        lblMessage.setForeground(Color.RED);

        JButton btnForgot = new JButton("Forgot Password?");
        btnForgot.setFont(new Font("Inter", Font.PLAIN, 12));
        btnForgot.setBorderPainted(false);
        btnForgot.setContentAreaFilled(false);
        btnForgot.setFocusPainted(false);
        btnForgot.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnForgot.setForeground(new Color(99, 102, 241));
        btnForgot.addActionListener(e -> JOptionPane.showMessageDialog(this, 
            "Please contact the HR Administrator to reset your password.", 
            "Forgot Password", JOptionPane.INFORMATION_MESSAGE));

        // Layout elements in right panel
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 30, 8, 30);

        // Top right close button
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.NORTHEAST;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(10, 10, 0, 10);
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topBar.setOpaque(false);
        topBar.add(btnClose);
        
        // Assemble Main Layout
        mainPanel.add(leftPanel, BorderLayout.WEST);
        
        JPanel formContainer = new JPanel(new GridBagLayout());
        formContainer.setOpaque(false);
        
        GridBagConstraints gbcForm = new GridBagConstraints();
        gbcForm.gridx = 0;
        gbcForm.gridy = 0;
        gbcForm.anchor = GridBagConstraints.WEST;
        gbcForm.insets = new Insets(10, 40, 5, 40);
        formContainer.add(lblWelcome, gbcForm);

        gbcForm.gridy = 1;
        gbcForm.insets = new Insets(0, 40, 25, 40);
        formContainer.add(lblSignIn, gbcForm);

        gbcForm.gridy = 2;
        gbcForm.fill = GridBagConstraints.HORIZONTAL;
        gbcForm.insets = new Insets(5, 40, 10, 40);
        formContainer.add(txtUsername, gbcForm);

        gbcForm.gridy = 3;
        formContainer.add(txtPassword, gbcForm);

        gbcForm.gridy = 4;
        formContainer.add(lblMessage, gbcForm);

        gbcForm.gridy = 5;
        gbcForm.insets = new Insets(15, 40, 10, 40);
        formContainer.add(btnLogin, gbcForm);

        gbcForm.gridy = 6;
        gbcForm.anchor = GridBagConstraints.CENTER;
        gbcForm.fill = GridBagConstraints.NONE;
        gbcForm.insets = new Insets(5, 40, 10, 40);
        formContainer.add(btnForgot, gbcForm);

        JPanel rightWrapper = new JPanel(new BorderLayout());
        rightWrapper.add(topBar, BorderLayout.NORTH);
        rightWrapper.add(formContainer, BorderLayout.CENTER);
        
        mainPanel.add(rightWrapper, BorderLayout.CENTER);
        add(mainPanel);

        // Action Listeners
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performLogin();
            }
        });

        // Enter key listeners
        txtUsername.addActionListener(e -> txtPassword.requestFocusInWindow());
        txtPassword.addActionListener(e -> performLogin());
    }

    private void performLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            lblMessage.setText("Please enter both username and password.");
            return;
        }

        btnLogin.setEnabled(false);
        lblMessage.setText("Authenticating...");

        // Authenticate in a SwingWorker background thread to prevent UI freezing
        SwingWorker<User, Void> worker = new SwingWorker<User, Void>() {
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
                        
                        // Log activity
                        logDAO.log(user.getId(), "USER_LOGIN", "User logged in successfully: " + username, "127.0.0.1");

                        // Open dashboard
                        MainFrame mainFrame = new MainFrame();
                        mainFrame.setVisible(true);
                        
                        // Close login
                        dispose();
                    } else {
                        lblMessage.setText("Invalid username or password.");
                        btnLogin.setEnabled(true);
                    }
                } catch (Exception ex) {
                    lblMessage.setText("Connection error. Is MySQL database running?");
                    btnLogin.setEnabled(true);
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }
}
