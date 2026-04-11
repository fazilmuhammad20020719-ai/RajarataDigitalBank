package com.rajarata.bank.service;

import com.rajarata.bank.dao.AccountDAO;
import com.rajarata.bank.dao.AuditLogDAO;
import com.rajarata.bank.dao.LoanDAO;
import com.rajarata.bank.dao.NotificationDAO;
import com.rajarata.bank.dao.TransactionDAO;
import com.rajarata.bank.models.Account;
import com.rajarata.bank.models.Loan;
import com.rajarata.bank.util.DatabaseConnection;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LoanService {

    private final LoanDAO         loanDAO    = new LoanDAO();
    private final AccountDAO      accountDAO = new AccountDAO();
    private final TransactionDAO  txnDAO     = new TransactionDAO();
    private final NotificationDAO notifDAO   = new NotificationDAO();
    private final AuditLogDAO     audit      = new AuditLogDAO();

    public static final Object[][] LOAN_TYPES = {
        {1, "PERSONAL",  12.00, 1_000_000.0,   60, 2.00},
        {2, "HOME",       8.50, 50_000_000.0,  360, 1.50},
        {3, "VEHICLE",   10.00, 5_000_000.0,   84, 2.00},
        {4, "EDUCATION",  7.00, 2_000_000.0,  120, 1.00},
        {5, "BUSINESS",  11.00, 10_000_000.0,   84, 2.50}
    };

    public BigDecimal calculateEMI(double principal, double annualRate, int termMonths) {
        double monthlyRate = annualRate / 100.0 / 12.0;
        if (monthlyRate == 0) return BigDecimal.valueOf(principal / termMonths);
        double factor = Math.pow(1 + monthlyRate, termMonths);
        double emi = principal * monthlyRate * factor / (factor - 1);
        return BigDecimal.valueOf(emi).setScale(2, RoundingMode.HALF_UP);
    }

    public List<Map<String,String>> generateSchedule(double principal, double annualRate, int termMonths) {
        List<Map<String,String>> schedule = new ArrayList<>();
        double monthlyRate = annualRate / 100.0 / 12.0;
        double emi = calculateEMI(principal, annualRate, termMonths).doubleValue();
        double balance = principal;

        for (int i = 1; i <= termMonths; i++) {
            double interest = balance * monthlyRate;
            double principalPart = emi - interest;
            balance -= principalPart;
            if (balance < 0) balance = 0;

            Map<String,String> row = new LinkedHashMap<>();
            row.put("Month",     String.valueOf(i));
            row.put("EMI",       String.format("%.2f", emi));
            row.put("Interest",  String.format("%.2f", interest));
            row.put("Principal", String.format("%.2f", principalPart));
            row.put("Balance",   String.format("%.2f", balance));
            schedule.add(row);
        }
        return schedule;
    }

    public String applyForLoan(int userId, int accountId, int loanTypeId,
                                double principal, int termMonths, String purpose) {
        Object[] typeInfo = getLoanTypeById(loanTypeId);
        if (typeInfo == null) return "Invalid loan type.";
        double rate   = (double) typeInfo[2];
        double maxAmt = (double) typeInfo[3];
        int    maxMon = (int)    typeInfo[4];

        if (principal <= 0 || principal > maxAmt)
            return "Loan amount must be between Rs. 1 and Rs. " + String.format("%.0f", maxAmt);
        if (termMonths <= 0 || termMonths > maxMon)
            return "Term must be between 1 and " + maxMon + " months.";

        BigDecimal emi = calculateEMI(principal, rate, termMonths);

        Loan loan = new Loan();
        loan.setUserId(userId);
        loan.setAccountId(accountId);
        loan.setLoanTypeId(loanTypeId);
        loan.setPrincipal(BigDecimal.valueOf(principal));
        loan.setInterestRate(BigDecimal.valueOf(rate));
        loan.setTermMonths(termMonths);
        loan.setMonthlyEmi(emi);
        loan.setPurpose(purpose);

        int loanId = loanDAO.applyLoan(loan);
        if (loanId < 0) return "Failed to submit loan application.";

        notifDAO.send(userId, "Loan Application Submitted",
            "Your " + typeInfo[1] + " loan application for Rs. " + String.format("%.2f", principal) + " is under review.");
        audit.log(userId, "LOAN_APPLIED", "Type: " + typeInfo[1] + " | Amount: " + principal, "SUCCESS");
        return "SUCCESS";
    }

    /** Administrator / Staff processes a loan */
    public String processLoan(int loanId, String decision, int staffUserId) {
        Loan loan = loanDAO.getLoanById(loanId);
        if (loan == null) return "Loan not found.";
        if (!"PENDING".equals(loan.getStatus())) return "Loan is already processed.";

        String newStatus;
        if ("APPROVE".equalsIgnoreCase(decision)) {
            try (Connection conn = DatabaseConnection.getConnection()) {
                conn.setAutoCommit(false);
                Account acc = accountDAO.getAccountById(loan.getAccountId());
                
                // Account ஆக்டிவாக உள்ளதா எனச் சரிபார்த்தல்
                if (acc == null || !"ACTIVE".equals(acc.getStatus())) {
                    conn.rollback(); return "Target account is not active.";
                }

                // 1. அக்கவுண்ட் பேலன்ஸை அப்டேட் செய்தல்
                double newBal = acc.getBalance().doubleValue() + loan.getPrincipal().doubleValue();
                accountDAO.updateBalance(loan.getAccountId(), newBal, conn);

                // 2. பணப் பரிமாற்றத்தை (Transaction) பதிவு செய்தல்
                // மாற்றம்: SUCCESS என்பதற்கு பதிலாக COMPLETED பயன்படுத்தப்பட்டுள்ளது
                txnDAO.insertTransaction(conn, loan.getAccountId(), "LOAN_DISBURSEMENT",
                    loan.getPrincipal().doubleValue(), newBal,
                    "Loan Approved & Disbursed — Loan #" + loanId, "COMPLETED");

                conn.commit();
                // மாற்றம்: ACTIVE என்பதற்கு பதிலாக DISBURSED (டேஷ்போர்டுக்காக)
                newStatus = "DISBURSED"; 
                
            } catch (Exception e) { 
                e.printStackTrace(); 
                return "Disbursement failed: " + e.getMessage(); 
            }
        } else {
            newStatus = "REJECTED";
        }

        // லோன் ஸ்டேட்டஸை அப்டேட் செய்தல்
        loanDAO.updateLoanStatus(loanId, newStatus, staffUserId);
        
        notifDAO.send(loan.getUserId(), "Loan Application Update",
            "Your " + loan.getLoanType() + " loan application #" + loanId + " has been " + newStatus.toLowerCase() + ".");
        
        audit.log(staffUserId, "LOAN_PROCESS", "Loan #" + loanId + " set to " + newStatus, "SUCCESS");
        return "SUCCESS";
    }

    public List<Loan> getMyLoans(int userId)          { return loanDAO.getLoansByUserId(userId); }
    public List<Loan> getPendingLoans()                { return loanDAO.getLoansByStatus("PENDING"); }
    public List<Loan> getAllLoans()                     { return loanDAO.getAllLoans(); }

    private Object[] getLoanTypeById(int id) {
        for (Object[] t : LOAN_TYPES) if ((int)t[0] == id) return t;
        return null;
    }
}