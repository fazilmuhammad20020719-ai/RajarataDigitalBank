package com.rajarata.bank.ui.panels;

import com.rajarata.bank.dao.AccountDAO;
import com.rajarata.bank.models.Account;
import com.rajarata.bank.models.Loan;
import com.rajarata.bank.models.User;
import com.rajarata.bank.service.LoanService;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class LoansPanel extends JPanel {

    private final User user;
    private final LoanService loanSvc = new LoanService();

    private JTable table;
    private DefaultTableModel model;

    private static final Color BG    = new Color(20, 22, 40);
    private static final Color CARD  = new Color(28, 30, 55);
    private static final Color BRAND = new Color(15, 98, 254);
    private static final Color TEXT_P = new Color(230, 230, 255);
    private static final Color TEXT_S = new Color(130, 140, 170);
    private static final Color AMBER  = new Color(251, 146, 60);
    private static final Color GREEN  = new Color(34, 197, 94);
    private static final Color RED    = new Color(239, 68, 68);

    public LoansPanel(User user) {
        this.user = user;
        setBackground(BG);
        setLayout(new BorderLayout(0, 15));
        setBorder(new EmptyBorder(25, 25, 25, 25));
        build();
    }

    private void build() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("My Loans");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(TEXT_P);
        JButton applyBtn = new JButton("+ Apply for Loan");
        applyBtn.setBackground(BRAND); applyBtn.setForeground(Color.WHITE);
        applyBtn.setFont(new Font("Segoe UI", Font.BOLD, 13)); applyBtn.setFocusPainted(false); applyBtn.setBorderPainted(false);
        applyBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        applyBtn.addActionListener(e -> showApplyDialog());
        header.add(title, BorderLayout.WEST);
        header.add(applyBtn, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        String[] cols = {"Loan #", "Type", "Principal (Rs.)", "EMI (Rs.)", "Interest %", "Term (mo)", "Paid (Rs.)", "Remaining (Rs.)", "Status", "Applied"};
        model = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        table = new JTable(model);
        styleTable(table);

        // Status color renderer
        table.getColumnModel().getColumn(8).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                String s = String.valueOf(val);
                setForeground("ACTIVE".equals(s) ? GREEN : "REJECTED".equals(s) ? RED : "PENDING".equals(s) ? AMBER : TEXT_P);
                return this;
            }
        });

        JButton schedBtn = new JButton("📅 View Repayment Schedule");
        schedBtn.setBackground(new Color(30, 40, 70)); schedBtn.setForeground(TEXT_P);
        schedBtn.setFocusPainted(false); schedBtn.setBorderPainted(false);
        schedBtn.addActionListener(e -> viewSchedule());

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(new Color(40,45,75)));
        scroll.getViewport().setBackground(CARD);

        add(scroll, BorderLayout.CENTER);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.LEFT));
        south.setOpaque(false);
        south.add(schedBtn);
        add(south, BorderLayout.SOUTH);

        refresh();
    }

    void refresh() {
        model.setRowCount(0);
        for (Loan l : loanSvc.getMyLoans(user.getUserId())) {
            model.addRow(new Object[]{
                l.getLoanId(), l.getLoanType(),
                String.format("%,.2f", l.getPrincipal().doubleValue()),
                String.format("%,.2f", l.getMonthlyEmi().doubleValue()),
                l.getInterestRate(),
                l.getTermMonths(),
                String.format("%,.2f", l.getAmountPaid().doubleValue()),
                l.getRemainingBalance() != null ? String.format("%,.2f", l.getRemainingBalance().doubleValue()) : "-",
                l.getStatus(),
                l.getAppliedDate() != null ? l.getAppliedDate().toLocalDate().toString() : "-"
            });
        }
    }

    private void showApplyDialog() {
        List<Account> accounts = new AccountDAO().getAccountsByUserId(user.getUserId());
        if (accounts.isEmpty()) { JOptionPane.showMessageDialog(this, "You need an active account to apply for a loan.", "No Account", JOptionPane.WARNING_MESSAGE); return; }

        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this), "Loan Application", java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(500, 460);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        JPanel hdr = new JPanel(); hdr.setBackground(BRAND);
        JLabel t = new JLabel("Loan Application"); t.setFont(new Font("Segoe UI", Font.BOLD, 16)); t.setForeground(Color.WHITE);
        hdr.add(t);

        JPanel form = new JPanel(new GridLayout(7, 2, 10, 12));
        form.setBorder(new EmptyBorder(20, 25, 10, 25));

        String[] loanNames = {"PERSONAL — 12%", "HOME — 8.5%", "VEHICLE — 10%", "EDUCATION — 7%", "BUSINESS — 11%"};
        JComboBox<String> typeBox = new JComboBox<>(loanNames);
        String[] accNames = accounts.stream().map(a -> a.getAccountNumber() + " [" + a.getAccountType() + "]").toArray(String[]::new);
        JComboBox<String> accBox = new JComboBox<>(accNames);
        JTextField amtField   = new JTextField();
        JTextField termField  = new JTextField();
        JTextField purposeField = new JTextField();
        JLabel emiLabel = new JLabel("–");
        emiLabel.setFont(new Font("Segoe UI", Font.BOLD, 14)); emiLabel.setForeground(BRAND);

        // Live EMI preview
        Runnable calcEmi = () -> {
            try {
                int typeIdx = typeBox.getSelectedIndex();
                double rate   = (double) LoanService.LOAN_TYPES[typeIdx][2];
                double amt    = Double.parseDouble(amtField.getText().trim());
                int    months = Integer.parseInt(termField.getText().trim());
                BigDecimal emi = loanSvc.calculateEMI(amt, rate, months);
                emiLabel.setText("Rs. " + String.format("%,.2f", emi.doubleValue()) + " / month");
            } catch (Exception ignored) { emiLabel.setText("–"); }
        };
        DocumentListener emiListener = new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { calcEmi.run(); }
            public void removeUpdate(DocumentEvent e)  { calcEmi.run(); }
            public void insertUpdate(DocumentEvent e)  { calcEmi.run(); }
        };
        amtField.getDocument().addDocumentListener(emiListener);
        termField.getDocument().addDocumentListener(emiListener);
        typeBox.addActionListener(e -> calcEmi.run());

        form.add(new JLabel("Loan Type:"));           form.add(typeBox);
        form.add(new JLabel("Credit to Account:"));   form.add(accBox);
        form.add(new JLabel("Amount (Rs.):"));        form.add(amtField);
        form.add(new JLabel("Term (months):"));       form.add(termField);
        form.add(new JLabel("Purpose:"));             form.add(purposeField);
        form.add(new JLabel("Estimated EMI:"));       form.add(emiLabel);

        JButton ok = new JButton("Submit Application");
        ok.setBackground(BRAND); ok.setForeground(Color.WHITE); ok.setFocusPainted(false); ok.setBorderPainted(false);
        ok.addActionListener(ev -> {
            try {
                int typeIdx = typeBox.getSelectedIndex();
                int loanTypeId = typeIdx + 1;
                double amt = Double.parseDouble(amtField.getText().trim());
                int    months = Integer.parseInt(termField.getText().trim());
                Account acc = accounts.get(accBox.getSelectedIndex());
                String res = loanSvc.applyForLoan(user.getUserId(), acc.getAccountId(), loanTypeId, amt, months, purposeField.getText());
                if ("SUCCESS".equals(res)) {
                    JOptionPane.showMessageDialog(dlg, "Loan application submitted! Awaiting staff approval.", "Submitted", JOptionPane.INFORMATION_MESSAGE);
                    dlg.dispose(); refresh();
                } else {
                    JOptionPane.showMessageDialog(dlg, res, "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dlg, "Invalid amount or term.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel btn = new JPanel(); btn.add(ok);
        dlg.add(hdr, BorderLayout.NORTH);
        dlg.add(form, BorderLayout.CENTER);
        dlg.add(btn, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void viewSchedule() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a loan first."); return; }

        double principal = Double.parseDouble(((String) model.getValueAt(row, 2)).replace(",", ""));
        double rate = Double.parseDouble(model.getValueAt(row, 4).toString());
        int    term = Integer.parseInt(model.getValueAt(row, 5).toString());

        List<Map<String,String>> schedule = loanSvc.generateSchedule(principal, rate, term);

        String[] cols = {"Month", "EMI (Rs.)", "Interest (Rs.)", "Principal (Rs.)", "Balance (Rs.)"};
        DefaultTableModel sm = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        for (Map<String,String> row2 : schedule)
            sm.addRow(new Object[]{row2.get("Month"), row2.get("EMI"), row2.get("Interest"), row2.get("Principal"), row2.get("Balance")});

        JTable st = new JTable(sm);
        styleTable(st);

        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this), "Repayment Schedule", java.awt.Dialog.ModalityType.MODELESS);
        dlg.setSize(650, 450);
        dlg.setLocationRelativeTo(this);
        dlg.add(new JScrollPane(st));
        dlg.setVisible(true);
    }

    private void styleTable(JTable t) {
        t.setBackground(CARD);
        t.setForeground(TEXT_P);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        t.setRowHeight(34);
        t.setShowGrid(false);
        t.setSelectionBackground(new Color(40, 50, 100));
        t.setSelectionForeground(Color.WHITE);
        t.getTableHeader().setBackground(new Color(22, 25, 50));
        t.getTableHeader().setForeground(new Color(120, 140, 200));
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
    }
}
