package com.ems.ui;

import com.ems.EmployeeManagementSystem;
import com.ems.dao.ActivityLogDAO;
import com.ems.dao.UserDAO;
import com.ems.model.ActivityLog;
import com.ems.model.User;
import com.ems.util.DatabaseConnection;
import com.ems.util.SystemBackupUtil;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class AdminPanel extends JPanel implements ModulePanel {

    private JTabbedPane tabbedPane;

    // Tab 1: User Management
    private JTable tblUsers;
    private DefaultTableModel userModel;
    private JButton btnAddUser, btnEditUser, btnChangePwd, btnDeleteUser;
    private List<User> currentUsersList;
    private UserDAO userDAO;

    // Tab 2: Activity Logs
    private JTable tblLogs;
    private DefaultTableModel logModel;
    private ActivityLogDAO logDAO;

    // Tab 3: Company Settings
    private JTextField txtCompName;
    private JTextField txtCompEmail;
    private JTextField txtCompPhone;
    private JTextArea txtCompAddress;
    private JButton btnSaveSettings;

    // Tab 4: Database Tools
    private JButton btnBackup;
    private JButton btnRestore;

    public AdminPanel() {
        userDAO = new UserDAO();
        logDAO = new ActivityLogDAO();
        currentUsersList = new ArrayList<>();

        setLayout(new BorderLayout());
        initComponents();
        refreshData();
    }

    private void initComponents() {
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Inter", Font.PLAIN, 13));

        // Tab 1: User Management
        JPanel userTab = new JPanel(new BorderLayout(10, 10));
        userTab.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        String[] userCols = {"ID", "Username", "Linked Employee", "Email", "Role", "Status"};
        userModel = new DefaultTableModel(userCols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblUsers = new JTable(userModel);
        tblUsers.setRowHeight(25);
        userTab.add(new JScrollPane(tblUsers), BorderLayout.CENTER);

        JPanel userActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        btnAddUser = new JButton("Add User");
        btnEditUser = new JButton("Edit User");
        btnChangePwd = new JButton("Change Password");
        btnDeleteUser = new JButton("Delete User");

        userActions.add(btnAddUser);
        userActions.add(btnEditUser);
        userActions.add(btnChangePwd);
        userActions.add(btnDeleteUser);
        userTab.add(userActions, BorderLayout.SOUTH);

        // Tab 2: Activity Logs
        JPanel logsTab = new JPanel(new BorderLayout(10, 10));
        logsTab.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] logCols = {"Date/Time", "User", "Action", "Details", "IP Address"};
        logModel = new DefaultTableModel(logCols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblLogs = new JTable(logModel);
        tblLogs.setRowHeight(25);
        logsTab.add(new JScrollPane(tblLogs), BorderLayout.CENTER);

        // Tab 3: Company Settings
        JPanel settingsTab = new JPanel(new GridBagLayout());
        settingsTab.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.weightx = 1.0;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0;
        settingsTab.add(new JLabel("Company Name:"), gbc);
        txtCompName = new JTextField(25);
        gbc.gridx = 1; gbc.weightx = 1.0;
        settingsTab.add(txtCompName, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        settingsTab.add(new JLabel("Company Email:"), gbc);
        txtCompEmail = new JTextField(25);
        gbc.gridx = 1; gbc.weightx = 1.0;
        settingsTab.add(txtCompEmail, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0;
        settingsTab.add(new JLabel("Company Phone:"), gbc);
        txtCompPhone = new JTextField(25);
        gbc.gridx = 1; gbc.weightx = 1.0;
        settingsTab.add(txtCompPhone, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0;
        settingsTab.add(new JLabel("Company Address:"), gbc);
        txtCompAddress = new JTextArea(4, 25);
        txtCompAddress.setLineWrap(true);
        txtCompAddress.setWrapStyleWord(true);
        gbc.gridx = 1; gbc.weightx = 1.0;
        settingsTab.add(new JScrollPane(txtCompAddress), gbc);

        btnSaveSettings = new JButton("Save System Settings");
        btnSaveSettings.setFont(new Font("Inter", Font.BOLD, 13));
        btnSaveSettings.putClientProperty(FlatClientProperties.STYLE, "background: #003366; foreground: #ffffff; arc: 5; borderWidth: 0");
        btnSaveSettings.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSaveSettings.addActionListener(e -> saveSettings());
        gbc.gridx = 1; gbc.gridy = 4; gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        settingsTab.add(btnSaveSettings, gbc);

        // Tab 4: Database Tools
        JPanel dbTab = new JPanel(new GridBagLayout());
        dbTab.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        GridBagConstraints gbcDb = new GridBagConstraints();
        gbcDb.fill = GridBagConstraints.HORIZONTAL;
        gbcDb.insets = new Insets(15, 15, 15, 15);

        JLabel lblBackupInfo = new JLabel("Create a backup SQL dump of the system database.");
        lblBackupInfo.setFont(new Font("Inter", Font.PLAIN, 13));
        btnBackup = new JButton("Backup Database (.sql)");
        btnBackup.setFont(new Font("Inter", Font.BOLD, 13));
        btnBackup.putClientProperty(FlatClientProperties.STYLE, "background: #003366; foreground: #ffffff; arc: 5");
        btnBackup.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBackup.addActionListener(e -> backupDb());

        gbcDb.gridx = 0; gbcDb.gridy = 0;
        dbTab.add(lblBackupInfo, gbcDb);
        gbcDb.gridx = 1;
        dbTab.add(btnBackup, gbcDb);

        JLabel lblRestoreInfo = new JLabel("Restore system database from an SQL backup file.");
        lblRestoreInfo.setFont(new Font("Inter", Font.PLAIN, 13));
        btnRestore = new JButton("Restore Database (.sql)");
        btnRestore.setFont(new Font("Inter", Font.BOLD, 13));
        btnRestore.putClientProperty(FlatClientProperties.STYLE, "background: #e67e22; foreground: #ffffff; arc: 5");
        btnRestore.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRestore.addActionListener(e -> restoreDb());

        gbcDb.gridx = 0; gbcDb.gridy = 1;
        dbTab.add(lblRestoreInfo, gbcDb);
        gbcDb.gridx = 1;
        dbTab.add(btnRestore, gbcDb);

        // Add Tabs to Panel
        tabbedPane.addTab("User Accounts", userTab);
        tabbedPane.addTab("Activity Logs", logsTab);
        tabbedPane.addTab("Company Settings", settingsTab);
        tabbedPane.addTab("Database Tools", dbTab);

        add(tabbedPane, BorderLayout.CENTER);

        // User Management Listeners
        btnAddUser.addActionListener(e -> showUserDialog(null));
        btnEditUser.addActionListener(e -> editUser());
        btnChangePwd.addActionListener(e -> changeUserPassword());
        btnDeleteUser.addActionListener(e -> deleteUser());
    }

    @Override
    public void refreshData() {
        loadUsers();
        loadLogs();
        loadSettings();
    }

    private void loadUsers() {
        SwingWorker<List<User>, Void> worker = new SwingWorker<List<User>, Void>() {
            @Override
            protected List<User> doInBackground() throws Exception {
                return userDAO.getAll();
            }

            @Override
            protected void done() {
                try {
                    currentUsersList = get();
                    userModel.setRowCount(0);
                    for (User u : currentUsersList) {
                        userModel.addRow(new Object[]{
                            u.getId(),
                            u.getUsername(),
                            u.getEmployeeName() != null ? u.getEmployeeName() : "System Account",
                            u.getEmail(),
                            u.getRoleName() != null ? u.getRoleName() : "None",
                            u.getStatus()
                        });
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void loadLogs() {
        SwingWorker<List<ActivityLog>, Void> worker = new SwingWorker<List<ActivityLog>, Void>() {
            @Override
            protected List<ActivityLog> doInBackground() throws Exception {
                return logDAO.getAll();
            }

            @Override
            protected void done() {
                try {
                    List<ActivityLog> logs = get();
                    logModel.setRowCount(0);
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                    for (ActivityLog log : logs) {
                        logModel.addRow(new Object[]{
                            log.getCreatedAt().format(formatter),
                            log.getUsername() != null ? log.getUsername() : "System",
                            log.getAction(),
                            log.getDetails(),
                            log.getIpAddress() != null ? log.getIpAddress() : ""
                        });
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void loadSettings() {
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            private String name, email, phone, address;

            @Override
            protected Void doInBackground() throws Exception {
                String sql = "SELECT * FROM company_settings WHERE id = 1";
                try (Connection conn = DatabaseConnection.getConnection();
                     Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(sql)) {
                    if (rs.next()) {
                        name = rs.getString("company_name");
                        email = rs.getString("company_email");
                        phone = rs.getString("company_phone");
                        address = rs.getString("company_address");
                    }
                }
                return null;
            }

            @Override
            protected void done() {
                txtCompName.setText(name);
                txtCompEmail.setText(email);
                txtCompPhone.setText(phone);
                txtCompAddress.setText(address);
            }
        };
        worker.execute();
    }

    private void showUserDialog(User user) {
        UserDialog dialog = new UserDialog((JFrame) SwingUtilities.getWindowAncestor(this), user);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadUsers();
        }
    }

    private void editUser() {
        int row = tblUsers.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a user to edit.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        showUserDialog(currentUsersList.get(row));
    }

    private void changeUserPassword() {
        int row = tblUsers.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a user first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        User target = currentUsersList.get(row);
        String newPassword = JOptionPane.showInputDialog(this, "Enter new password for " + target.getUsername() + ":", "Change Password", JOptionPane.PLAIN_MESSAGE);
        
        if (newPassword != null && !newPassword.trim().isEmpty()) {
            SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    return userDAO.updatePassword(target.getId(), newPassword.trim());
                }

                @Override
                protected void done() {
                    try {
                        if (get()) {
                            JOptionPane.showMessageDialog(AdminPanel.this, "Password updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(AdminPanel.this, "Failed to update password.", "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            };
            worker.execute();
        }
    }

    private void deleteUser() {
        int row = tblUsers.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a user to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        User target = currentUsersList.get(row);
        
        if (target.getId() == EmployeeManagementSystem.getCurrentUser().getId()) {
            JOptionPane.showMessageDialog(this, "You cannot delete your own logged-in account.", "Operation Blocked", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete user account: " + target.getUsername() + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    return userDAO.delete(target.getId());
                }

                @Override
                protected void done() {
                    try {
                        if (get()) {
                            JOptionPane.showMessageDialog(AdminPanel.this, "User account deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                            loadUsers();
                        } else {
                            JOptionPane.showMessageDialog(AdminPanel.this, "Failed to delete user account.", "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            };
            worker.execute();
        }
    }

    private void saveSettings() {
        String name = txtCompName.getText().trim();
        String email = txtCompEmail.getText().trim();
        String phone = txtCompPhone.getText().trim();
        String address = txtCompAddress.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Company Name is required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        btnSaveSettings.setEnabled(false);

        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                String sql = "UPDATE company_settings SET company_name = ?, company_email = ?, company_phone = ?, company_address = ? WHERE id = 1";
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, name);
                    pstmt.setString(2, email);
                    pstmt.setString(3, phone);
                    pstmt.setString(4, address);
                    return pstmt.executeUpdate() > 0;
                }
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(AdminPanel.this, "System settings updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    btnSaveSettings.setEnabled(true);
                }
            }
        };
        worker.execute();
    }

    private void backupDb() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Backup Destination");
        fileChooser.setSelectedFile(new File("ems_db_backup.sql"));
        int selection = fileChooser.showSaveDialog(this);
        if (selection == JFileChooser.APPROVE_OPTION) {
            File dest = fileChooser.getSelectedFile();
            if (!dest.getName().toLowerCase().endsWith(".sql")) {
                dest = new File(dest.getParentFile(), dest.getName() + ".sql");
            }
            
            final File finalDest = dest;
            btnBackup.setEnabled(false);
            
            SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    return SystemBackupUtil.backupDatabase(finalDest);
                }

                @Override
                protected void done() {
                    try {
                        if (get()) {
                            JOptionPane.showMessageDialog(AdminPanel.this, "Database backup completed successfully!", "Backup Success", JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(AdminPanel.this, "Database backup failed. Please check that mysqldump is installed and in your environment PATH.", "Backup Failure", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    } finally {
                        btnBackup.setEnabled(true);
                    }
                }
            };
            worker.execute();
        }
    }

    private void restoreDb() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select SQL Restore File");
        int selection = fileChooser.showOpenDialog(this);
        if (selection == JFileChooser.APPROVE_OPTION) {
            File src = fileChooser.getSelectedFile();
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to restore the database?\nThis will overwrite all current system data!", "Confirm Restore", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            
            if (confirm == JOptionPane.YES_OPTION) {
                btnRestore.setEnabled(false);
                SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
                    @Override
                    protected Boolean doInBackground() throws Exception {
                        return SystemBackupUtil.restoreDatabase(src);
                    }

                    @Override
                    protected void done() {
                        try {
                            if (get()) {
                                JOptionPane.showMessageDialog(AdminPanel.this, "Database restored successfully!", "Restore Success", JOptionPane.INFORMATION_MESSAGE);
                                refreshData();
                            } else {
                                JOptionPane.showMessageDialog(AdminPanel.this, "Database restore failed. Please check that mysql is in your environment PATH.", "Restore Failure", JOptionPane.ERROR_MESSAGE);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        } finally {
                            btnRestore.setEnabled(true);
                        }
                    }
                };
                worker.execute();
            }
        }
    }
}
