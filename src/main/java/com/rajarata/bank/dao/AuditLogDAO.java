package com.rajarata.bank.dao;

import com.rajarata.bank.models.AuditLog;
import com.rajarata.bank.util.DatabaseConnection;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AuditLogDAO {

    public void log(int userId, String action, String details, String status) {
        // மாற்றம் 1: audit_logs என்பது audit_log என மாற்றப்பட்டுள்ளது
        String q = "INSERT INTO audit_log (user_id, action, details, status) VALUES (?,?,?,?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(q)) {
            if (userId > 0) s.setInt(1, userId); else s.setNull(1, Types.INTEGER);
            s.setString(2, action); s.setString(3, details); s.setString(4, status);
            s.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public List<AuditLog> getAll(LocalDateTime from, LocalDateTime to, String statusFilter) {
        List<AuditLog> list = new ArrayList<>();
        // மாற்றம் 2: audit_logs என்பது audit_log என மாற்றப்பட்டுள்ளது
        StringBuilder sb = new StringBuilder(
            "SELECT al.*, u.full_name FROM audit_log al LEFT JOIN users u ON al.user_id = u.user_id WHERE 1=1");
        if (from != null) sb.append(" AND al.logged_at >= ?");
        if (to   != null) sb.append(" AND al.logged_at <= ?");
        if (statusFilter != null && !statusFilter.isBlank()) sb.append(" AND al.status = ?");
        sb.append(" ORDER BY al.logged_at DESC LIMIT 500");
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(sb.toString())) {
            int idx = 1;
            if (from != null) s.setTimestamp(idx++, Timestamp.valueOf(from));
            if (to   != null) s.setTimestamp(idx++, Timestamp.valueOf(to));
            if (statusFilter != null && !statusFilter.isBlank()) s.setString(idx++, statusFilter);
            ResultSet rs = s.executeQuery();
            while (rs.next()) {
                AuditLog a = new AuditLog();
                a.setLogId(rs.getInt("log_id"));
                a.setUserId(rs.getInt("user_id"));
                a.setAction(rs.getString("action"));
                a.setDetails(rs.getString("details"));
                a.setStatus(rs.getString("status"));
                Timestamp ts = rs.getTimestamp("logged_at");
                if (ts != null) a.setLoggedAt(ts.toLocalDateTime());
                list.add(a);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int countByStatus(String status) {
        // மாற்றம் 3: audit_logs என்பது audit_log என மாற்றப்பட்டுள்ளது
        String q = "SELECT COUNT(*) FROM audit_log WHERE status=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(q)) {
            s.setString(1, status);
            ResultSet rs = s.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
}