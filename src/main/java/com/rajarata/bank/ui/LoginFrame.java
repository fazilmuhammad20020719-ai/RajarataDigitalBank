package com.rajarata.bank.ui;

import com.formdev.flatlaf.FlatDarkLaf;
import com.rajarata.bank.models.User;
import com.rajarata.bank.service.AuthService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginFrame extends JFrame {

    private JTextField     emailField;
    private JPasswordField passwordField;
    private JComboBox<String> roleComboBox;
    private JButton loginBtn, createAccountBtn;

    private static final Color BRAND    = new Color(15, 98, 254);
    private static final Color BG_DARK  = new Color(18, 18, 30);
    private static final Color CARD_BG  = new Color(28, 28, 45);
    private static final Color TEXT_P   = new Color(240, 240, 255);
    private static final Color TEXT_S   = new Color(140, 140, 170);

    public LoginFrame() {
        setTitle("Rajarata Digital Bank — Secure Login");
        setSize(480, 640);
        setMinimumSize(new Dimension(380, 300));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(BG_DARK);

        JPanel card = buildCard();
        root.add(card);

        // ---- Scroll pane wrapping the entire root ----
        JScrollPane scroll = new JScrollPane(root);
        scroll.setBorder(null);
        scroll.setBackground(BG_DARK);
        scroll.getViewport().setBackground(BG_DARK);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        // Faster wheel scrolling
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getHorizontalScrollBar().setUnitIncrement(16);
        // Style scrollbars to match dark theme
        styleScrollBar(scroll.getVerticalScrollBar());
        styleScrollBar(scroll.getHorizontalScrollBar());

        add(scroll);
    }

    /** Applies dark-theme colours to a scroll bar. */
    private void styleScrollBar(JScrollBar bar) {
        bar.setBackground(BG_DARK);
        bar.setForeground(new Color(60, 60, 90));
        bar.setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                thumbColor     = new Color(70, 70, 110);
                trackColor     = BG_DARK;
            }
            @Override protected JButton createDecreaseButton(int o) { return zeroButton(); }
            @Override protected JButton createIncreaseButton(int o) { return zeroButton(); }
            private JButton zeroButton() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                b.setMinimumSize(new Dimension(0, 0));
                b.setMaximumSize(new Dimension(0, 0));
                return b;
            }
        });
    }

    private JPanel buildCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(50, 50, 80), 1),
            BorderFactory.createEmptyBorder(24, 50, 24, 50)));
        card.setPreferredSize(new Dimension(420, 510));

        // Logo icon area
        JLabel iconLbl = new JLabel("🏦", SwingConstants.CENTER);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        iconLbl.setAlignmentX(CENTER_ALIGNMENT);

        JLabel title = styledLabel("Rajarata Digital Bank", new Font("Segoe UI", Font.BOLD, 22), TEXT_P);
        JLabel sub   = styledLabel("Secure Online Banking Portal", new Font("Segoe UI", Font.PLAIN, 13), TEXT_S);

        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(320, 1));
        sep.setForeground(new Color(50, 50, 80));

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(6, 0, 6, 0);
        g.gridwidth = 2;

        String[] roles = {"Customer", "Staff", "Administrator"};
        roleComboBox = new JComboBox<>(roles);
        styleCombo(roleComboBox);

        emailField    = new JTextField();    styleField(emailField, "Email Address");
        passwordField = new JPasswordField(); styleField(passwordField, "Password");

        addFormRow(form, g, "Login As:", roleComboBox, 0);
        addFormRow(form, g, "Email:",    emailField,    1);
        addFormRow(form, g, "Password:", passwordField, 2);

        loginBtn = new JButton("Login");
        styleButton(loginBtn, BRAND, Color.WHITE);
        loginBtn.setMaximumSize(new Dimension(320, 42));
        loginBtn.setAlignmentX(CENTER_ALIGNMENT);
        loginBtn.addActionListener(e -> doLogin());

        createAccountBtn = new JButton("Create New Account →");
        createAccountBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        createAccountBtn.setForeground(BRAND);
        createAccountBtn.setContentAreaFilled(false);
        createAccountBtn.setBorderPainted(false);
        createAccountBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        createAccountBtn.setAlignmentX(CENTER_ALIGNMENT);
        createAccountBtn.addActionListener(e -> new RegistrationDialog(LoginFrame.this).setVisible(true));

        // Enter key triggers login
        passwordField.addActionListener(e -> doLogin());

        card.add(iconLbl);
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(title);
        card.add(Box.createRigidArea(new Dimension(0, 3)));
        card.add(sub);
        card.add(Box.createRigidArea(new Dimension(0, 14)));
        card.add(sep);
        card.add(Box.createRigidArea(new Dimension(0, 14)));
        card.add(form);
        card.add(Box.createRigidArea(new Dimension(0, 18)));
        card.add(loginBtn);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(createAccountBtn);
        return card;
    }

    private void doLogin() {
        String email    = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        String role     = (String) roleComboBox.getSelectedItem();

        if (email.isEmpty() || password.isEmpty()) {
            warn("Please enter both Email and Password."); return;
        }

        loginBtn.setEnabled(false);
        loginBtn.setText("Authenticating...");

        SwingWorker<User, Void> worker = new SwingWorker<>() {
            @Override protected User doInBackground() {
                return new AuthService().login(email, password, role);
            }
            @Override protected void done() {
                try {
                    User user = get();
                    if (user != null) {
                        dispose();
                        new MainFrame(user).setVisible(true);
                    } else {
                        warn("Invalid credentials, role mismatch, or account locked.");
                        loginBtn.setEnabled(true);
                        loginBtn.setText("Login");
                    }
                } catch (Exception ex) {
                    warn("Error: " + ex.getMessage());
                    loginBtn.setEnabled(true);
                    loginBtn.setText("Login");
                }
            }
        };
        worker.execute();
    }

    // ---- style helpers ----
    private JLabel styledLabel(String text, Font font, Color fg) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(font);
        l.setForeground(fg);
        l.setAlignmentX(CENTER_ALIGNMENT);
        return l;
    }

    private void addFormRow(JPanel p, GridBagConstraints g, String label, JComponent field, int row) {
        g.gridx = 0; g.gridy = row * 2; g.gridwidth = 2;
        JLabel lbl = new JLabel(label);
        lbl.setForeground(TEXT_S);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        p.add(lbl, g);
        g.gridy = row * 2 + 1;
        p.add(field, g);
    }

    private void styleField(JComponent f, String placeholder) {
        f.setPreferredSize(new Dimension(320, 38));
        f.setMaximumSize(new Dimension(320, 38));
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    }

    private void styleCombo(JComboBox<?> c) {
        c.setPreferredSize(new Dimension(320, 38));
        c.setMaximumSize(new Dimension(320, 38));
        c.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    }

    private void styleButton(JButton b, Color bg, Color fg) {
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(320, 42));
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Authentication", JOptionPane.WARNING_MESSAGE);
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(new FlatDarkLaf()); } catch (Exception ignored) {}
        UIManager.put("Component.arc", 8);
        UIManager.put("Button.arc", 8);
        UIManager.put("TextComponent.arc", 6);
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}