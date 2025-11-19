package com.example.pos;

import javax.swing.*;
import java.awt.*;

public class LoginGUI extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private final AuthService authService = new AuthService();

    public LoginGUI() {
        setTitle("Login");
        setSize(360, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(3, 2, 10, 10));

        JLabel usernameLabel = new JLabel("Username:");
        JLabel passwordLabel = new JLabel("Password:");

        usernameField = new JTextField();
        passwordField = new JPasswordField();

        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Register");

        add(usernameLabel); add(usernameField);
        add(passwordLabel); add(passwordField);
        add(loginButton); add(registerButton);

        loginButton.addActionListener(e -> doLogin());
        registerButton.addActionListener(e -> new RegisterGUI().setVisible(true));

        setLocationRelativeTo(null);
    }

    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (authService.login(username, password)) {
            User u = authService.getCurrentUser();
            JOptionPane.showMessageDialog(this, "Welcome " + u.getUsername() + " (" + u.getRole() + ")", "Success", JOptionPane.INFORMATION_MESSAGE);
            new MainFrame(authService).setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginGUI().setVisible(true));
    }
}
