package com.rajarata.bank.service;

import com.rajarata.bank.dao.AuditLogDAO;
import com.rajarata.bank.dao.UserDAO;
import com.rajarata.bank.models.User;
import org.mindrot.jbcrypt.BCrypt;
import java.time.LocalDateTime;

public class AuthService {
    private final UserDAO userDAO = new UserDAO();
    private final AuditLogDAO audit = new AuditLogDAO();

    /**
     * Authenticates user. Returns non-null User on success, null on failure.
     * Also handles lockout logic and audit logging.
     */
    public User login(String email, String password, String role) {
        User user = userDAO.getUserByEmailAndRole(email, role);

        if (user == null) {
            audit.log(0, "LOGIN_FAILED", "Email: " + email + " | Role: " + role + " | Reason: User not found", "FAILURE");
            return null;
        }

        // Check lockout
        if (user.getLockedUntil() != null && LocalDateTime.now().isBefore(user.getLockedUntil())) {
            audit.log(user.getUserId(), "LOGIN_BLOCKED", "Account locked until " + user.getLockedUntil(), "WARNING");
            return null;
        }

        // Check active
        if (!user.isActive()) {
            audit.log(user.getUserId(), "LOGIN_FAILED", "Account is deactivated", "FAILURE");
            return null;
        }

        // Verify password
        if (!BCrypt.checkpw(password, user.getPasswordHash())) {
            userDAO.incrementFailedAttempts(email);
            audit.log(user.getUserId(), "LOGIN_FAILED",
                      "Wrong password. Attempt #" + (user.getFailedAttempts() + 1), "FAILURE");
            return null;
        }

        // Success — reset lockout counter
        userDAO.resetFailedAttempts(email);
        audit.log(user.getUserId(), "LOGIN_SUCCESS", "Role: " + role, "SUCCESS");
        return user;
    }

    /** Re-hash and update password */
    public boolean changePassword(int userId, String currentPassword, String newPassword) {
        User user = userDAO.getUserById(userId);
        if (user == null) return false;
        if (!BCrypt.checkpw(currentPassword, user.getPasswordHash())) return false;
        if (!isPasswordStrong(newPassword)) return false;
        String hash = BCrypt.hashpw(newPassword, BCrypt.gensalt(12));
        return userDAO.updatePassword(userId, hash);
    }

    public boolean isPasswordStrong(String password) {
        // Must have 8+ chars, uppercase, lowercase, digit, special char
        return password != null && password.length() >= 8
            && password.matches(".*[A-Z].*")
            && password.matches(".*[a-z].*")
            && password.matches(".*\\d.*")
            && password.matches(".*[^A-Za-z0-9].*");
    }

    public String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(12));
    }
}