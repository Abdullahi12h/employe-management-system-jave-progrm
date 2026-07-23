package com.ems.ui;

import com.ems.dao.EmployeeDAO;
import com.ems.dao.UserDAO;
import com.ems.model.Employee;
import com.ems.model.User;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class UserDialog extends JDialog {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JTextField txtEmail;
    private JComboBox<Object> cbEmployee; // Employee object or "None"
    private JComboBox<String> cbRole;
    private JComboBox<String> cbStatus;
    
    private JButton btnSave;
    private JButton btnCancel;
    
    private UserDAO userDAO;
    private EmployeeDAO employeeDAO;
    private User user;
    private boolean saved = false;

    public UserDialog(Frame parent, User user) {
        super(parent, user == null ? "Create User Account" : "Edit User Account", true);
        this.user = user;
        this.userDAO = new UserDAO();
        this.employeeDAO = new EmployeeDAO();

        setSize(450, 420);
        setLocationRelativeTo(parent);
        setResizable(false);
        setLayout(new BorderLayout());

        initComponents();
        loadEmployees();
        
        if (user != null) {
            populateForm();
        }
    }

    private void initComponents() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.weightx = 1.0;

        // Username
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Username:"), gbc);
        txtUsername = new JTextField();
        gbc.gridx = 1;
        formPanel.add(txtUsername, gbc);

        // Password (only shown or mandatory on create)
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Password:"), gbc);
        txtPassword = new JPasswordField();
        if (user != null) {
            txtPassword.setEnabled(false);
            txtPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "(Change password via Admin list)");
        }
        gbc.gridx = 1;
        formPanel.add(txtPassword, gbc);

        // Email
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Email Address:"), gbc);
        txtEmail = new JTextField();
        gbc.gridx = 1;
        formPanel.add(txtEmail, gbc);

        // Link to Employee
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Link Employee Profile:"), gbc);
        cbEmployee = new JComboBox<>();
        gbc.gridx = 1;
        formPanel.add(cbEmployee, gbc);

        // Role
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Security Role:"), gbc);
        cbRole = new JComboBox<>(new String[]{
            "SUPER_ADMIN", "ADMIN", "HR_MANAGER", "MANAGER", "ACCOUNTANT", "RECEPTIONIST", "EMPLOYEE"
        });
        gbc.gridx = 1;
        formPanel.add(cbRole, gbc);

        // Status
        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(new JLabel("Account Status:"), gbc);
        cbStatus = new JComboBox<>(new String[]{"ACTIVE", "INACTIVE"});
        gbc.gridx = 1;
        formPanel.add(cbStatus, gbc);

        add(formPanel, BorderLayout.CENTER);

        // Buttons
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 12));
        bottomPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UIManager.getColor("Component.borderColor")));
        
        btnSave = new JButton("Save");
        btnSave.setFont(new Font("Inter", Font.BOLD, 13));
        btnSave.putClientProperty(FlatClientProperties.STYLE, "background: #003366; foreground: #ffffff; arc: 5; borderWidth: 0");
        btnSave.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSave.addActionListener(e -> performSave());

        btnCancel = new JButton("Cancel");
        btnCancel.setFont(new Font("Inter", Font.PLAIN, 13));
        btnCancel.addActionListener(e -> dispose());

        bottomPanel.add(btnCancel);
        bottomPanel.add(btnSave);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void loadEmployees() {
        cbEmployee.removeAllItems();
        cbEmployee.addItem("None (System Admin Account)");
        List<Employee> list = employeeDAO.getAll();
        for (Employee emp : list) {
            cbEmployee.addItem(emp);
        }
    }

    private void populateForm() {
        txtUsername.setText(user.getUsername());
        txtEmail.setText(user.getEmail());
        cbStatus.setSelectedItem(user.getStatus());
        cbRole.setSelectedItem(user.getRoleName());

        // Set linked employee dropdown
        if (user.getEmployeeId() != null) {
            for (int i = 1; i < cbEmployee.getItemCount(); i++) {
                Employee emp = (Employee) cbEmployee.getItemAt(i);
                if (emp.getId() == user.getEmployeeId()) {
                    cbEmployee.setSelectedIndex(i);
                    break;
                }
            }
        } else {
            cbEmployee.setSelectedIndex(0);
        }
    }

    private void performSave() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String email = txtEmail.getText().trim();
        Object selectedEmp = cbEmployee.getSelectedItem();
        String role = cbRole.getSelectedItem().toString();
        String status = cbStatus.getSelectedItem().toString();

        if (username.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username and Email are required.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (user == null && password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Password is required for new accounts.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (user == null) {
            user = new User();
            user.setPasswordHash(password); // will hash inside userDAO.insert
        }

        user.setUsername(username);
        user.setEmail(email);
        user.setStatus(status);

        if (selectedEmp instanceof Employee) {
            user.setEmployeeId(((Employee) selectedEmp).getId());
        } else {
            user.setEmployeeId(null);
        }

        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                if (user.getId() > 0) {
                    return userDAO.update(user, role);
                } else {
                    return userDAO.insert(user, role);
                }
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        saved = true;
                        JOptionPane.showMessageDialog(UserDialog.this, "User saved successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(UserDialog.this, "Failed to save user account. Username/Email might be taken.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    public boolean isSaved() {
        return saved;
    }
}
