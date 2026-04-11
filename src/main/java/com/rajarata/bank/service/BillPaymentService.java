package com.rajarata.bank.service;

import com.rajarata.bank.dao.AccountDAO;
import com.rajarata.bank.dao.AuditLogDAO;
import com.rajarata.bank.dao.NotificationDAO;
import com.rajarata.bank.dao.TransactionDAO;
import com.rajarata.bank.models.Account;
import com.rajarata.bank.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class BillPaymentService {

    private final AccountDAO     accountDAO = new AccountDAO();
    private final TransactionDAO txnDAO    = new TransactionDAO();
    private final NotificationDAO notifDAO = new NotificationDAO();
    private final AuditLogDAO    audit     = new AuditLogDAO();

    public static final Object[][] BILL_PROVIDERS = {
        {1, "Ceylon Electricity Board (CEB)",  "ELECTRICITY"},
        {2, "Lanka Electricity Company (LECO)","ELECTRICITY"},
        {3, "National Water Supply Board",      "WATER"},
        {4, "Sri Lanka Telecom (SLT)",          "INTERNET"},
        {5, "Dialog Axiata",                    "TELEPHONE"},
        {6, "Airtel Lanka",                     "TELEPHONE"},
        {7, "Mobitel",                          "TELEPHONE"}
    };

    /**
     * Process a bill payment from customer's account.
     * @return "SUCCESS" or error message
     */
    public String payBill(int accountId, int providerId, String billReference, double amount, int userId) {
        if (amount <= 0)  return "Amount must be greater than zero.";
        if (billReference == null || billReference.isBlank()) return "Bill reference number is required.";

        String providerName = getProviderName(providerId);
        if (providerName == null) return "Invalid bill provider.";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            Account acc = accountDAO.getAccountById(accountId);
            if (acc == null || !"ACTIVE".equals(acc.getStatus())) {
                conn.rollback(); return "Account not found or not active.";
            }

            double balance = acc.getBalance().doubleValue();
            double overdraft = acc.getOverdraftLimit().doubleValue();
            if (balance - amount + overdraft < 0) {
                conn.rollback();
                audit.log(userId, "BILL_PAYMENT_FAILED",
                          "Insufficient funds for " + providerName + " | Bill: " + billReference, "FAILURE");
                return "Insufficient funds. Available: Rs. " + String.format("%.2f", balance + overdraft);
            }

            double newBalance = balance - amount;
            accountDAO.updateBalance(accountId, newBalance, conn);
            int txnId = txnDAO.insertTransaction(conn, accountId, "BILL_PAYMENT", amount, newBalance,
                "Bill payment — " + providerName + " | Ref: " + billReference, "SUCCESS");

            // Also save to bill_payments table
            String bq = "INSERT INTO bill_payments (account_id, provider_id, bill_reference, amount, txn_id) VALUES (?,?,?,?,?)";
            PreparedStatement bp = conn.prepareStatement(bq);
            bp.setInt(1, accountId); bp.setInt(2, providerId);
            bp.setString(3, billReference); bp.setDouble(4, amount); bp.setInt(5, txnId);
            bp.executeUpdate();

            conn.commit();
            notifDAO.send(userId, "Bill Payment Successful",
                providerName + " bill of Rs. " + String.format("%.2f", amount) +
                " paid. Ref: " + billReference + ". Balance: Rs. " + String.format("%.2f", newBalance));
            audit.log(userId, "BILL_PAYMENT", providerName + " | " + billReference + " | Rs." + amount, "SUCCESS");
            return "SUCCESS";
        } catch (Exception e) {
            e.printStackTrace(); return "Payment failed: " + e.getMessage();
        }
    }

    private String getProviderName(int id) {
        for (Object[] p : BILL_PROVIDERS) if ((int)p[0] == id) return (String)p[1];
        return null;
    }
}
