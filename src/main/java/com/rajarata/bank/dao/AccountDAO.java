package com.rajarata.bank.dao;

import com.rajarata.bank.models.Account;
import com.rajarata.bank.util.DatabaseConnection;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {

    public List<Account> getAccountsByUserId(int userId) {
        List<Account> list = new ArrayList<>();
        // பிழை திருத்தம்: daily_withdrawal_limit என்பது withdrawal_limit_day என மாற்றப்பட்டுள்ளது
        String q = "SELECT a.*, at.type_name, at.min_balance, at.overdraft_limit, at.withdrawal_limit_day, u.full_name " +
                   "FROM accounts a " +
                   "JOIN account_types at ON a.type_id = at.type_id " +
                   "JOIN users u ON a.user_id = u.user_id " +
                   "WHERE a.user_id = ? AND a.is_active = 1 ORDER BY a.opened_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(q)) {
            s.setInt(1, userId);
            ResultSet rs = s.executeQuery();
            while (rs.next()) list.add(mapAccount(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Account getAccountByNumber(String accNumber) {
        String q = "SELECT a.*, at.type_name, at.min_balance, at.overdraft_limit, at.withdrawal_limit_day, u.full_name " +
                   "FROM accounts a " +
                   "JOIN account_types at ON a.type_id = at.type_id " +
                   "JOIN users u ON a.user_id = u.user_id " +
                   "WHERE a.account_number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(q)) {
            s.setString(1, accNumber);
            ResultSet rs = s.executeQuery();
            if (rs.next()) return mapAccount(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public Account getAccountById(int accountId) {
        String q = "SELECT a.*, at.type_name, at.min_balance, at.overdraft_limit, at.withdrawal_limit_day, u.full_name " +
                   "FROM accounts a " +
                   "JOIN account_types at ON a.type_id = at.type_id " +
                   "JOIN users u ON a.user_id = u.user_id " +
                   "WHERE a.account_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(q)) {
            s.setInt(1, accountId);
            ResultSet rs = s.executeQuery();
            if (rs.next()) return mapAccount(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<Account> getAllAccounts() {
        List<Account> list = new ArrayList<>();
        String q = "SELECT a.*, at.type_name, at.min_balance, at.overdraft_limit, at.withdrawal_limit_day, u.full_name " +
                   "FROM accounts a " +
                   "JOIN account_types at ON a.type_id = at.type_id " +
                   "JOIN users u ON a.user_id = u.user_id " +
                   "ORDER BY a.opened_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(q)) {
            ResultSet rs = s.executeQuery();
            while (rs.next()) list.add(mapAccount(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int openAccount(int userId, int typeId, double initialDeposit, LocalDate maturityDate) {
        String gen = "RDB" + System.currentTimeMillis();
        String q = "INSERT INTO accounts (account_number, user_id, type_id, balance, maturity_date, interest_rate) " +
                   "VALUES (?,?,?,?,?, (SELECT interest_rate FROM account_types WHERE type_id = ?))";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(q, Statement.RETURN_GENERATED_KEYS)) {
            s.setString(1, gen);
            s.setInt(2, userId);
            s.setInt(3, typeId);
            s.setDouble(4, initialDeposit);
            if (maturityDate != null) s.setDate(5, Date.valueOf(maturityDate));
            else s.setNull(5, Types.DATE);
            s.setInt(6, typeId);
            s.executeUpdate();
            ResultSet keys = s.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    public boolean updateBalance(int accountId, double newBalance, Connection conn) throws SQLException {
        String q = "UPDATE accounts SET balance=? WHERE account_id=?";
        PreparedStatement s = conn.prepareStatement(q);
        s.setDouble(1, newBalance);  s.setInt(2, accountId);
        return s.executeUpdate() > 0;
    }

    public Account getAccountByUserId(int userId) {
        List<Account> list = getAccountsByUserId(userId);
        return list.isEmpty() ? null : list.get(0);
    }

    // ---- helper -----
    private Account mapAccount(ResultSet rs) throws SQLException {
        Account a = new Account();
        a.setAccountId(rs.getInt("account_id"));
        a.setAccountNumber(rs.getString("account_number"));
        a.setUserId(rs.getInt("user_id"));
        a.setOwnerName(rs.getString("full_name"));
        a.setTypeId(rs.getInt("type_id"));
        a.setAccountType(rs.getString("type_name"));
        a.setBalance(rs.getBigDecimal("balance"));

        boolean isActive = rs.getBoolean("is_active");
        a.setStatus(isActive ? "ACTIVE" : "CLOSED");

        Date mat = rs.getDate("maturity_date");
        if (mat != null) a.setMaturityDate(mat.toLocalDate());
        Timestamp opened = rs.getTimestamp("opened_date");
        if (opened != null) a.setOpenedDate(opened.toLocalDateTime());

        a.setInterestRate(rs.getBigDecimal("interest_rate"));
        a.setMinBalance(rs.getBigDecimal("min_balance"));
        a.setOverdraftLimit(rs.getBigDecimal("overdraft_limit"));
        
        // பிழை திருத்தம்: withdrawal_limit_day என மாற்றப்பட்டுள்ளது
        a.setDailyWithdrawalLimit(rs.getBigDecimal("withdrawal_limit_day"));
        
        return a;
    }
}