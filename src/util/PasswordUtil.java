package util;

import java.security.MessageDigest;

public class PasswordUtil {
    public static String hashPassword(String password) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256"); // Use "SHA-512" or bcrypt for stronger security
        byte[] hashBytes = md.digest(password.getBytes("UTF-8"));

        // Convert to hex
        StringBuilder hexString = new StringBuilder();
        for (byte b : hashBytes) {
            hexString.append(String.format("%02x", b));
        }
        return hexString.toString();
    }
}
