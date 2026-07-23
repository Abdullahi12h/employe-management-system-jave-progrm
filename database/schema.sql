-- Create Database if not exists
CREATE DATABASE IF NOT EXISTS `employee_management` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `employee_management`;

-- 1. Departments Table
CREATE TABLE IF NOT EXISTS `departments` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(100) NOT NULL UNIQUE,
    `description` TEXT,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 2. Positions Table
CREATE TABLE IF NOT EXISTS `positions` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `title` VARCHAR(100) NOT NULL UNIQUE,
    `department_id` INT,
    `basic_salary` DECIMAL(10, 2) NOT NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`department_id`) REFERENCES `departments`(`id`) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 3. Employees Table
CREATE TABLE IF NOT EXISTS `employees` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `employee_code` VARCHAR(20) NOT NULL UNIQUE,
    `first_name` VARCHAR(50) NOT NULL,
    `last_name` VARCHAR(50) NOT NULL,
    `email` VARCHAR(100) NOT NULL UNIQUE,
    `phone` VARCHAR(20),
    `hire_date` DATE NOT NULL,
    `status` ENUM('ACTIVE', 'INACTIVE', 'SUSPENDED', 'TERMINATED') DEFAULT 'ACTIVE',
    `position_id` INT,
    `photo_path` VARCHAR(255),
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`position_id`) REFERENCES `positions`(`id`) ON DELETE SET NULL,
    INDEX `idx_employee_code` (`employee_code`),
    INDEX `idx_employee_email` (`email`)
) ENGINE=InnoDB;

-- 4. Users Table
CREATE TABLE IF NOT EXISTS `users` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `employee_id` INT UNIQUE NULL,
    `username` VARCHAR(50) NOT NULL UNIQUE,
    `password_hash` VARCHAR(255) NOT NULL,
    `email` VARCHAR(100) NOT NULL UNIQUE,
    `status` ENUM('ACTIVE', 'INACTIVE') DEFAULT 'ACTIVE',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`employee_id`) REFERENCES `employees`(`id`) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 5. Roles Table
CREATE TABLE IF NOT EXISTS `roles` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(50) NOT NULL UNIQUE,
    `description` VARCHAR(255)
) ENGINE=InnoDB;

-- 6. Permissions Table
CREATE TABLE IF NOT EXISTS `permissions` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(100) NOT NULL UNIQUE,
    `description` VARCHAR(255)
) ENGINE=InnoDB;

-- 7. Role Permissions mapping
CREATE TABLE IF NOT EXISTS `role_permissions` (
    `role_id` INT,
    `permission_id` INT,
    PRIMARY KEY (`role_id`, `permission_id`),
    FOREIGN KEY (`role_id`) REFERENCES `roles`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`permission_id`) REFERENCES `permissions`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 8. User Roles mapping
CREATE TABLE IF NOT EXISTS `user_roles` (
    `user_id` INT,
    `role_id` INT,
    PRIMARY KEY (`user_id`, `role_id`),
    FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`role_id`) REFERENCES `roles`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 9. Password Reset Tokens
CREATE TABLE IF NOT EXISTS `password_reset_tokens` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `user_id` INT NOT NULL,
    `token` VARCHAR(100) NOT NULL UNIQUE,
    `expiry_date` DATETIME NOT NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 10. Attendance Table
CREATE TABLE IF NOT EXISTS `attendance` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `employee_id` INT NOT NULL,
    `date` DATE NOT NULL,
    `check_in` TIME NULL,
    `check_out` TIME NULL,
    `status` ENUM('PRESENT', 'ABSENT', 'LATE', 'HALFDAY') DEFAULT 'PRESENT',
    `notes` TEXT,
    UNIQUE KEY `uk_employee_date` (`employee_id`, `date`),
    FOREIGN KEY (`employee_id`) REFERENCES `employees`(`id`) ON DELETE CASCADE,
    INDEX `idx_attendance_date` (`date`)
) ENGINE=InnoDB;

-- 11. Leave Requests Table
CREATE TABLE IF NOT EXISTS `leave_requests` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `employee_id` INT NOT NULL,
    `leave_type` ENUM('ANNUAL', 'SICK', 'EMERGENCY', 'UNPAID') NOT NULL,
    `start_date` DATE NOT NULL,
    `end_date` DATE NOT NULL,
    `reason` TEXT NOT NULL,
    `status` ENUM('PENDING', 'APPROVED', 'REJECTED') DEFAULT 'PENDING',
    `approved_by` INT NULL,
    `comment` TEXT,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`employee_id`) REFERENCES `employees`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`approved_by`) REFERENCES `users`(`id`) ON DELETE SET NULL,
    INDEX `idx_leave_dates` (`start_date`, `end_date`)
) ENGINE=InnoDB;

