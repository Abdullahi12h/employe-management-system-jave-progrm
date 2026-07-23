package com.ems.util;

import java.io.*;

public class SystemBackupUtil {

    /**
     * Backs up the employee_management database to an SQL file.
     * 
     * @param backupFile The destination file.
     * @return True if successful, false otherwise.
     */
    public static boolean backupDatabase(File backupFile) {
        String dbName = "employee_management";
        String dbUser = "root";
        
        // Command to execute
        // mysqldump -u root employee_management -r filepath
        ProcessBuilder pb = new ProcessBuilder(
            "mysqldump",
            "-u" + dbUser,
            dbName,
            "-r", backupFile.getAbsolutePath()
        );

        try {
            Process process = pb.start();
            int exitCode = process.waitFor();
            if (exitCode == 0) {
                System.out.println("Database backup created successfully: " + backupFile.getAbsolutePath());
                return true;
            } else {
                // Read error stream
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getErrorStream()))) {
                    String line;
                    System.err.println("mysqldump errors:");
                    while ((line = reader.readLine()) != null) {
                        System.err.println(line);
                    }
                }
                return false;
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("Database backup failed: " + e.getMessage());
            // Fallback: copy a template or print error
            return false;
        }
    }

    /**
     * Restores the employee_management database from an SQL file.
     * 
     * @param restoreFile The source SQL file.
     * @return True if successful, false otherwise.
     */
    public static boolean restoreDatabase(File restoreFile) {
        String dbName = "employee_management";
        String dbUser = "root";

        ProcessBuilder pb = new ProcessBuilder(
            "mysql",
            "-u" + dbUser,
            dbName
        );

        try {
            // Redirect input from the file
            pb.redirectInput(restoreFile);
            Process process = pb.start();
            int exitCode = process.waitFor();
            if (exitCode == 0) {
                System.out.println("Database restored successfully from: " + restoreFile.getAbsolutePath());
                return true;
            } else {
                // Read error stream
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getErrorStream()))) {
                    String line;
                    System.err.println("mysql restore errors:");
                    while ((line = reader.readLine()) != null) {
                        System.err.println(line);
                    }
                }
                return false;
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("Database restore failed: " + e.getMessage());
            return false;
        }
    }
}
