package com.ems.ui;

import com.ems.dao.EmployeeDAO;
import com.ems.dao.PositionDAO;
import com.ems.model.Employee;
import com.ems.model.Position;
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
    
    private JButton btnSave;
    private JButton btnCancel;
    private JButton btnBrowsePhoto;

    private EmployeeDAO employeeDAO;
    private PositionDAO positionDAO;
    private Employee employee;
    private boolean saved = false;

    public EmployeeDialog(Frame parent, Employee emp) {
        super(parent, emp == null ? "Add Employee" : "Edit Employee", true);
        this.employee = emp;
        this.employeeDAO = new EmployeeDAO();
        this.positionDAO = new PositionDAO();

        setSize(500, 550);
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
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.weightx = 1.0;

        // Row 0: First Name
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 1;
        formPanel.add(new JLabel("First Name:"), gbc);
        txtFirstName = new JTextField();
        gbc.gridx = 1;
        formPanel.add(txtFirstName, gbc);

        // Row 1: Last Name
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Last Name:"), gbc);
        txtLastName = new JTextField();
        gbc.gridx = 1;
        formPanel.add(txtLastName, gbc);

        // Row 2: Email
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Email:"), gbc);
        txtEmail = new JTextField();
        gbc.gridx = 1;
        formPanel.add(txtEmail, gbc);

        // Row 3: Phone
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Phone:"), gbc);
        txtPhone = new JTextField();
        gbc.gridx = 1;
        formPanel.add(txtPhone, gbc);

        // Row 4: Hire Date
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Hire Date (yyyy-MM-dd):"), gbc);
        txtHireDate = new JTextField();
        txtHireDate.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "yyyy-MM-dd");
        gbc.gridx = 1;
        formPanel.add(txtHireDate, gbc);

        // Row 5: Status
        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(new JLabel("Status:"), gbc);
        cbStatus = new JComboBox<>(new String[]{"ACTIVE", "INACTIVE", "SUSPENDED", "TERMINATED"});
        gbc.gridx = 1;
        formPanel.add(cbStatus, gbc);

        // Row 6: Position
        gbc.gridx = 0; gbc.gridy = 6;
        formPanel.add(new JLabel("Job Position:"), gbc);
        cbPosition = new JComboBox<>();
        gbc.gridx = 1;
        formPanel.add(cbPosition, gbc);

        // Row 7: Photo Path
        gbc.gridx = 0; gbc.gridy = 7;
        formPanel.add(new JLabel("Profile Photo:"), gbc);
        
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

        // Row 8: Photo Preview
        gbc.gridx = 0; gbc.gridy = 8;
        formPanel.add(new JLabel("Preview:"), gbc);
        lblPhotoPreview = new JLabel("No Image Selected", SwingConstants.CENTER);
        lblPhotoPreview.setPreferredSize(new Dimension(100, 100));
        lblPhotoPreview.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(lblPhotoPreview, gbc);

        add(formPanel, BorderLayout.CENTER);

        // Bottom buttons panel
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

        // Set position item in combobox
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

        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                if (employee.getId() > 0) {
                    return employeeDAO.update(employee);
                } else {
                    return employeeDAO.insert(employee);
                }
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        saved = true;
                        JOptionPane.showMessageDialog(EmployeeDialog.this, "Employee saved successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(EmployeeDialog.this, "Failed to save employee. Email or Code might already be in use.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(EmployeeDialog.this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    public boolean isSaved() {
        return saved;
    }
}