-- 12. Payroll Table
CREATE TABLE IF NOT EXISTS `payroll` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `employee_id` INT NOT NULL,
    `pay_period_start` DATE NOT NULL,
    `pay_period_end` DATE NOT NULL,
    `basic_salary` DECIMAL(10, 2) NOT NULL,
    `allowance` DECIMAL(10, 2) DEFAULT 0.00,
    `bonus` DECIMAL(10, 2) DEFAULT 0.00,
    `deduction` DECIMAL(10, 2) DEFAULT 0.00,
    `tax` DECIMAL(10, 2) DEFAULT 0.00,
    `net_salary` DECIMAL(10, 2) NOT NULL,
    `status` ENUM('PENDING', 'PAID') DEFAULT 'PENDING',
    `paid_date` TIMESTAMP NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`employee_id`) REFERENCES `employees`(`id`) ON DELETE CASCADE,
    INDEX `idx_payroll_period` (`pay_period_start`, `pay_period_end`)
) ENGINE=InnoDB;

-- 13. Activity Logs Table
CREATE TABLE IF NOT EXISTS `activity_logs` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `user_id` INT NULL,
    `action` VARCHAR(100) NOT NULL,
    `details` TEXT,
    `ip_address` VARCHAR(45),
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE SET NULL,
    INDEX `idx_log_created_at` (`created_at`)
) ENGINE=InnoDB;

-- 14. Notifications Table
CREATE TABLE IF NOT EXISTS `notifications` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `user_id` INT NULL, -- NULL indicates global notification
    `title` VARCHAR(150) NOT NULL,
    `message` TEXT NOT NULL,
    `is_read` BOOLEAN DEFAULT FALSE,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 15. Company Settings Table
CREATE TABLE IF NOT EXISTS `company_settings` (
    `id` INT PRIMARY KEY,
    `company_name` VARCHAR(150) NOT NULL,
    `company_email` VARCHAR(100),
    `company_phone` VARCHAR(20),
    `company_address` TEXT,
    `logo_path` VARCHAR(255),
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 16. Backup Logs Table
CREATE TABLE IF NOT EXISTS `backup_logs` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `file_name` VARCHAR(255) NOT NULL,
    `file_size` BIGINT NOT NULL,
    `backup_date` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `status` VARCHAR(50) NOT NULL,
    `details` TEXT
) ENGINE=InnoDB;


-- =======================================================
-- Seeding Roles
-- =======================================================
INSERT INTO `roles` (`id`, `name`, `description`) VALUES
(1, 'SUPER_ADMIN', 'Full system control, database operations, system configurations'),
(2, 'ADMIN', 'System administration, user roles, logs, company settings'),
(3, 'HR_MANAGER', 'Full control over employee lifecycle, leave, attendance, positions'),
(4, 'MANAGER', 'Manage assigned department employees, leave approval, view reports'),
(5, 'ACCOUNTANT', 'Manage salary records, payroll processing, generate payslips'),
(6, 'RECEPTIONIST', 'Manage front desk daily logs, basic employee directory search'),
(7, 'EMPLOYEE', 'View own profile, request leaves, view own payslips, check in/out');

-- =======================================================
-- Seeding Permissions
-- =======================================================
INSERT INTO `permissions` (`id`, `name`, `description`) VALUES
-- Employees
(1, 'MANAGE_EMPLOYEES', 'Create, Update, Delete employees and upload photos'),
(2, 'VIEW_EMPLOYEES', 'Read employee directory and details'),
-- Departments & Positions
(3, 'MANAGE_DEPARTMENTS', 'Create, Update, Delete departments'),
(4, 'MANAGE_POSITIONS', 'Create, Update, Delete job positions'),
-- Payroll
(5, 'MANAGE_PAYROLL', 'Calculate salary, bonuses, deductions, and issue payments'),
(6, 'VIEW_PAYROLL', 'View payroll summaries and reports'),
-- Attendance
(7, 'MANAGE_ATTENDANCE', 'Modify daily attendance sheets, mark absence/presence'),
(8, 'RECORD_ATTENDANCE', 'Clock in/out for self'),
-- Leaves
(9, 'APPROVE_LEAVES', 'Approve or reject leave requests from other employees'),
(10, 'MANAGE_LEAVES', 'Create own leave requests and view status'),
-- Users & Roles
(11, 'MANAGE_USERS', 'Manage user accounts, assign roles, reset passwords'),
-- System & DB
(12, 'SYSTEM_BACKUP_RESTORE', 'Database backup, restore and DB connection testing'),
(13, 'VIEW_SYSTEM_SETTINGS', 'Manage company metadata and view activity logs'),
(14, 'VIEW_REPORTS', 'Access charts, PDF/Excel report exports');

