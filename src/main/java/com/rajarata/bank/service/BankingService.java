package com.rajarata.bank.service;

import com.rajarata.bank.dao.AccountDAO;
import com.rajarata.bank.dao.AuditLogDAO;
import com.rajarata.bank.dao.NotificationDAO;
import com.rajarata.bank.dao.TransactionDAO;
import com.rajarata.bank.models.Account;
import com.rajarata.bank.models.Transaction;
import com.rajarata.bank.util.DatabaseConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Core banking operations: deposit, withdrawal, transfer, account opening,
 * monthly statement generation.  All fund-movement methods are ACID-safe
 * because they run inside a single JDBC transaction.
 */
public class BankingService {

    private final AccountDAO     accountDAO     = new AccountDAO();
    private final TransactionDAO txnDAO         = new TransactionDAO();
    private final NotificationDAO notifDAO      = new NotificationDAO();
    private final AuditLogDAO    audit          = new AuditLogDAO();

    // ---------------------------------------------------------------
    // OPEN A NEW ACCOUNT
    // ---------------------------------------------------------------
    /**
     * @param typeId  1=Savings, 2=Checking, 3=Student, 4=FixedDeposit
     * @param months  Only used for Fixed Deposit (maturity)
     */
    public String openAccount(int userId, int typeId, double initialDeposit, int months) {
        if (typeId == 4 && initialDeposit < 5000)
            return "Fixed Deposit requires a minimum opening deposit of Rs. 5,000.";
        if (typeId == 1 && initialDeposit < 1000)
            return "Savings Account requires a minimum opening deposit of Rs. 1,000.";

        LocalDate maturity = (typeId == 4) ? LocalDate.now().plusMonths(months) : null;
        int accountId = accountDAO.openAccount(userId, typeId, initialDeposit, maturity);
        if (accountId < 0) return "Failed to open account. Please try again.";

        // Record opening deposit as a transaction
        if (initialDeposit > 0) {
            try (Connection conn = DatabaseConnection.getConnection()) {
                conn.setAutoCommit(true);
                // மாற்றம்: SUCCESS என்பதற்கு பதிலாக COMPLETED என மாற்றப்பட்டுள்ளது
                txnDAO.insertTransaction(conn, accountId, "DEPOSIT",
                    initialDeposit, initialDeposit, "Initial deposit on account opening", "COMPLETED");
            } catch (Exception e) { e.printStackTrace(); }
        }

        String[] typeNames = {"","Savings","Checking","Student","Fixed Deposit"};
        notifDAO.send(userId, "Account Opened",
            typeNames[typeId] + " Account successfully opened with initial balance of Rs. " + String.format("%.2f", initialDeposit));
        audit.log(userId, "ACCOUNT_OPENED", "Type: " + typeNames[typeId] + " | Deposit: " + initialDeposit, "SUCCESS");
        return "SUCCESS"; // UI-க்காக இது SUCCESS என்றே இருக்க வேண்டும்
    }

