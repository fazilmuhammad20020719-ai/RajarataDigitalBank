package com.rajarata.bank.dao;

import com.rajarata.bank.util.DatabaseConnection;
import java.math.BigDecimal;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class AdminDAO {

    /** * அட்மின் டேஷ்போர்டிற்குத் தேவையான அனைத்து புள்ளிவிபரங்களையும் 
     * ஒரே நேரத்தில் எடுத்து வரும் மெத்தட்.
     */
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            
            // 1. மொத்த கஸ்டமர்கள் (Role ID 1 மற்றும் Active நிலையில் உள்ளவர்கள்)
            String q1 = "SELECT COUNT(*) FROM users WHERE role_id = 1 AND is_active = 1";
            try (PreparedStatement s1 = conn.prepareStatement(q1); ResultSet rs1 = s1.executeQuery()) {
                if (rs1.next()) stats.put("totalUsers", rs1.getInt(1));
            }

            // 2. வங்கியில் உள்ள மொத்த வைப்புத்தொகை (Active அக்கவுண்ட்கள் மட்டும்)
            String q2 = "SELECT SUM(balance) FROM accounts WHERE is_active = 1";
            try (PreparedStatement s2 = conn.prepareStatement(q2); ResultSet rs2 = s2.executeQuery()) {
                if (rs2.next()) {
                    BigDecimal total = rs2.getBigDecimal(1);
                    stats.put("totalDeposits", total != null ? total : BigDecimal.ZERO);
                }
            }

            // 3. அப்ரூவலுக்காகக் காத்திருக்கும் லோன்கள் (PENDING)
            String q3 = "SELECT COUNT(*) FROM loans WHERE status = 'PENDING'";
            try (PreparedStatement s3 = conn.prepareStatement(q3); ResultSet rs3 = s3.executeQuery()) {
                if (rs3.next()) stats.put("pendingLoans", rs3.getInt(1));
            }

            // 4. இன்றைய மொத்த ட்ரான்ஸாக்‌ஷன்கள்
            String q4 = "SELECT COUNT(*) FROM transactions WHERE DATE(txn_date) = CURDATE()";
            try (PreparedStatement s4 = conn.prepareStatement(q4); ResultSet rs4 = s4.executeQuery()) {
                if (rs4.next()) stats.put("todayTransactions", rs4.getInt(1));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return stats;
    }
}