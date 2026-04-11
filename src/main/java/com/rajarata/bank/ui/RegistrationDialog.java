package com.rajarata.bank.ui;

import com.rajarata.bank.dao.UserDAO;
import com.rajarata.bank.models.User;
import com.rajarata.bank.service.AuthService;
import org.mindrot.jbcrypt.BCrypt;
import javax.swing.*;
import java.awt.*;
import java.util.regex.Pattern;

public class RegistrationDialog extends JDialog {

    private JTextField nameField, emailField, phoneField, nicField, addressField;
    private JPasswordField passwordField, confirmPasswordField;
    private JButton registerBtn, cancelBtn;

    private static final Color BRAND   = new Color(15, 98, 254);
    private static final Pattern EMAIL  = Pattern.compile("^[\\w.-]+@[\\w.-]+\\.[a-z]{2,}$", Pattern.CASE_INSENSITIVE);
    private static final Pattern PHONE  = Pattern.compile("^0[0-9]{9}$");
    private static final Pattern NIC_OLD= Pattern.compile("^[0-9]{9}[VvXx]$");
    private static final Pattern NIC_NEW= Pattern.compile("^[0-9]{12}$");

    public RegistrationDialog(Frame parent) {
        super(parent, "Customer Registration", true);
        setSize(480, 540);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        setResizable(false);

        // Header
        JPanel header = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 15));
        header.setBackground(BRAND);
        JLabel title = new JLabel("Create Customer Account");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(Color.WHITE);
        header.add(title);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 5, 5, 5);

        nameField    = new JTextField(20);
        emailField   = new JTextField(20);
        phoneField   = new JTextField(20);
        nicField     = new JTextField(20);
        addressField = new JTextField(20);
        passwordField        = new JPasswordField(20);
        confirmPasswordField = new JPasswordField(20);

        Object[][] rows = {
            {"Full Name *",           nameField},
            {"Email Address *",       emailField},
            {"Phone (07xxxxxxxx) *",  phoneField},
            {"NIC Number *",          nicField},
            {"Address",               addressField},
            {"Password *",            passwordField},
            {"Confirm Password *",    confirmPasswordField}
        };

        for (int i = 0; i < rows.length; i++) {
            g.gridx = 0; g.gridy = i; g.weightx = 0.3;
            JLabel lbl = new JLabel((String)rows[i][0]);
            lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            form.add(lbl, g);
            g.gridx = 1; g.weightx = 0.7;
            form.add((Component)rows[i][1], g);
        }

        // Password hint
        g.gridx = 1; g.gridy = rows.length;
        JLabel hint = new JLabel("<html><small>Min 8 chars, uppercase, lowercase, digit, symbol</small></html>");
        hint.setForeground(Color.GRAY);
        form.add(hint, g);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        registerBtn = new JButton("Register");
        cancelBtn   = new JButton("Cancel");
        registerBtn.setBackground(BRAND); registerBtn.setForeground(Color.WHITE);
        registerBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        registerBtn.setFocusPainted(false);
        registerBtn.addActionListener(e -> handleRegistration());
        cancelBtn.addActionListener(e -> dispose());
        btnPanel.add(registerBtn); btnPanel.add(cancelBtn);

        add(header, BorderLayout.NORTH);
        add(new JScrollPane(form), BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private void handleRegistration() {
        String name    = nameField.getText().trim();
        String email   = emailField.getText().trim();
        String phone   = phoneField.getText().trim();
        String nic     = nicField.getText().trim();
        String address = addressField.getText().trim();
        String pass    = new String(passwordField.getPassword());
        String confirm = new String(confirmPasswordField.getPassword());

        // Validation
        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || nic.isEmpty() || pass.isEmpty()) {
            warn("All required fields (*) must be filled."); return;
        }
        if (!EMAIL.matcher(email).matches()) {
            warn("Please enter a valid email address."); return;
        }
        if (!PHONE.matcher(phone).matches()) {
            warn("Phone must be 10 digits starting with 0 (e.g. 0771234567)."); return;
        }
        if (!NIC_OLD.matcher(nic).matches() && !NIC_NEW.matcher(nic).matches()) {
            warn("NIC must be 9 digits + V/X (old) or 12 digits (new)."); return;
        }
        if (!pass.equals(confirm)) {
            warn("Passwords do not match."); return;
        }
        AuthService auth = new AuthService();
        if (!auth.isPasswordStrong(pass)) {
            warn("Password too weak. Must have uppercase, lowercase, digit, and a special character."); return;
        }

        // ── Duplicate checks (give precise feedback) ──────────────────────
        UserDAO dao = new UserDAO();
        if (dao.emailExists(email)) {
            warn("This email address is already registered.\nPlease use a different email or log in."); return;
        }
        if (dao.nicExists(nic)) {
            warn("This NIC number is already registered.\nPlease contact the bank if this is an error."); return;
        }
        if (dao.phoneExists(phone)) {
            warn("This phone number is already registered.\nPlease use a different number or log in."); return;
        }

        User user = new User();
        user.setFullName(name);
        user.setEmail(email);
        user.setPhone(phone);
        user.setNic(nic);
        user.setAddress(address);
        user.setPasswordHash(BCrypt.hashpw(pass, BCrypt.gensalt(12)));

        if (dao.registerUser(user)) {
            JOptionPane.showMessageDialog(this,
                "Registration successful!\nYou can now log in with role: Customer",
                "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            warn("Registration failed due to a database error.\nPlease try again or contact support.");
        }
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Registration Error", JOptionPane.WARNING_MESSAGE);
    }
}