package com.rajarata.bank.dao;

import com.rajarata.bank.models.Transaction;
import com.rajarata.bank.util.DatabaseConnection;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    /** Insert transaction record into a running JDBC connection (used inside atomic transfers). */
    public int insertTransaction(Connection conn, int accountId, String txnType,
                                  double amount, double balanceAfter, String description, String status) throws SQLException {
        String ref = "TXN" + System.currentTimeMillis() + (int)(Math.random()*1000);
        String q = "INSERT INTO transactions (txn_reference, account_id, txn_type, amount, balance_after, description, status) VALUES (?,?,?,?,?,?,?)";
        PreparedStatement s = conn.prepareStatement(q, Statement.RETURN_GENERATED_KEYS);
        s.setString(1, ref); s.setInt(2, accountId); s.setString(3, txnType);
        s.setDouble(4, amount); s.setDouble(5, balanceAfter);
        s.setString(6, description); s.setString(7, status);
        s.executeUpdate();
        ResultSet keys = s.getGeneratedKeys();
        return keys.next() ? keys.getInt(1) : -1;
    }

    public List<Transaction> getTransactionsByAccountId(int accountId) {
        return getTransactionsByAccountId(accountId, null, null, null);
    }

    public List<Transaction> getTransactionsByAccountId(int accountId, String typeFilter,
                                                          LocalDateTime from, LocalDateTime to) {
        List<Transaction> list = new ArrayList<>();
        // பிழை திருத்தம்: t.created_at என்பதற்குப் பதிலாக t.txn_date என மாற்றப்பட்டுள்ளது
        StringBuilder sb = new StringBuilder(
            "SELECT t.*, a.account_number, u.full_name FROM transactions t " +
            "JOIN accounts a ON t.account_id = a.account_id " +
            "JOIN users u ON a.user_id = u.user_id " +
            "WHERE t.account_id = ?");
        if (typeFilter != null && !typeFilter.isBlank()) sb.append(" AND t.txn_type = ?");
        if (from != null) sb.append(" AND t.txn_date >= ?");
        if (to   != null) sb.append(" AND t.txn_date <= ?");
        sb.append(" ORDER BY t.txn_date DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(sb.toString())) {
            int idx = 1;
            s.setInt(idx++, accountId);
            if (typeFilter != null && !typeFilter.isBlank()) s.setString(idx++, typeFilter);
            if (from != null) s.setTimestamp(idx++, Timestamp.valueOf(from));
            if (to   != null) s.setTimestamp(idx++, Timestamp.valueOf(to));
            ResultSet rs = s.executeQuery();
            while (rs.next()) list.add(mapTxn(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Transaction> getAllTransactions(LocalDateTime from, LocalDateTime to) {
        List<Transaction> list = new ArrayList<>();
        // பிழை திருத்தம்: t.created_at என்பதற்குப் பதிலாக t.txn_date என மாற்றப்பட்டுள்ளது
        StringBuilder sb = new StringBuilder(
            "SELECT t.*, a.account_number, u.full_name FROM transactions t " +
            "JOIN accounts a ON t.account_id = a.account_id " +
            "JOIN users u ON a.user_id = u.user_id WHERE 1=1");
        if (from != null) sb.append(" AND t.txn_date >= ?");
        if (to   != null) sb.append(" AND t.txn_date <= ?");
        sb.append(" ORDER BY t.txn_date DESC LIMIT 1000");
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(sb.toString())) {
            int idx = 1;
            if (from != null) s.setTimestamp(idx++, Timestamp.valueOf(from));
            if (to   != null) s.setTimestamp(idx++, Timestamp.valueOf(to));
            ResultSet rs = s.executeQuery();
            while (rs.next()) list.add(mapTxn(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Get daily withdrawal total from a given account for today */
    public double getDailyWithdrawalTotal(int accountId) {
        // பிழை திருத்தம்: created_at -> txn_date ஆகவும், SUCCESS -> COMPLETED ஆகவும் மாற்றப்பட்டுள்ளது
        String q = "SELECT COALESCE(SUM(amount),0) FROM transactions " +
                   "WHERE account_id=? AND txn_type IN ('WITHDRAWAL','TRANSFER_OUT') " +
                   "AND DATE(txn_date)=CURDATE() AND status='COMPLETED'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(q)) {
            s.setInt(1, accountId);
            ResultSet rs = s.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private Transaction mapTxn(ResultSet rs) throws SQLException {
        Transaction t = new Transaction();
        t.setTxnId(rs.getInt("txn_id"));
        t.setTxnReference(rs.getString("txn_reference"));
        t.setAccountId(rs.getInt("account_id"));
        t.setAccountNumber(rs.getString("account_number"));
        t.setOwnerName(rs.getString("full_name"));
        t.setTxnType(rs.getString("txn_type"));
        t.setAmount(rs.getBigDecimal("amount"));
        t.setBalanceAfter(rs.getBigDecimal("balance_after"));
        t.setDescription(rs.getString("description"));
        t.setStatus(rs.getString("status"));
        
        // பிழை திருத்தம்: created_at -> txn_date என மாற்றப்பட்டுள்ளது
        Timestamp ts = rs.getTimestamp("txn_date");
        if (ts != null) t.setCreatedAt(ts.toLocalDateTime());
        return t;
    }
}