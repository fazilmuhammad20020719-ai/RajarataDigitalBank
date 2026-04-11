package com.rajarata.bank.dao;

import com.rajarata.bank.models.User;
import com.rajarata.bank.util.DatabaseConnection;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    private static final int MAX_FAILED = 5;
    private static final int LOCK_MINUTES = 15;

    public User getUserByEmailAndRole(String email, String roleName) {
        int roleId = roleNameToId(roleName);
        String q = "SELECT * FROM users WHERE email = ? AND role_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(q)) {
            s.setString(1, email); s.setInt(2, roleId);
            ResultSet rs = s.executeQuery();
            if (rs.next()) return mapUser(rs, roleName);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public User getUserByEmail(String email) {
        String q = "SELECT u.*, r.role_name FROM users u JOIN roles r ON u.role_id=r.role_id WHERE u.email=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(q)) {
            s.setString(1, email);
            ResultSet rs = s.executeQuery();
            if (rs.next()) return mapUser(rs, rs.getString("role_name"));
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public User getUserById(int userId) {
        String q = "SELECT u.*, r.role_name FROM users u JOIN roles r ON u.role_id=r.role_id WHERE u.user_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(q)) {
            s.setInt(1, userId);
            ResultSet rs = s.executeQuery();
            if (rs.next()) return mapUser(rs, rs.getString("role_name"));
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean registerUser(User user) {
        String q = "INSERT INTO users (full_name, email, phone, nic_number, address, password_hash, role_id) VALUES (?,?,?,?,?,?,1)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(q)) {
            s.setString(1, user.getFullName());
            s.setString(2, user.getEmail());
            s.setString(3, user.getPhone());
            s.setString(4, user.getNic());
            s.setString(5, user.getAddress());
            s.setString(6, user.getPasswordHash());
            return s.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean emailExists(String email) {
        String q = "SELECT 1 FROM users WHERE email = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(q)) {
            s.setString(1, email);
            return s.executeQuery().next();
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean nicExists(String nic) {
        String q = "SELECT 1 FROM users WHERE nic_number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(q)) {
            s.setString(1, nic);
            return s.executeQuery().next();
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean phoneExists(String phone) {
        String q = "SELECT 1 FROM users WHERE phone = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(q)) {
            s.setString(1, phone);
            return s.executeQuery().next();
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public void incrementFailedAttempts(String email) {
        // மாற்றம் 1: failed_attempts என்பது failed_logins என மாற்றப்பட்டுள்ளது
        String q = "UPDATE users SET failed_logins = failed_logins + 1, " +
                   "locked_until = CASE WHEN failed_logins+1 >= ? THEN DATE_ADD(NOW(), INTERVAL ? MINUTE) ELSE locked_until END " +
                   "WHERE email = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(q)) {
            s.setInt(1, MAX_FAILED); s.setInt(2, LOCK_MINUTES); s.setString(3, email);
            s.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void resetFailedAttempts(String email) {
        // மாற்றம் 2: failed_attempts என்பது failed_logins என மாற்றப்பட்டுள்ளது
        String q = "UPDATE users SET failed_logins=0, locked_until=NULL WHERE email=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(q)) {
            s.setString(1, email); s.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public boolean updateProfile(User user) {
        String q = "UPDATE users SET full_name=?, phone=?, nic_number=?, address=? WHERE user_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(q)) {
            s.setString(1, user.getFullName()); s.setString(2, user.getPhone());
            s.setString(3, user.getNic());      s.setString(4, user.getAddress());
            s.setInt(5, user.getUserId());
            return s.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean updatePassword(int userId, String newHash) {
        String q = "UPDATE users SET password_hash=? WHERE user_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(q)) {
            s.setString(1, newHash); s.setInt(2, userId);
            return s.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        String q = "SELECT u.*, r.role_name FROM users u JOIN roles r ON u.role_id=r.role_id ORDER BY u.created_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(q)) {
            ResultSet rs = s.executeQuery();
            while (rs.next()) list.add(mapUser(rs, rs.getString("role_name")));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean setUserActive(int userId, boolean active) {
        String q = "UPDATE users SET is_active=? WHERE user_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(q)) {
            s.setBoolean(1, active); s.setInt(2, userId);
            return s.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean createStaff(User user) {
        String q = "INSERT INTO users (full_name, email, phone, nic_number, address, password_hash, role_id) VALUES (?,?,?,?,?,?,2)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(q)) {
            s.setString(1, user.getFullName()); s.setString(2, user.getEmail());
            s.setString(3, user.getPhone());    s.setString(4, user.getNic());
            s.setString(5, user.getAddress());  s.setString(6, user.getPasswordHash());
            return s.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // ---- helpers ----
    private int roleNameToId(String roleName) {
        if ("Staff".equalsIgnoreCase(roleName))         return 2;
        if ("Administrator".equalsIgnoreCase(roleName) || "ADMIN".equalsIgnoreCase(roleName)) return 3;
        return 1;
    }

    private User mapUser(ResultSet rs, String roleName) throws SQLException {
        User u = new User();
        u.setUserId(rs.getInt("user_id"));
        u.setFullName(rs.getString("full_name"));
        u.setEmail(rs.getString("email"));
        u.setPhone(rs.getString("phone"));
        u.setNic(rs.getString("nic_number"));
        u.setAddress(rs.getString("address"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setRole(roleName);
        u.setActive(rs.getBoolean("is_active"));
        
        // மாற்றம் 3: failed_attempts என்பது failed_logins என மாற்றப்பட்டுள்ளது
        u.setFailedAttempts(rs.getInt("failed_logins"));
        
        Timestamp lock = rs.getTimestamp("locked_until");
        if (lock != null) u.setLockedUntil(lock.toLocalDateTime());
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) u.setCreatedAt(created.toLocalDateTime());
        return u;
    }
}