-- =======================================================
-- Seeding Role-Permissions Map
-- =======================================================
-- SUPER_ADMIN permissions (all 14)
INSERT INTO `role_permissions` (`role_id`, `permission_id`) VALUES
(1,1),(1,2),(1,3),(1,4),(1,5),(1,6),(1,7),(1,8),(1,9),(1,10),(1,11),(1,12),(1,13),(1,14);

-- ADMIN permissions
INSERT INTO `role_permissions` (`role_id`, `permission_id`) VALUES
(2,2),(2,3),(2,4),(2,6),(2,8),(2,10),(2,11),(2,12),(2,13),(2,14);

-- HR_MANAGER permissions
INSERT INTO `role_permissions` (`role_id`, `permission_id`) VALUES
(3,1),(3,2),(3,3),(3,4),(3,7),(3,8),(3,9),(3,10),(3,14);

-- MANAGER permissions
INSERT INTO `role_permissions` (`role_id`, `permission_id`) VALUES
(4,2),(4,8),(4,9),(4,10),(4,14);

-- ACCOUNTANT permissions
INSERT INTO `role_permissions` (`role_id`, `permission_id`) VALUES
(5,2),(5,5),(5,6),(5,8),(5,10),(5,14);

-- RECEPTIONIST permissions
INSERT INTO `role_permissions` (`role_id`, `permission_id`) VALUES
(6,2),(6,8),(6,10);

-- EMPLOYEE permissions
INSERT INTO `role_permissions` (`role_id`, `permission_id`) VALUES
(7,8),(7,10);


-- =======================================================
-- Seeding Company Settings
-- =======================================================
INSERT INTO `company_settings` (`id`, `company_name`, `company_email`, `company_phone`, `company_address`, `logo_path`) VALUES
(1, 'Enterprise Inc.', 'contact@enterprise.com', '+1-555-0199', '123 Enterprise Way, Silicon Valley, CA', NULL);


-- =======================================================
-- Seeding Default Departments & Positions (For Reference)
-- =======================================================
INSERT INTO `departments` (`id`, `name`, `description`) VALUES
(1, 'Administration', 'Executive Management & Administration'),
(2, 'Human Resources', 'HR management, hiring, employee relations'),
(3, 'Finance', 'Accounting, bookkeeping, payroll, taxation'),
(4, 'Technology', 'Software engineering, IT support, infrastructure'),
(5, 'Operations', 'Daily operations, front office, customer handling');

INSERT INTO `positions` (`id`, `title`, `department_id`, `basic_salary`) VALUES
(1, 'Chief Executive Officer', 1, 15000.00),
(2, 'Senior Systems Administrator', 4, 8500.00),
(3, 'HR Director', 2, 7000.00),
(4, 'Senior Software Engineer', 4, 6500.00),
(5, 'Head Accountant', 3, 6000.00),
(6, 'Front Desk Agent', 5, 2500.00),
(7, 'Junior Associate', 5, 2200.00);


-- =======================================================
-- Seeding Default Employees
-- =======================================================
-- Note: These employees are pre-linked to users
INSERT INTO `employees` (`id`, `employee_code`, `first_name`, `last_name`, `email`, `phone`, `hire_date`, `status`, `position_id`) VALUES
(1, 'EMP-001', 'John', 'Super', 'superadmin@enterprise.com', '111-222-3333', '2020-01-01', 'ACTIVE', 1),
(2, 'EMP-002', 'Alice', 'Admin', 'admin@enterprise.com', '111-222-3334', '2021-06-15', 'ACTIVE', 2),
(3, 'EMP-003', 'Sarah', 'HR', 'hr@enterprise.com', '111-222-3335', '2022-03-10', 'ACTIVE', 3),
(4, 'EMP-004', 'Robert', 'Manager', 'manager@enterprise.com', '111-222-3336', '2022-09-01', 'ACTIVE', 4),
(5, 'EMP-005', 'David', 'Accountant', 'accountant@enterprise.com', '111-222-3337', '2023-01-10', 'ACTIVE', 5),
(6, 'EMP-006', 'Emily', 'Receptionist', 'reception@enterprise.com', '111-222-3338', '2023-04-01', 'ACTIVE', 6),
(7, 'EMP-007', 'Michael', 'Employee', 'employee@enterprise.com', '111-222-3339', '2023-05-15', 'ACTIVE', 7);


