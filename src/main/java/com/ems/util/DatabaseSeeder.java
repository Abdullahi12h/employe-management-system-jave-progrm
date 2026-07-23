package com.ems.util;

import org.mindrot.jbcrypt.BCrypt;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.time.LocalDate;

public class DatabaseSeeder {

    public static void main(String[] args) {
        initializeDatabase();
    }

    public static void initializeDatabase() {
        System.out.println("Initializing Database...");
        try (Connection conn = DatabaseConnection.getConnectionNoDb()) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS `employee_management` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
                System.out.println("Database 'employee_management' checked/created.");
            }
        } catch (SQLException e) {
            System.err.println("Error creating database: " + e.getMessage());
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            createTables(conn);
            resetAndReseed(conn);
            System.out.println("Database initialization completed successfully.");
        } catch (SQLException e) {
            System.err.println("Error seeding database: " + e.getMessage());
        }
    }

    /**
     * Wipes roles/permissions/users/employees and reseeds with 3 roles only:
     * ADMIN, HR_MANAGER, EMPLOYEE
     */
    public static void resetAndReseed(Connection conn) throws SQLException {
        System.out.println("Resetting roles and users to 3-role system...");
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("SET FOREIGN_KEY_CHECKS = 0");
            stmt.executeUpdate("TRUNCATE TABLE `activity_logs`");
            stmt.executeUpdate("TRUNCATE TABLE `notifications`");
            stmt.executeUpdate("TRUNCATE TABLE `payroll`");
            stmt.executeUpdate("TRUNCATE TABLE `leave_requests`");
            stmt.executeUpdate("TRUNCATE TABLE `attendance`");
            stmt.executeUpdate("TRUNCATE TABLE `user_roles`");
            stmt.executeUpdate("TRUNCATE TABLE `role_permissions`");
            stmt.executeUpdate("TRUNCATE TABLE `users`");
            stmt.executeUpdate("TRUNCATE TABLE `employees`");
            stmt.executeUpdate("TRUNCATE TABLE `positions`");
            stmt.executeUpdate("TRUNCATE TABLE `departments`");
            stmt.executeUpdate("TRUNCATE TABLE `roles`");
            stmt.executeUpdate("TRUNCATE TABLE `permissions`");
            stmt.executeUpdate("TRUNCATE TABLE `company_settings`");
            stmt.executeUpdate("SET FOREIGN_KEY_CHECKS = 1");
        }
        seedData(conn);
    }

    private static void createTables(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            // Departments
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS `departments` (" +
                    "`id` INT AUTO_INCREMENT PRIMARY KEY," +
                    "`name` VARCHAR(100) NOT NULL UNIQUE," +
                    "`description` TEXT," +
                    "`created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                    ") ENGINE=InnoDB");

            // Positions
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS `positions` (" +
                    "`id` INT AUTO_INCREMENT PRIMARY KEY," +
                    "`title` VARCHAR(100) NOT NULL UNIQUE," +
                    "`department_id` INT," +
                    "`basic_salary` DECIMAL(10, 2) NOT NULL," +
                    "`created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "FOREIGN KEY (`department_id`) REFERENCES `departments`(`id`) ON DELETE SET NULL" +
                    ") ENGINE=InnoDB");

            // Employees
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS `employees` (" +
                    "`id` INT AUTO_INCREMENT PRIMARY KEY," +
                    "`employee_code` VARCHAR(20) NOT NULL UNIQUE," +
                    "`first_name` VARCHAR(50) NOT NULL," +
                    "`last_name` VARCHAR(50) NOT NULL," +
                    "`email` VARCHAR(100) NOT NULL UNIQUE," +
                    "`phone` VARCHAR(20)," +
                    "`hire_date` DATE NOT NULL," +
                    "`status` ENUM('ACTIVE', 'INACTIVE', 'SUSPENDED', 'TERMINATED') DEFAULT 'ACTIVE'," +
                    "`position_id` INT," +
                    "`photo_path` VARCHAR(255)," +
                    "`created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "FOREIGN KEY (`position_id`) REFERENCES `positions`(`id`) ON DELETE SET NULL," +
                    "INDEX `idx_employee_code` (`employee_code`)," +
                    "INDEX `idx_employee_email` (`email`)" +
                    ") ENGINE=InnoDB");

            // Users
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS `users` (" +
                    "`id` INT AUTO_INCREMENT PRIMARY KEY," +
                    "`employee_id` INT UNIQUE NULL," +
                    "`username` VARCHAR(50) NOT NULL UNIQUE," +
                    "`password_hash` VARCHAR(255) NOT NULL," +
                    "`email` VARCHAR(100) NOT NULL UNIQUE," +
                    "`status` ENUM('ACTIVE', 'INACTIVE') DEFAULT 'ACTIVE'," +
                    "`created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "FOREIGN KEY (`employee_id`) REFERENCES `employees`(`id`) ON DELETE SET NULL" +
                    ") ENGINE=InnoDB");

            // Roles
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS `roles` (" +
                    "`id` INT AUTO_INCREMENT PRIMARY KEY," +
                    "`name` VARCHAR(50) NOT NULL UNIQUE," +
                    "`description` VARCHAR(255)" +
                    ") ENGINE=InnoDB");

            // Permissions
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS `permissions` (" +
                    "`id` INT AUTO_INCREMENT PRIMARY KEY," +
                    "`name` VARCHAR(100) NOT NULL UNIQUE," +
                    "`description` VARCHAR(255)" +
                    ") ENGINE=InnoDB");

            // Role Permissions
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS `role_permissions` (" +
                    "`role_id` INT," +
                    "`permission_id` INT," +
                    "PRIMARY KEY (`role_id`, `permission_id`)," +
                    "FOREIGN KEY (`role_id`) REFERENCES `roles`(`id`) ON DELETE CASCADE," +
                    "FOREIGN KEY (`permission_id`) REFERENCES `permissions`(`id`) ON DELETE CASCADE" +
                    ") ENGINE=InnoDB");

            // User Roles
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS `user_roles` (" +
                    "`user_id` INT," +
                    "`role_id` INT," +
                    "PRIMARY KEY (`user_id`, `role_id`)," +
                    "FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE," +
                    "FOREIGN KEY (`role_id`) REFERENCES `roles`(`id`) ON DELETE CASCADE" +
                    ") ENGINE=InnoDB");

            // Password Reset Tokens
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS `password_reset_tokens` (" +
                    "`id` INT AUTO_INCREMENT PRIMARY KEY," +
                    "`user_id` INT NOT NULL," +
                    "`token` VARCHAR(100) NOT NULL UNIQUE," +
                    "`expiry_date` DATETIME NOT NULL," +
                    "`created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE" +
                    ") ENGINE=InnoDB");

            // Attendance
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS `attendance` (" +
                    "`id` INT AUTO_INCREMENT PRIMARY KEY," +
                    "`employee_id` INT NOT NULL," +
                    "`date` DATE NOT NULL," +
                    "`check_in` TIME NULL," +
                    "`check_out` TIME NULL," +
                    "`status` ENUM('PRESENT', 'ABSENT', 'LATE', 'HALFDAY') DEFAULT 'PRESENT'," +
                    "`notes` TEXT," +
                    "UNIQUE KEY `uk_employee_date` (`employee_id`, `date`)," +
                    "FOREIGN KEY (`employee_id`) REFERENCES `employees`(`id`) ON DELETE CASCADE," +
                    "INDEX `idx_attendance_date` (`date`)" +
                    ") ENGINE=InnoDB");

            // Leave Requests
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS `leave_requests` (" +
                    "`id` INT AUTO_INCREMENT PRIMARY KEY," +
                    "`employee_id` INT NOT NULL," +
                    "`leave_type` ENUM('ANNUAL', 'SICK', 'EMERGENCY', 'UNPAID') NOT NULL," +
                    "`start_date` DATE NOT NULL," +
                    "`end_date` DATE NOT NULL," +
                    "`reason` TEXT NOT NULL," +
                    "`status` ENUM('PENDING', 'APPROVED', 'REJECTED') DEFAULT 'PENDING'," +
                    "`approved_by` INT NULL," +
                    "`comment` TEXT," +
                    "`created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "FOREIGN KEY (`employee_id`) REFERENCES `employees`(`id`) ON DELETE CASCADE," +
                    "FOREIGN KEY (`approved_by`) REFERENCES `users`(`id`) ON DELETE SET NULL," +
                    "INDEX `idx_leave_dates` (`start_date`, `end_date`)" +
                    ") ENGINE=InnoDB");

            // Payroll
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS `payroll` (" +
                    "`id` INT AUTO_INCREMENT PRIMARY KEY," +
                    "`employee_id` INT NOT NULL," +
                    "`pay_period_start` DATE NOT NULL," +
                    "`pay_period_end` DATE NOT NULL," +
                    "`basic_salary` DECIMAL(10, 2) NOT NULL," +
                    "`allowance` DECIMAL(10, 2) DEFAULT 0.00," +
                    "`bonus` DECIMAL(10, 2) DEFAULT 0.00," +
                    "`deduction` DECIMAL(10, 2) DEFAULT 0.00," +
                    "`tax` DECIMAL(10, 2) DEFAULT 0.00," +
                    "`net_salary` DECIMAL(10, 2) NOT NULL," +
                    "`status` ENUM('PENDING', 'PAID') DEFAULT 'PENDING'," +
                    "`paid_date` TIMESTAMP NULL," +
                    "`created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "FOREIGN KEY (`employee_id`) REFERENCES `employees`(`id`) ON DELETE CASCADE," +
                    "INDEX `idx_payroll_period` (`pay_period_start`, `pay_period_end`)" +
                    ") ENGINE=InnoDB");

            // Activity Logs
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS `activity_logs` (" +
                    "`id` INT AUTO_INCREMENT PRIMARY KEY," +
                    "`user_id` INT NULL," +
                    "`action` VARCHAR(100) NOT NULL," +
                    "`details` TEXT," +
                    "`ip_address` VARCHAR(45)," +
                    "`created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE SET NULL," +
                    "INDEX `idx_log_created_at` (`created_at`)" +
                    ") ENGINE=InnoDB");

            // Notifications
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS `notifications` (" +
                    "`id` INT AUTO_INCREMENT PRIMARY KEY," +
                    "`user_id` INT NULL," +
                    "`title` VARCHAR(150) NOT NULL," +
                    "`message` TEXT NOT NULL," +
                    "`is_read` BOOLEAN DEFAULT FALSE," +
                    "`created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE" +
                    ") ENGINE=InnoDB");

            // Company Settings
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS `company_settings` (" +
                    "`id` INT PRIMARY KEY," +
                    "`company_name` VARCHAR(150) NOT NULL," +
                    "`company_email` VARCHAR(100)," +
                    "`company_phone` VARCHAR(20)," +
                    "`company_address` TEXT," +
                    "`logo_path` VARCHAR(255)," +
                    "`updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP" +
                    ") ENGINE=InnoDB");

            // Backup Logs
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS `backup_logs` (" +
                    "`id` INT AUTO_INCREMENT PRIMARY KEY," +
                    "`file_name` VARCHAR(255) NOT NULL," +
                    "`file_size` BIGINT NOT NULL," +
                    "`backup_date` TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "`status` VARCHAR(50) NOT NULL," +
                    "`details` TEXT" +
                    ") ENGINE=InnoDB");
        }
    }

    private static void seedData(Connection conn) throws SQLException {
        // 1. Roles — 3 roles only: ADMIN, HR_MANAGER, EMPLOYEE
        String checkRoles = "SELECT COUNT(*) FROM `roles`";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(checkRoles)) {
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.executeUpdate("INSERT INTO `roles` (`id`, `name`, `description`) VALUES " +
                        "(1, 'ADMIN', 'Full system control: employees, payroll, attendance, users, settings')," +
                        "(2, 'HR_MANAGER', 'Manage employees, attendance, leave approvals, departments & positions')," +
                        "(3, 'EMPLOYEE', 'View own profile, request leaves, view own payslips, clock in/out')");
                System.out.println("Roles seeded (3 roles).");
            }
        }

        // 2. Permissions
        String checkPerms = "SELECT COUNT(*) FROM `permissions`";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(checkPerms)) {
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.executeUpdate("INSERT INTO `permissions` (`id`, `name`, `description`) VALUES " +
                        "(1, 'MANAGE_EMPLOYEES', 'Create, Update, Delete employees and upload photos')," +
                        "(2, 'VIEW_EMPLOYEES', 'Read employee directory and details')," +
                        "(3, 'MANAGE_DEPARTMENTS', 'Create, Update, Delete departments')," +
                        "(4, 'MANAGE_POSITIONS', 'Create, Update, Delete job positions')," +
                        "(5, 'MANAGE_PAYROLL', 'Calculate salary, bonuses, deductions, and issue payments')," +
                        "(6, 'VIEW_PAYROLL', 'View payroll summaries and reports')," +
                        "(7, 'MANAGE_ATTENDANCE', 'Modify daily attendance sheets, mark absence/presence')," +
                        "(8, 'RECORD_ATTENDANCE', 'Clock in/out for self')," +
                        "(9, 'APPROVE_LEAVES', 'Approve or reject leave requests from other employees')," +
                        "(10, 'MANAGE_LEAVES', 'Create own leave requests and view status')," +
                        "(11, 'MANAGE_USERS', 'Manage user accounts, assign roles, reset passwords')," +
                        "(12, 'SYSTEM_BACKUP_RESTORE', 'Database backup, restore and DB connection testing')," +
                        "(13, 'VIEW_SYSTEM_SETTINGS', 'Manage company metadata and view activity logs')," +
                        "(14, 'VIEW_REPORTS', 'Access charts, PDF/Excel report exports')");
                System.out.println("Permissions seeded.");

                // Map roles to permissions
                stmt.executeUpdate("INSERT INTO `role_permissions` (`role_id`, `permission_id`) VALUES " +
                        // ADMIN — wax kasta
                        "(1,1),(1,2),(1,3),(1,4),(1,5),(1,6),(1,7),(1,8),(1,9),(1,10),(1,11),(1,12),(1,13),(1,14)," +
                        // HR_MANAGER — shaqaalaha, attendance, leave, dept/pos
                        "(2,1),(2,2),(2,3),(2,4),(2,6),(2,7),(2,8),(2,9),(2,10),(2,14)," +
                        // EMPLOYEE — naftiiisa oo kaliya
                        "(3,8),(3,10)");
                System.out.println("Role-Permissions mapped.");
            }
        }

        // 3. Company Settings
        String checkCompany = "SELECT COUNT(*) FROM `company_settings`";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(checkCompany)) {
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.executeUpdate("INSERT INTO `company_settings` (`id`, `company_name`, `company_email`, `company_phone`, `company_address`, `logo_path`) VALUES " +
                        "(1, 'Enterprise Inc.', 'contact@enterprise.com', '+1-555-0199', '123 Enterprise Way, Silicon Valley, CA', NULL)");
                System.out.println("Company settings seeded.");
            }
        }

        // 4. Departments
        String checkDepts = "SELECT COUNT(*) FROM `departments`";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(checkDepts)) {
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.executeUpdate("INSERT INTO `departments` (`id`, `name`, `description`) VALUES " +
                        "(1, 'Administration', 'Executive Management & Administration')," +
                        "(2, 'Human Resources', 'HR management, hiring, employee relations')," +
                        "(3, 'Finance', 'Accounting, bookkeeping, payroll, taxation')");
                System.out.println("Departments seeded.");
            }
        }

        // 5. Positions
        String checkPos = "SELECT COUNT(*) FROM `positions`";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(checkPos)) {
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.executeUpdate("INSERT INTO `positions` (`id`, `title`, `department_id`, `basic_salary`) VALUES " +
                        "(1, 'System Administrator', 1, 5000.00)," +
                        "(2, 'HR Manager', 2, 4000.00)," +
                        "(3, 'Staff Employee', 3, 2500.00)");
                System.out.println("Positions seeded.");
            }
        }

        // 6. Employees and Users — 3 users only
        String checkUsers = "SELECT COUNT(*) FROM `users`";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(checkUsers)) {
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.executeUpdate("INSERT INTO `employees` (`id`, `employee_code`, `first_name`, `last_name`, `email`, `phone`, `hire_date`, `status`, `position_id`) VALUES " +
                        "(1, 'EMP-001', 'Admin', 'User', 'admin@enterprise.com', '111-000-0001', '2020-01-01', 'ACTIVE', 1)," +
                        "(2, 'EMP-002', 'HR', 'Manager', 'hr@enterprise.com', '111-000-0002', '2021-06-15', 'ACTIVE', 2)," +
                        "(3, 'EMP-003', 'Staff', 'Employee', 'employee@enterprise.com', '111-000-0003', '2023-05-15', 'ACTIVE', 3)");
                System.out.println("Employees seeded (3 employees).");

                String insertUserSql = "INSERT INTO `users` (`id`, `employee_id`, `username`, `password_hash`, `email`, `status`) VALUES (?, ?, ?, ?, ?, 'ACTIVE')";
                String insertUserRoleSql = "INSERT INTO `user_roles` (`user_id`, `role_id`) VALUES (?, ?)";

                try (PreparedStatement uStmt = conn.prepareStatement(insertUserSql);
                     PreparedStatement urStmt = conn.prepareStatement(insertUserRoleSql)) {

                    // 1. admin -> admin123
                    uStmt.setInt(1, 1);
                    uStmt.setInt(2, 1);
                    uStmt.setString(3, "admin");
                    uStmt.setString(4, BCrypt.hashpw("admin123", BCrypt.gensalt(12)));
                    uStmt.setString(5, "admin@enterprise.com");
                    uStmt.executeUpdate();
                    urStmt.setInt(1, 1);
                    urStmt.setInt(2, 1); // ADMIN
                    urStmt.executeUpdate();

                    // 2. hr -> hr123
                    uStmt.setInt(1, 2);
                    uStmt.setInt(2, 2);
                    uStmt.setString(3, "hr");
                    uStmt.setString(4, BCrypt.hashpw("hr123", BCrypt.gensalt(12)));
                    uStmt.setString(5, "hr@enterprise.com");
                    uStmt.executeUpdate();
                    urStmt.setInt(1, 2);
                    urStmt.setInt(2, 2); // HR_MANAGER
                    urStmt.executeUpdate();

                    // 3. employee -> emp123
                    uStmt.setInt(1, 3);
                    uStmt.setInt(2, 3);
                    uStmt.setString(3, "employee");
                    uStmt.setString(4, BCrypt.hashpw("emp123", BCrypt.gensalt(12)));
                    uStmt.setString(5, "employee@enterprise.com");
                    uStmt.executeUpdate();
                    urStmt.setInt(1, 3);
                    urStmt.setInt(2, 3); // EMPLOYEE
                    urStmt.executeUpdate();
                }
                System.out.println("Users and User-Roles seeded (3 users).");
            }
        }
    }

    private static void fixFakeHashes(Connection conn) {
        String selectSql = "SELECT id, username, password_hash FROM users";
        String updateSql = "UPDATE users SET password_hash = ? WHERE id = ?";
        
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(selectSql);
             PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String username = rs.getString("username");
                String hash = rs.getString("password_hash");
                
                String newPassword = null;
                if (hash.startsWith("$2a$12$K896lH")) {
                    newPassword = "super123";
                } else if (hash.startsWith("$2a$12$R876lH")) {
                    newPassword = "admin123";
                } else if (hash.startsWith("$2a$12$S876lH")) {
                    newPassword = "hr123";
                } else if (hash.startsWith("$2a$12$T876lH")) {
                    newPassword = "manager123";
                } else if (hash.startsWith("$2a$12$U876lH")) {
                    newPassword = "acc123";
                } else if (hash.startsWith("$2a$12$V876lH")) {
                    newPassword = "rec123";
                } else if (hash.startsWith("$2a$12$W876lH")) {
                    newPassword = "emp123";
                }
                
                if (newPassword != null) {
                    String newHash = BCrypt.hashpw(newPassword, BCrypt.gensalt(12));
                    pstmt.setString(1, newHash);
                    pstmt.setInt(2, id);
                    pstmt.executeUpdate();
                    System.out.println("Automatically fixed invalid placeholder password hash for user: " + username);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fixing fake hashes: " + e.getMessage());
        }
    }
}
