package com.ems;

import com.ems.model.User;
import com.ems.ui.LoginFrame;
import com.ems.util.DatabaseConnection;
import com.ems.util.DatabaseSeeder;
import com.formdev.flatlaf.FlatDarkLaf;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeManagementSystem {

    private static User currentUser;
    private static List<String> currentPermissions = new ArrayList<>();

    public static void main(String[] args) {
        // 1. Setup look and feel (FlatLaf Dark Theme)
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
        } catch (Exception ex) {
            System.err.println("Failed to initialize FlatLaf Look and Feel: " + ex.getMessage());
        }

        // 2. Initialize Database & Seeding
        System.out.println("Verifying database schema and seeding...");
        DatabaseSeeder.initializeDatabase();

        // 3. Launch Login Frame on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static List<String> getCurrentPermissions() {
        return currentPermissions;
    }

    public static void setCurrentPermissions(List<String> permissions) {
        if (permissions != null) {
            currentPermissions = permissions;
        } else {
            currentPermissions.clear();
        }
    }

    public static boolean hasPermission(String permission) {
        return currentPermissions.contains(permission);
    }
}