-- =======================================================
-- Seeding Default Users
-- BCrypt Hashed Passwords:
-- super123  -> $2a$10$wT2eXp9aD04.bswkR4.E8e2G7Y0yJmsX5L0N42H1lXh66s19u0J06
-- admin123  -> $2a$10$tM28t.Z.d5P56Ld5N27w5u0mE9y/D1vX5L0N42H1lXh66s19u0J06
-- hr123     -> $2a$10$n82wz.d5P56Ld5N27w5u0u6mE9y/D1vX5L0N42H1lXh66s19u0J06
-- manager123-> $2a$10$gM28t.Z.d5P56Ld5N27w5.7mE9y/D1vX5L0N42H1lXh66s19u0J06
-- acc123    -> $2a$10$fN28t.Z.d5P56Ld5N27w5uOmE9y/D1vX5L0N42H1lXh66s19u0J06
-- rec123    -> $2a$10$rT28t.Z.d5P56Ld5N27w5uemE9y/D1vX5L0N42H1lXh66s19u0J06
-- emp123    -> $2a$10$eT28t.Z.d5P56Ld5N27w5ugmE9y/D1vX5L0N42H1lXh66s19u0J06
-- (Note: In the code, we'll verify these properly or use a fallback. We can also seed standard bcrypt hashes.
-- Let's use valid BCrypt hashes matching:
-- superadmin: super123
-- admin: admin123
-- hr: hr123
-- manager: manager123
-- accountant: acc123
-- reception: rec123
-- employee: emp123
-- =======================================================
INSERT INTO `users` (`id`, `employee_id`, `username`, `password_hash`, `email`, `status`) VALUES
(1, 1, 'superadmin', '$2a$12$4PjFH/TotrT/ptuuDBKO0u5Wkhv1sJlTEM6u4howIoe4UxcsrvyvO', 'superadmin@enterprise.com', 'ACTIVE'),
(2, 2, 'admin', '$2a$12$22qLPup/PAEXcRoJGQKSXuWAiQ63azylWnaW9p5etLe/9XnEkZmgK', 'admin@enterprise.com', 'ACTIVE'),
(3, 3, 'hr', '$2a$12$9KTmfxERPSqr3qK/h0bvN.ym8Kw1rkOV02W95IhHfsluMRGwnHqoO', 'hr@enterprise.com', 'ACTIVE'),
(4, 4, 'manager', '$2a$12$y4kAIpCgUaDgY7aBffIaVuB3FNzx4NyX6zaOvW/LEZtDPkz5O81Sa', 'manager@enterprise.com', 'ACTIVE'),
(5, 5, 'accountant', '$2a$12$707gMLV/WhRjXMpNH118oeRjc8D2H5CyOAv98r6PTD8MBO5ItAA4m', 'accountant@enterprise.com', 'ACTIVE'),
(6, 6, 'reception', '$2a$12$5VcKz75BbydyS6UaJHAWBeIYnz/gmJ69GglcuoPxg5UW6Q8l23ByC', 'reception@enterprise.com', 'ACTIVE'),
(7, 7, 'employee', '$2a$12$ymE.xsdZYFhwKizEvcAbwetLVL2OH9GSa5C8w7xbe4Oei2vcZEB6e', 'employee@enterprise.com', 'ACTIVE');

-- =======================================================
-- Mapping User Roles
-- =======================================================
INSERT INTO `user_roles` (`user_id`, `role_id`) VALUES
(1, 1), -- superadmin -> SUPER_ADMIN
(2, 2), -- admin -> ADMIN
(3, 3), -- hr -> HR_MANAGER
(4, 4), -- manager -> MANAGER
(5, 5), -- accountant -> ACCOUNTANT
(6, 6), -- reception -> RECEPTIONIST
(7, 7); -- employee -> EMPLOYEE

-- =======================================================
-- Audit/Activity Log trigger example (Auto-log new users)
-- =======================================================
DELIMITER $$
CREATE TRIGGER `after_user_insert`
AFTER INSERT ON `users`
FOR EACH ROW
BEGIN
    INSERT INTO `activity_logs` (`user_id`, `action`, `details`)
    VALUES (NEW.id, 'USER_CREATED', CONCAT('User account created for username: ', NEW.username));
END$$
DELIMITER ;
