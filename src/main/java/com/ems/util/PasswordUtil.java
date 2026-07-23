package com.ems.util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {

    /**
     * Hashes a plain text password using BCrypt.
     * @param password The plain text password.
     * @return The hashed password.
     */
    public static String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(12));
    }

    /**
     * Verifies a plain text password against a BCrypt hash.
     * @param password The plain text password.
     * @param hashedPassword The hashed password.
     * @return True if they match, false otherwise.
     */
    public static boolean checkPassword(String password, String hashedPassword) {
        try {
            if (hashedPassword == null || !hashedPassword.startsWith("$2a$")) {
                return false;
            }
            return BCrypt.checkpw(password, hashedPassword);
        } catch (Exception e) {
            System.err.println("Password verification error: " + e.getMessage());
            return false;
        }
    }
}
