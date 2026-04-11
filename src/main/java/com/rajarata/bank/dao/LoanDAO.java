package com.rajarata.bank.dao;

import com.rajarata.bank.models.Loan;
import com.rajarata.bank.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LoanDAO {

    // திருத்தம்: கணக்கீடுகளைத் தவிர்த்து நேரடியாக 'outstanding' காலத்தைப் பயன்படுத்துகிறோம்
    private static final String FULL_SELECT =
        "SELECT l.*, lt.type_name, lt.interest_rate AS lt_rate, lt.max_amount, lt.max_term_months, lt.late_penalty, " +
        "       u.full_name AS customer_name, u.email AS customer_email, " +
        "       a.account_number, " +
        "       approver.full_name AS approved_by_name " +
        "FROM loans l " +
        "JOIN loan_types lt ON l.loan_type_id = lt.loan_type_id " +
        "JOIN users u ON l.user_id = u.user_id " +
        "JOIN accounts a ON l.account_id = a.account_id " +
        "LEFT JOIN users approver ON l.approved_by = approver.user_id ";

    public int applyLoan(Loan loan) {
        String loanRef = "LN" + System.currentTimeMillis();
        String q = "INSERT INTO loans (loan_reference, user_id, account_id, loan_type_id, principal, interest_rate, " +
                   "term_months, monthly_payment, outstanding, status) " +
                   "VALUES (?,?,?,?,?,?,?,?,?,'PENDING')";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(q, Statement.RETURN_GENERATED_KEYS)) {
            
            s.setString(1, loanRef);
            s.setInt(2, loan.getUserId());
            s.setInt(3, loan.getAccountId());
            s.setInt(4, loan.getLoanTypeId());
            s.setBigDecimal(5, loan.getPrincipal());
            s.setBigDecimal(6, loan.getInterestRate());
            s.setInt(7, loan.getTermMonths());
            s.setBigDecimal(8, loan.getMonthlyEmi()); 
            s.setBigDecimal(9, loan.getPrincipal()); 

            s.executeUpdate();
            ResultSet keys = s.getGeneratedKeys();
            return keys.next() ? keys.getInt(1) : -1;
        } catch (SQLException e) { e.printStackTrace(); return -1; }
    }

    public List<Loan> getLoansByUserId(int userId) {
        return query(FULL_SELECT + "WHERE l.user_id = ? ORDER BY l.applied_date DESC", userId);
    }

    public List<Loan> getLoansByStatus(String status) {
        return query(FULL_SELECT + "WHERE l.status = ? ORDER BY l.applied_date DESC", status);
    }

    public List<Loan> getAllLoans() {
        return query(FULL_SELECT + "ORDER BY l.applied_date DESC", null);
    }

    public Loan getLoanById(int loanId) {
        List<Loan> list = query(FULL_SELECT + "WHERE l.loan_id = ?", loanId);
        return list.isEmpty() ? null : list.get(0);
    }

    public boolean updateLoanStatus(int loanId, String status, int approvedBy) {
        String q = "UPDATE loans SET status=?, approved_by=?, approved_date=NOW() WHERE loan_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(q)) {
            s.setString(1, status); s.setInt(2, approvedBy); s.setInt(3, loanId);
            return s.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    private List<Loan> query(String sql, Object param) {
        List<Loan> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(sql)) {
            if (param != null) {
                if (param instanceof Integer) s.setInt(1, (Integer) param);
                else s.setString(1, param.toString());
            }
            ResultSet rs = s.executeQuery();
            while (rs.next()) list.add(mapLoan(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    private Loan mapLoan(ResultSet rs) throws SQLException {
        Loan l = new Loan();
        l.setLoanId(rs.getInt("loan_id"));
        l.setUserId(rs.getInt("user_id"));
        l.setCustomerName(rs.getString("customer_name"));
        l.setCustomerEmail(rs.getString("customer_email"));
        l.setAccountId(rs.getInt("account_id"));
        l.setAccountNumber(rs.getString("account_number"));
        l.setLoanTypeId(rs.getInt("loan_type_id"));
        l.setLoanType(rs.getString("type_name"));
        l.setPrincipal(rs.getBigDecimal("principal"));
        l.setInterestRate(rs.getBigDecimal("interest_rate"));
        l.setTermMonths(rs.getInt("term_months"));
        
        l.setMonthlyEmi(rs.getBigDecimal("monthly_payment"));
        
        // Null values கையாளுதல் (Safe handling)
        java.math.BigDecimal out = rs.getBigDecimal("outstanding");
        l.setRemainingBalance(out != null ? out : l.getPrincipal());
        
        java.math.BigDecimal paid = rs.getBigDecimal("amount_paid");
        l.setAmountPaid(paid != null ? paid : java.math.BigDecimal.ZERO);
        
        l.setStatus(rs.getString("status"));
        
        Timestamp applied = rs.getTimestamp("applied_date");
        if (applied != null) l.setAppliedDate(applied.toLocalDateTime());
        
        Timestamp approved = rs.getTimestamp("approved_date");
        if (approved != null) l.setApprovedDate(approved.toLocalDateTime());
        
        l.setApprovedByName(rs.getString("approved_by_name"));
        return l;
    }
}