    // ---------------------------------------------------------------
    // DEPOSIT
    // ---------------------------------------------------------------
    public String deposit(int accountId, double amount, String description) {
        if (amount <= 0) return "Deposit amount must be greater than zero.";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            Account acc = accountDAO.getAccountById(accountId);
            if (acc == null || !"ACTIVE".equals(acc.getStatus())) {
                conn.rollback(); return "Account not found or not active.";
            }
            double newBalance = acc.getBalance().doubleValue() + amount;
            accountDAO.updateBalance(accountId, newBalance, conn);
            
            // மாற்றம்: SUCCESS என்பதற்கு பதிலாக COMPLETED என மாற்றப்பட்டுள்ளது
            txnDAO.insertTransaction(conn, accountId, "DEPOSIT", amount, newBalance,
                description == null ? "Deposit" : description, "COMPLETED");
                
            conn.commit();

            notifDAO.send(acc.getUserId(), "Deposit Successful",
                "Rs. " + String.format("%.2f", amount) + " deposited to " + acc.getAccountNumber() +
                ". Balance: Rs. " + String.format("%.2f", newBalance));
            audit.log(acc.getUserId(), "DEPOSIT", "Account: " + acc.getAccountNumber() + " | Amount: " + amount, "SUCCESS");
            return "SUCCESS";
        } catch (Exception e) {
            e.printStackTrace(); return "Transaction failed: " + e.getMessage();
        }
    }

    // ---------------------------------------------------------------
    // WITHDRAWAL
    // ---------------------------------------------------------------
    public String withdraw(int accountId, double amount, String description) {
        if (amount <= 0) return "Withdrawal amount must be greater than zero.";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            Account acc = accountDAO.getAccountById(accountId);
            if (acc == null || !"ACTIVE".equals(acc.getStatus())) {
                conn.rollback(); return "Account not found or not active.";
            }

            // Fixed Deposit: no withdrawals before maturity
            if ("FIXED_DEPOSIT".equals(acc.getAccountType())) {
                if (acc.getMaturityDate() != null && LocalDate.now().isBefore(acc.getMaturityDate())) {
                    double penalty = amount * 0.02; // 2% early withdrawal penalty
                    conn.rollback();
                    return "Fixed Deposit is locked until " + acc.getMaturityDate() +
                           ". Early withdrawal penalty would be Rs. " + String.format("%.2f", penalty) + ".";
                }
            }

            // Daily withdrawal limit check
            double dailyLimit = acc.getDailyWithdrawalLimit().doubleValue();
            if (dailyLimit > 0) {
                double usedToday = txnDAO.getDailyWithdrawalTotal(accountId);
                if (usedToday + amount > dailyLimit) {
                    conn.rollback();
                    audit.log(acc.getUserId(), "WITHDRAWAL_LIMIT_EXCEEDED",
                              "Account: " + acc.getAccountNumber() + " | Limit: " + dailyLimit, "FAILURE");
                    return "Daily withdrawal limit exceeded. Limit: Rs. " + String.format("%.2f", dailyLimit) +
                           ". Used today: Rs. " + String.format("%.2f", usedToday);
                }
            }

            double currentBalance = acc.getBalance().doubleValue();
            double overdraftLimit = acc.getOverdraftLimit().doubleValue();
            double minBalance = acc.getMinBalance().doubleValue();

            // Overdraft / minimum balance check
            if (currentBalance - amount + overdraftLimit < 0) {
                conn.rollback();
                audit.log(acc.getUserId(), "INSUFFICIENT_FUNDS",
                          "Account: " + acc.getAccountNumber() + " | Attempted: " + amount, "FAILURE");
                return "Insufficient funds. Available balance: Rs. " + String.format("%.2f", currentBalance + overdraftLimit);
            }
            if (minBalance > 0 && currentBalance - amount < minBalance) {
                conn.rollback();
                return "Withdrawal would breach minimum balance of Rs. " + String.format("%.2f", minBalance);
            }

            double newBalance = currentBalance - amount;
            accountDAO.updateBalance(accountId, newBalance, conn);
            
            // மாற்றம்: SUCCESS என்பதற்கு பதிலாக COMPLETED என மாற்றப்பட்டுள்ளது
            txnDAO.insertTransaction(conn, accountId, "WITHDRAWAL", amount, newBalance,
                description == null ? "Withdrawal" : description, "COMPLETED");
                
            conn.commit();

            // Low-balance alert
            if (newBalance < 1000) {
                notifDAO.send(acc.getUserId(), "⚠ Low Balance Alert",
                    "Your account " + acc.getAccountNumber() + " balance is Rs. " + String.format("%.2f", newBalance));
            }
            audit.log(acc.getUserId(), "WITHDRAWAL", "Account: " + acc.getAccountNumber() + " | Amount: " + amount, "SUCCESS");
            return "SUCCESS";
        } catch (Exception e) {
            e.printStackTrace(); return "Transaction failed: " + e.getMessage();
        }
    }

    // ---------------------------------------------------------------
    // TRANSFER
    // ---------------------------------------------------------------
    public String transfer(int fromAccountId, String toAccountNumber, double amount, String description) {
        if (amount <= 0) return "Transfer amount must be greater than zero.";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            Account from = accountDAO.getAccountById(fromAccountId);
            Account to   = accountDAO.getAccountByNumber(toAccountNumber);

            if (from == null || !"ACTIVE".equals(from.getStatus())) { conn.rollback(); return "Source account not found or not active."; }
            if (to   == null || !"ACTIVE".equals(to.getStatus()))   { conn.rollback(); return "Destination account not found or not active."; }
            if (from.getAccountId() == to.getAccountId())            { conn.rollback(); return "Cannot transfer to the same account."; }

            double fromBal = from.getBalance().doubleValue();
            double overdraft = from.getOverdraftLimit().doubleValue();
            if (fromBal - amount + overdraft < 0) {
                conn.rollback();
                audit.log(from.getUserId(), "TRANSFER_FAILED",
                          "Insufficient funds for transfer to " + toAccountNumber, "FAILURE");
                return "Insufficient funds. Available: Rs. " + String.format("%.2f", fromBal + overdraft);
            }

            double fromNew = fromBal - amount;
            double toNew   = to.getBalance().doubleValue() + amount;

            accountDAO.updateBalance(fromAccountId, fromNew, conn);
            accountDAO.updateBalance(to.getAccountId(), toNew, conn);

            String desc = description == null ? "Fund Transfer" : description;
            
            // மாற்றம்: SUCCESS என்பதற்கு பதிலாக COMPLETED என மாற்றப்பட்டுள்ளது
            txnDAO.insertTransaction(conn, fromAccountId, "TRANSFER_OUT", amount, fromNew,
                desc + " → " + toAccountNumber, "COMPLETED");
            txnDAO.insertTransaction(conn, to.getAccountId(), "TRANSFER_IN", amount, toNew,
                desc + " ← " + from.getAccountNumber(), "COMPLETED");
                
            conn.commit();

            notifDAO.send(from.getUserId(), "Transfer Sent",
                "Rs. " + String.format("%.2f",amount) + " sent to " + toAccountNumber + ". Balance: Rs. " + String.format("%.2f",fromNew));
            notifDAO.send(to.getUserId(), "Transfer Received",
                "Rs. " + String.format("%.2f",amount) + " received from " + from.getAccountNumber());
            audit.log(from.getUserId(), "TRANSFER", from.getAccountNumber() + " → " + toAccountNumber + " | " + amount, "SUCCESS");
            return "SUCCESS";
        } catch (Exception e) {
            e.printStackTrace(); return "Transfer failed: " + e.getMessage();
        }
    }

    // ---------------------------------------------------------------
    // MONTHLY STATEMENT
    // ---------------------------------------------------------------
    public List<Transaction> getMonthlyStatement(int accountId, int year, int month) {
        LocalDateTime from = LocalDateTime.of(year, month, 1, 0, 0);
        LocalDateTime to   = from.plusMonths(1).minusSeconds(1);
        return txnDAO.getTransactionsByAccountId(accountId, null, from, to);
    }

    public List<Transaction> getAllTransactions(int accountId) {
        return txnDAO.getTransactionsByAccountId(accountId);
    }
}