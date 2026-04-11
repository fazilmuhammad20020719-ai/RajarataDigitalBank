package com.rajarata.bank.ui.panels;

import com.rajarata.bank.dao.UserDAO;
import com.rajarata.bank.models.User;
import com.rajarata.bank.service.AuthService;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class ProfilePanel extends JPanel {

    private final User user;
    private JTextField nameField, emailField, phoneField, nicField, addressField;
    private JPasswordField currPassField, newPassField, confirmPassField;

    private static final Color BG    = new Color(20, 22, 40);
    private static final Color CARD  = new Color(28, 30, 55);
    private static final Color BRAND = new Color(15, 98, 254);
    private static final Color TEXT_P = new Color(230, 230, 255);
    private static final Color TEXT_S = new Color(130, 140, 170);

    public ProfilePanel(User user) {
        this.user = user;
        setBackground(BG);
        setLayout(new GridBagLayout());
        build();
    }

    private void build() {
        JPanel wrap = new JPanel(new GridLayout(1, 2, 25, 0));
        wrap.setOpaque(false);
        wrap.setPreferredSize(new Dimension(850, 480));
        wrap.add(buildProfileCard());
        wrap.add(buildPasswordCard());
        add(wrap);
    }

    private JPanel buildProfileCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(CARD);
        card.setBorder(new CompoundBorder(new LineBorder(new Color(40,45,75)), new EmptyBorder(30,30,30,30)));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL; g.insets = new Insets(7,0,7,0); g.gridwidth = 2;

        g.gridy = 0;
        JLabel t = new JLabel("👤 Profile Information");
        t.setFont(new Font("Segoe UI", Font.BOLD, 18)); t.setForeground(TEXT_P);
        card.add(t, g);

        g.gridy = 1; card.add(lbl("Full Name:"), g);
        g.gridy = 2; nameField = fld(user.getFullName()); card.add(nameField, g);
        g.gridy = 3; card.add(lbl("Email:"), g);
        g.gridy = 4; emailField = fld(user.getEmail()); emailField.setEditable(false); emailField.setForeground(TEXT_S); card.add(emailField, g);
        g.gridy = 5; card.add(lbl("Phone:"), g);
        g.gridy = 6; phoneField = fld(user.getPhone()); card.add(phoneField, g);
        g.gridy = 7; card.add(lbl("NIC:"), g);
        g.gridy = 8; nicField = fld(user.getNic()); card.add(nicField, g);
        g.gridy = 9; card.add(lbl("Address:"), g);
        g.gridy = 10; addressField = fld(user.getAddress()); card.add(addressField, g);

        JButton saveBtn = new JButton("Save Changes");
        saveBtn.setBackground(BRAND); saveBtn.setForeground(Color.WHITE);
        saveBtn.setFocusPainted(false); saveBtn.setBorderPainted(false);
        saveBtn.addActionListener(e -> saveProfile());
        g.gridy = 11; card.add(saveBtn, g);
        return card;
    }

    private JPanel buildPasswordCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(CARD);
        card.setBorder(new CompoundBorder(new LineBorder(new Color(40,45,75)), new EmptyBorder(30,30,30,30)));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL; g.insets = new Insets(7,0,7,0); g.gridwidth = 2;

        g.gridy = 0;
        JLabel t = new JLabel("🔒 Change Password");
        t.setFont(new Font("Segoe UI", Font.BOLD, 18)); t.setForeground(TEXT_P);
        card.add(t, g);

        g.gridy = 1; card.add(lbl("Current Password:"), g);
        g.gridy = 2; currPassField = new JPasswordField(); currPassField.setPreferredSize(new Dimension(280, 36)); card.add(currPassField, g);
        g.gridy = 3; card.add(lbl("New Password:"), g);
        g.gridy = 4; newPassField = new JPasswordField(); newPassField.setPreferredSize(new Dimension(280, 36)); card.add(newPassField, g);
        g.gridy = 5; card.add(lbl("Confirm New Password:"), g);
        g.gridy = 6; confirmPassField = new JPasswordField(); confirmPassField.setPreferredSize(new Dimension(280, 36)); card.add(confirmPassField, g);

        g.gridy = 7;
        JLabel hint = new JLabel("<html><small>8+ chars, uppercase, lowercase, digit, symbol</small></html>");
        hint.setForeground(TEXT_S); card.add(hint, g);

        JButton chgBtn = new JButton("Update Password");
        chgBtn.setBackground(new Color(220, 40, 40)); chgBtn.setForeground(Color.WHITE);
        chgBtn.setFocusPainted(false); chgBtn.setBorderPainted(false);
        chgBtn.addActionListener(e -> changePassword());
        g.gridy = 8; card.add(chgBtn, g);
        return card;
    }

    private void saveProfile() {
        user.setFullName(nameField.getText().trim());
        user.setPhone(phoneField.getText().trim());
        user.setNic(nicField.getText().trim());
        user.setAddress(addressField.getText().trim());
        if (new UserDAO().updateProfile(user)) {
            JOptionPane.showMessageDialog(this, "Profile updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update profile.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void changePassword() {
        String curr    = new String(currPassField.getPassword());
        String newPass = new String(newPassField.getPassword());
        String confirm = new String(confirmPassField.getPassword());
        if (!newPass.equals(confirm)) { warn("New passwords do not match."); return; }
        if (new AuthService().changePassword(user.getUserId(), curr, newPass)) {
            JOptionPane.showMessageDialog(this, "Password changed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            currPassField.setText(""); newPassField.setText(""); confirmPassField.setText("");
        } else {
            warn("Failed. Current password may be wrong or new password too weak.");
        }
    }

    private JTextField fld(String val) {
        JTextField f = new JTextField(val != null ? val : "");
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setPreferredSize(new Dimension(280, 36));
        return f;
    }

    private JLabel lbl(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setForeground(TEXT_S);
        return l;
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.WARNING_MESSAGE);
    }
}
