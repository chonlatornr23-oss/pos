package com.example.pos;

import javax.swing.*;
import java.awt.*;

public class RegisterGUI extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JComboBox<Role> cbRole;

    public RegisterGUI() {
        setTitle("Register");
        setSize(400, 320);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new GridLayout(5, 2, 10, 10));

        JLabel usernameLabel = new JLabel("Username:");
        JLabel passwordLabel = new JLabel("Password:");
        JLabel confirmPasswordLabel = new JLabel("Confirm password:");
        JLabel roleLabel = new JLabel("Role:");

        usernameField = new JTextField();
        passwordField = new JPasswordField();
        confirmPasswordField = new JPasswordField();
        cbRole = new JComboBox<>(Role.values());

        JButton registerButton = new JButton("Register");
        JButton cancelButton = new JButton("Cancel");

        add(usernameLabel); add(usernameField);
        add(passwordLabel); add(passwordField);
        add(confirmPasswordLabel); add(confirmPasswordField);
        add(roleLabel); add(cbRole);
        add(registerButton); add(cancelButton);

        registerButton.addActionListener(e -> registerUser());
        cancelButton.addActionListener(e -> dispose());

        setLocationRelativeTo(null);
    }

    private void registerUser() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        Role role = (Role) cbRole.getSelectedItem();

        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (username.contains(" ")) {
            JOptionPane.showMessageDialog(this, "Username must not contain spaces", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this, "Password must be at least 6 characters", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        UserDAO userDAO = new UserDAO();
        boolean success = userDAO.register(username, password, role == null ? Role.CASHIER : role);

        if (success) {
            JOptionPane.showMessageDialog(this, "Registration successful", "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Registration failed (username may already exist)", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
