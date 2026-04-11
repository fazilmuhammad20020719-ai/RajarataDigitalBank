package com.rajarata.bank.dao;

import com.rajarata.bank.models.Notification;
import com.rajarata.bank.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO {

    public void send(int userId, String title, String message) {
        String q = "INSERT INTO notifications (user_id, title, message) VALUES (?,?,?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(q)) {
            s.setInt(1, userId); s.setString(2, title); s.setString(3, message);
            s.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public List<Notification> getByUserId(int userId) {
        List<Notification> list = new ArrayList<>();
        String q = "SELECT * FROM notifications WHERE user_id = ? ORDER BY created_at DESC LIMIT 50";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(q)) {
            s.setInt(1, userId);
            ResultSet rs = s.executeQuery();
            while (rs.next()) {
                Notification n = new Notification();
                n.setNotifId(rs.getInt("notif_id"));
                n.setUserId(rs.getInt("user_id"));
                n.setTitle(rs.getString("title"));
                n.setMessage(rs.getString("message"));
                n.setRead(rs.getBoolean("is_read"));
                Timestamp ts = rs.getTimestamp("created_at");
                if (ts != null) n.setCreatedAt(ts.toLocalDateTime());
                list.add(n);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int countUnread(int userId) {
        String q = "SELECT COUNT(*) FROM notifications WHERE user_id=? AND is_read=FALSE";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(q)) {
            s.setInt(1, userId);
            ResultSet rs = s.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public void markAllRead(int userId) {
        String q = "UPDATE notifications SET is_read=TRUE WHERE user_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(q)) {
            s.setInt(1, userId); s.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }
}
