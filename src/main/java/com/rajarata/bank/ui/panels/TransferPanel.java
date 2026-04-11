package com.rajarata.bank.ui.panels;

import com.rajarata.bank.dao.AccountDAO;
import com.rajarata.bank.models.Account;
import com.rajarata.bank.models.User;
import com.rajarata.bank.service.BankingService;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

public class TransferPanel extends JPanel {

    private final User user;
    private final BankingService bankSvc = new BankingService();
    private final AccountDAO accountDAO = new AccountDAO();

    private JComboBox<String> fromCombo;
    private JTextField toField, amountField, descField;
    private JButton transferBtn;
    private JLabel statusLabel;

    private static final Color BG    = new Color(20, 22, 40);
    private static final Color CARD  = new Color(28, 30, 55);
    private static final Color BRAND = new Color(15, 98, 254);
    private static final Color TEXT_P = new Color(230, 230, 255);
    private static final Color TEXT_S = new Color(130, 140, 170);

    public TransferPanel(User user) {
        this.user = user;
        setBackground(BG);
        setLayout(new GridBagLayout());
        build();
    }

    private void build() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(CARD);
        card.setBorder(new CompoundBorder(new LineBorder(new Color(40,45,75)), new EmptyBorder(35, 40, 35, 40)));
        
        // பிழை திருத்தம்: உயரம் 420-லிருந்து 580-ஆக அதிகரிக்கப்பட்டுள்ளது 
        card.setPreferredSize(new Dimension(500, 580)); 

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(8, 0, 8, 0); // Spacing between rows
        g.gridwidth = 2;

        // Title
        g.gridy = 0;
        JLabel title = new JLabel("💸 Fund Transfer");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(TEXT_P);
        card.add(title, g);

        g.gridy = 1;
        JLabel sub = new JLabel("Transfer money between accounts securely");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setForeground(TEXT_S);
        card.add(sub, g);

        g.gridy = 2;
        card.add(new JSeparator(), g);

        // From account
        g.gridy = 3;
        card.add(label("From Account:"), g);
        g.gridy = 4;
        List<Account> accounts = accountDAO.getAccountsByUserId(user.getUserId());
        String[] accArr = accounts.stream()
            .map(a -> a.getAccountNumber() + " [" + a.getAccountType() + "] — Rs." + String.format("%,.2f", a.getBalance().doubleValue()))
            .toArray(String[]::new);
            
        fromCombo = new JComboBox<>(accArr);
        fromCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        fromCombo.setPreferredSize(new Dimension(420, 38)); // Dropdown அளவு சரி செய்யப்பட்டது
        card.add(fromCombo, g);

        g.gridy = 5; card.add(label("To Account Number:"), g);
        g.gridy = 6; toField = field(); card.add(toField, g);

        g.gridy = 7; card.add(label("Amount (Rs.):"), g);
        g.gridy = 8; amountField = field(); card.add(amountField, g);

        g.gridy = 9; card.add(label("Description (optional):"), g);
        g.gridy = 10; descField = field(); card.add(descField, g);

        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        g.gridy = 11;
        card.add(statusLabel, g);

        // Transfer Button
        transferBtn = new JButton("Transfer Now →");
        transferBtn.putClientProperty("JButton.buttonType", "roundRect");
        transferBtn.setBackground(BRAND);
        transferBtn.setForeground(Color.WHITE);
        transferBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        transferBtn.setPreferredSize(new Dimension(420, 42)); // பட்டன் அளவு சரி செய்யப்பட்டது
        transferBtn.setFocusPainted(false); 
        transferBtn.setBorderPainted(false);
        transferBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        transferBtn.addActionListener(e -> doTransfer(accounts));
        
        // பட்டனுக்கு சற்று மேல் இடைவெளி (Margin) சேர்க்க
        g.insets = new Insets(15, 0, 0, 0); 
        g.gridy = 12;
        card.add(transferBtn, g);

        add(card);
    }

    private void doTransfer(List<Account> accounts) {
        int selIdx = fromCombo.getSelectedIndex();
        if (selIdx < 0 || accounts.isEmpty()) { warn("No account selected."); return; }
        Account from = accounts.get(selIdx);

        String to    = toField.getText().trim();
        String amtTx = amountField.getText().trim();
        String desc  = descField.getText().trim();

        if (to.isEmpty() || amtTx.isEmpty()) { warn("Destination account and amount are required."); return; }
        try {
            double amt = Double.parseDouble(amtTx);
            String res = bankSvc.transfer(from.getAccountId(), to, amt, desc.isBlank() ? "Fund Transfer" : desc);
            if ("SUCCESS".equals(res)) {
                statusLabel.setForeground(new Color(34,197,94));
                statusLabel.setText("✓ Transfer successful! Rs. " + String.format("%,.2f", amt) + " sent to " + to);
                toField.setText(""); amountField.setText(""); descField.setText("");
                
                // Dropdown-ஐ அப்டேட் செய்ய (புதிய பேலன்ஸ் காட்ட)
                updateAccountCombo();
            } else {
                statusLabel.setForeground(new Color(239,68,68));
                statusLabel.setText("✗ " + res);
            }
        } catch (NumberFormatException ex) { warn("Invalid amount entered."); }
    }
    
    // பேலன்ஸ் மாறியதும் Dropdown-ஐ Refresh செய்வதற்கான புதிய Method
    private void updateAccountCombo() {
        List<Account> accounts = accountDAO.getAccountsByUserId(user.getUserId());
        fromCombo.removeAllItems();
        for (Account a : accounts) {
            fromCombo.addItem(a.getAccountNumber() + " [" + a.getAccountType() + "] — Rs." + String.format("%,.2f", a.getBalance().doubleValue()));
        }
    }

    private JLabel label(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        l.setForeground(TEXT_S);
        return l;
    }

    private JTextField field() {
        JTextField f = new JTextField();
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setPreferredSize(new Dimension(420, 38));
        return f;
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Validation Error", JOptionPane.WARNING_MESSAGE);
    }
}