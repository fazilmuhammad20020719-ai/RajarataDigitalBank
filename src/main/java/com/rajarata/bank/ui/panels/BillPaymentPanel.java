package com.rajarata.bank.ui.panels;

import com.rajarata.bank.dao.AccountDAO;
import com.rajarata.bank.models.Account;
import com.rajarata.bank.models.User;
import com.rajarata.bank.service.BillPaymentService;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

public class BillPaymentPanel extends JPanel {

    private final User user;
    private final BillPaymentService billSvc = new BillPaymentService();

    private JComboBox<String> accountCombo, providerCombo;
    private JTextField billRefField, amountField;
    private JLabel statusLabel;

    private static final Color BG    = new Color(20, 22, 40);
    private static final Color CARD  = new Color(28, 30, 55);
    private static final Color BRAND = new Color(15, 98, 254);
    private static final Color TEXT_P = new Color(230, 230, 255);
    private static final Color TEXT_S = new Color(130, 140, 170);

    public BillPaymentPanel(User user) {
        this.user = user;
        setBackground(BG);
        setLayout(new GridBagLayout());
        build();
    }

    private void build() {
        List<Account> accounts = new AccountDAO().getAccountsByUserId(user.getUserId());

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(CARD);
        card.setBorder(new CompoundBorder(new LineBorder(new Color(40,45,75)), new EmptyBorder(35, 40, 35, 40)));
        card.setPreferredSize(new Dimension(520, 450));

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(7, 0, 7, 0);
        g.gridwidth = 2;

        g.gridy = 0;
        JLabel title = new JLabel("🧾 Bill Payments");
        title.setFont(new Font("Segoe UI", Font.BOLD, 21));
        title.setForeground(TEXT_P);
        card.add(title, g);

        g.gridy = 1;
        JLabel sub = new JLabel("Pay utility bills instantly from your bank account");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(TEXT_S);
        card.add(sub, g);

        g.gridy = 2; card.add(new JSeparator(), g);

        // Account selector
        g.gridy = 3; card.add(label("Pay From Account:"), g);
        String[] accArr = accounts.stream()
            .map(a -> a.getAccountNumber() + " [" + a.getAccountType() + "] — Rs." + String.format("%,.2f", a.getBalance().doubleValue()))
            .toArray(String[]::new);
        accountCombo = new JComboBox<>(accArr.length > 0 ? accArr : new String[]{"No Accounts"});
        g.gridy = 4; card.add(accountCombo, g);

        // Provider
        g.gridy = 5; card.add(label("Bill Provider:"), g);
        String[] providers = java.util.Arrays.stream(BillPaymentService.BILL_PROVIDERS)
            .map(p -> p[1] + " (" + p[2] + ")")
            .toArray(String[]::new);
        providerCombo = new JComboBox<>(providers);
        g.gridy = 6; card.add(providerCombo, g);

        g.gridy = 7; card.add(label("Bill / Consumer Reference Number:"), g);
        billRefField = new JTextField(); billRefField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        g.gridy = 8; card.add(billRefField, g);

        g.gridy = 9; card.add(label("Amount to Pay (Rs.):"), g);
        amountField = new JTextField(); amountField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        g.gridy = 10; card.add(amountField, g);

        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        g.gridy = 11; card.add(statusLabel, g);

        JButton payBtn = new JButton("Pay Bill →");
        payBtn.setBackground(BRAND); payBtn.setForeground(Color.WHITE);
        payBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        payBtn.setFocusPainted(false); payBtn.setBorderPainted(false);
        payBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        payBtn.addActionListener(e -> doPay(accounts));
        g.gridy = 12; card.add(payBtn, g);

        add(card);
    }

    private void doPay(List<Account> accounts) {
        int accIdx = accountCombo.getSelectedIndex();
        if (accIdx < 0 || accounts.isEmpty()) { warn("No account selected."); return; }
        Account acc = accounts.get(accIdx);
        int providerId = (int) BillPaymentService.BILL_PROVIDERS[providerCombo.getSelectedIndex()][0];
        String ref = billRefField.getText().trim();
        String amtTx = amountField.getText().trim();
        if (ref.isEmpty() || amtTx.isEmpty()) { warn("Bill reference and amount are required."); return; }
        try {
            double amt = Double.parseDouble(amtTx);
            String res = billSvc.payBill(acc.getAccountId(), providerId, ref, amt, user.getUserId());
            if ("SUCCESS".equals(res)) {
                statusLabel.setForeground(new Color(34,197,94));
                statusLabel.setText("✓ Payment of Rs. " + String.format("%,.2f", amt) + " successful! Ref: " + ref);
                billRefField.setText(""); amountField.setText("");
            } else {
                statusLabel.setForeground(new Color(239,68,68));
                statusLabel.setText("✗ " + res);
            }
        } catch (NumberFormatException ex) { warn("Invalid amount."); }
    }

    private JLabel label(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setForeground(TEXT_S);
        return l;
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Validation Error", JOptionPane.WARNING_MESSAGE);
    }
}
