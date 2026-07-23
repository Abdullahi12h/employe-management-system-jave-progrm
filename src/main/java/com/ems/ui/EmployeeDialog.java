package com.ems.ui;

import com.ems.dao.EmployeeDAO;
import com.ems.dao.PositionDAO;
import com.ems.dao.UserDAO;
import com.ems.model.Employee;
import com.ems.model.Position;
import com.ems.model.User;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class EmployeeDialog extends JDialog {

    private JTextField txtFirstName;
    private JTextField txtLastName;
    private JTextField txtEmail;
    private JTextField txtPhone;
    private JTextField txtHireDate;
    private JComboBox<String> cbStatus;
    private JComboBox<Position> cbPosition;
    private JTextField txtPhotoPath;
    private JLabel lblPhotoPreview;

    // User account creation fields
    private JCheckBox chkCreateUser;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JComboBox<String> cbRole;
    private JPanel userAccountPanel;

    private JButton btnSave;
    private JButton btnCancel;
    private JButton btnBrowsePhoto;

    private EmployeeDAO employeeDAO;
    private PositionDAO positionDAO;
    private UserDAO userDAO;
    private Employee employee;
    private boolean saved = false;
    private boolean isNewEmployee;

    public EmployeeDialog(Frame parent, Employee emp) {
        super(parent, emp == null ? "Add Employee" : "Edit Employee", true);
        this.employee = emp;
        this.isNewEmployee = (emp == null);
        this.employeeDAO = new EmployeeDAO();
        this.positionDAO = new PositionDAO();
        this.userDAO = new UserDAO();

        setSize(520, isNewEmployee ? 700 : 570);
        setLocationRelativeTo(parent);
        setResizable(false);
        setLayout(new BorderLayout());

        initComponents();
        loadPositions();

        if (emp != null) {
            populateForm();
        } else {
            txtHireDate.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        }
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.weightx = 1.0;

        // --- Section Header: Employee Info ---
        JLabel lblEmpSection = new JLabel("Employee Information");
        lblEmpSection.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblEmpSection.setForeground(new Color(79, 70, 229));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 10, 8, 10);
        formPanel.add(lblEmpSection, gbc);
        gbc.gridwidth = 1;
        gbc.insets = new Insets(6, 10, 6, 10);

        // Row 1: First Name
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(makeLabel("First Name:"), gbc);
        txtFirstName = new JTextField();
        gbc.gridx = 1;
        formPanel.add(txtFirstName, gbc);

        // Row 2: Last Name
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(makeLabel("Last Name:"), gbc);
        txtLastName = new JTextField();
        gbc.gridx = 1;
        formPanel.add(txtLastName, gbc);

        // Row 3: Email
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(makeLabel("Email:"), gbc);
        txtEmail = new JTextField();
        gbc.gridx = 1;
        formPanel.add(txtEmail, gbc);

        // Row 4: Phone
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(makeLabel("Phone:"), gbc);
        txtPhone = new JTextField();
        gbc.gridx = 1;
        formPanel.add(txtPhone, gbc);

        // Row 5: Hire Date
        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(makeLabel("Hire Date (yyyy-MM-dd):"), gbc);
        txtHireDate = new JTextField();
        txtHireDate.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "yyyy-MM-dd");
        gbc.gridx = 1;
        formPanel.add(txtHireDate, gbc);

        // Row 6: Status
        gbc.gridx = 0; gbc.gridy = 6;
        formPanel.add(makeLabel("Status:"), gbc);
        cbStatus = new JComboBox<>(new String[]{"ACTIVE", "INACTIVE", "SUSPENDED", "TERMINATED"});
        gbc.gridx = 1;
        formPanel.add(cbStatus, gbc);

        // Row 7: Position
        gbc.gridx = 0; gbc.gridy = 7;
        formPanel.add(makeLabel("Job Position:"), gbc);
        cbPosition = new JComboBox<>();
        gbc.gridx = 1;
        formPanel.add(cbPosition, gbc);

        // Row 8: Photo
        gbc.gridx = 0; gbc.gridy = 8;
        formPanel.add(makeLabel("Profile Photo:"), gbc);

        JPanel photoBrowsePanel = new JPanel(new BorderLayout(5, 0));
        photoBrowsePanel.setOpaque(false);
        txtPhotoPath = new JTextField();
        txtPhotoPath.setEditable(false);
        btnBrowsePhoto = new JButton("Browse...");
        btnBrowsePhoto.addActionListener(e -> browsePhoto());
        photoBrowsePanel.add(txtPhotoPath, BorderLayout.CENTER);
        photoBrowsePanel.add(btnBrowsePhoto, BorderLayout.EAST);
        gbc.gridx = 1;
        formPanel.add(photoBrowsePanel, gbc);

        // Row 9: Photo Preview
        gbc.gridx = 0; gbc.gridy = 9;
        formPanel.add(makeLabel("Preview:"), gbc);
        lblPhotoPreview = new JLabel("No Image Selected", SwingConstants.CENTER);
        lblPhotoPreview.setPreferredSize(new Dimension(100, 100));
        lblPhotoPreview.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(lblPhotoPreview, gbc);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;

        // -----------------------------------------------
        // User Account Section (only for NEW employees)
        // -----------------------------------------------
        if (isNewEmployee) {
            // Separator
            JSeparator sep = new JSeparator();
            gbc.gridx = 0; gbc.gridy = 10; gbc.gridwidth = 2;
            gbc.insets = new Insets(12, 10, 8, 10);
            formPanel.add(sep, gbc);
            gbc.gridwidth = 1;

            // Checkbox Header
            chkCreateUser = new JCheckBox("Create Login Account for this Employee");
            chkCreateUser.setFont(new Font("Segoe UI", Font.BOLD, 13));
            chkCreateUser.setForeground(new Color(79, 70, 229));
            chkCreateUser.setSelected(true);
            chkCreateUser.setOpaque(false);
            gbc.gridx = 0; gbc.gridy = 11; gbc.gridwidth = 2;
            gbc.insets = new Insets(0, 10, 8, 10);
            formPanel.add(chkCreateUser, gbc);
            gbc.gridwidth = 1;
            gbc.insets = new Insets(6, 10, 6, 10);

            // Username
            gbc.gridx = 0; gbc.gridy = 12;
            formPanel.add(makeLabel("Username:"), gbc);
            txtUsername = new JTextField();
            txtUsername.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "e.g. john.doe");
            gbc.gridx = 1;
            formPanel.add(txtUsername, gbc);

            // Password
            gbc.gridx = 0; gbc.gridy = 13;
            formPanel.add(makeLabel("Password:"), gbc);
            txtPassword = new JPasswordField();
            txtPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Min 4 characters");
            txtPassword.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true;");
            gbc.gridx = 1;
            formPanel.add(txtPassword, gbc);

            // Role
            gbc.gridx = 0; gbc.gridy = 14;
            formPanel.add(makeLabel("Security Role:"), gbc);
            cbRole = new JComboBox<>(new String[]{
                "EMPLOYEE", "RECEPTIONIST", "ACCOUNTANT", "MANAGER", "HR_MANAGER", "ADMIN", "SUPER_ADMIN"
            });
            gbc.gridx = 1;
            formPanel.add(cbRole, gbc);

            // Checkbox toggle listener
            chkCreateUser.addActionListener(e -> {
                boolean enabled = chkCreateUser.isSelected();
                txtUsername.setEnabled(enabled);
                txtPassword.setEnabled(enabled);
                cbRole.setEnabled(enabled);
            });
        }

        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);

        // Bottom Buttons
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 12));
        bottomPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UIManager.getColor("Component.borderColor")));

        btnSave = new JButton("Save");
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSave.putClientProperty(FlatClientProperties.STYLE, "background: #4f46e5; foreground: #ffffff; arc: 8; borderWidth: 0");
        btnSave.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSave.addActionListener(e -> performSave());

        btnCancel = new JButton("Cancel");
        btnCancel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnCancel.addActionListener(e -> dispose());

        bottomPanel.add(btnCancel);
        bottomPanel.add(btnSave);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JLabel makeLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return lbl;
    }

    private void loadPositions() {
        cbPosition.removeAllItems();
        List<Position> list = positionDAO.getAll();
        for (Position pos : list) {
            cbPosition.addItem(pos);
        }
    }

    private void populateForm() {
        txtFirstName.setText(employee.getFirstName());
        txtLastName.setText(employee.getLastName());
        txtEmail.setText(employee.getEmail());
        txtPhone.setText(employee.getPhone());
        txtHireDate.setText(employee.getHireDate().toString());
        cbStatus.setSelectedItem(employee.getStatus());
        txtPhotoPath.setText(employee.getPhotoPath());

        for (int i = 0; i < cbPosition.getItemCount(); i++) {
            Position pos = cbPosition.getItemAt(i);
            if (pos.getId() == employee.getPositionId()) {
                cbPosition.setSelectedIndex(i);
                break;
            }
        }

        if (employee.getPhotoPath() != null && !employee.getPhotoPath().isEmpty()) {
            updatePhotoPreview(new File(employee.getPhotoPath()));
        }
    }

    private void browsePhoto() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Image Files", "jpg", "jpeg", "png"));
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            txtPhotoPath.setText(selectedFile.getAbsolutePath());
            updatePhotoPreview(selectedFile);
        }
    }

    private void updatePhotoPreview(File file) {
        if (file.exists()) {
            ImageIcon icon = new ImageIcon(file.getAbsolutePath());
            Image img = icon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
            lblPhotoPreview.setIcon(new ImageIcon(img));
            lblPhotoPreview.setText("");
        } else {
            lblPhotoPreview.setIcon(null);
            lblPhotoPreview.setText("Not Found");
        }
    }

    private void performSave() {
        String firstName = txtFirstName.getText().trim();
        String lastName = txtLastName.getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();
        String hireDateStr = txtHireDate.getText().trim();
        String status = cbStatus.getSelectedItem().toString();
        Position selectedPos = (Position) cbPosition.getSelectedItem();
        String photoPath = txtPhotoPath.getText().trim();

        // Validate employee fields
        if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "First name, Last name, and Email are required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        LocalDate hireDate;
        try {
            hireDate = LocalDate.parse(hireDateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Hire date must be in yyyy-MM-dd format.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (selectedPos == null) {
            JOptionPane.showMessageDialog(this, "Please select a valid job position.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Validate user account fields if creating user
        boolean createUser = isNewEmployee && chkCreateUser != null && chkCreateUser.isSelected();
        String username = "";
        String password = "";
        String role = "EMPLOYEE";

        if (createUser) {
            username = txtUsername.getText().trim();
            password = new String(txtPassword.getPassword()).trim();
            role = cbRole.getSelectedItem().toString();

            if (username.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Username is required for the login account.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (password.length() < 4) {
                JOptionPane.showMessageDialog(this, "Password must be at least 4 characters.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        if (employee == null) {
            employee = new Employee();
        }

        employee.setFirstName(firstName);
        employee.setLastName(lastName);
        employee.setEmail(email);
        employee.setPhone(phone.isEmpty() ? null : phone);
        employee.setHireDate(hireDate);
        employee.setStatus(status);
        employee.setPositionId(selectedPos.getId());
        employee.setPhotoPath(photoPath.isEmpty() ? null : photoPath);

        btnSave.setEnabled(false);

        final String finalUsername = username;
        final String finalPassword = password;
        final String finalRole = role;
        final boolean finalCreateUser = createUser;

        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                boolean empSaved;
                if (employee.getId() > 0) {
                    empSaved = employeeDAO.update(employee);
                } else {
                    empSaved = employeeDAO.insert(employee);
                }

                if (!empSaved) {
                    return "EMPLOYEE_FAIL";
                }

                if (finalCreateUser) {
                    User newUser = new User();
                    newUser.setUsername(finalUsername);
                    newUser.setPasswordHash(finalPassword); // hashed inside userDAO.insert
                    newUser.setEmail(employee.getEmail());
                    newUser.setStatus("ACTIVE");
                    newUser.setEmployeeId(employee.getId());

                    boolean userSaved = userDAO.insert(newUser, finalRole);
                    if (!userSaved) {
                        // Rollback: delete the employee we just inserted
                        if (employee.getId() > 0) {
                            employeeDAO.delete(employee.getId());
                        }
                        return "USER_FAIL";
                    }
                }

                return "OK";
            }

            @Override
            protected void done() {
                try {
                    String result = get();
                    switch (result) {
                        case "OK":
                            saved = true;
                            String msg = finalCreateUser
                                ? "Employee saved successfully!\nLogin Account created:\n  Username: " + finalUsername + "\n  Role: " + finalRole
                                : "Employee saved successfully.";
                            JOptionPane.showMessageDialog(EmployeeDialog.this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
                            dispose();
                            break;
                        case "EMPLOYEE_FAIL":
                            JOptionPane.showMessageDialog(EmployeeDialog.this,
                                "Failed to save employee. Email or Code might already be in use.",
                                "Error", JOptionPane.ERROR_MESSAGE);
                            btnSave.setEnabled(true);
                            break;
                        case "USER_FAIL":
                            JOptionPane.showMessageDialog(EmployeeDialog.this,
                                "Employee was saved but the login account could NOT be created.\n" +
                                "The username '" + finalUsername + "' might already be taken.\n" +
                                "The employee record has been removed. Please try again with a different username.",
                                "Account Creation Failed", JOptionPane.ERROR_MESSAGE);
                            employee = null; // reset
                            btnSave.setEnabled(true);
                            break;
                        default:
                            btnSave.setEnabled(true);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(EmployeeDialog.this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    btnSave.setEnabled(true);
                }
            }
        };
        worker.execute();
    }

    public boolean isSaved() {
        return saved;
    }
}
