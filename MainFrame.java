package com.example.pos;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    public MainFrame(AuthService auth) {
        setTitle("Simple POS");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("POS", new POSPanel(auth));
        tabs.addTab("Products", new ProductPanel());
        if (auth.hasRole(Role.ADMIN)) {
            tabs.addTab("Users", new UsersPanel());
        }

        add(tabs, BorderLayout.CENTER);
    }
}
