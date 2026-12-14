
package com.reservation;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class RegisterFrame extends JFrame {

    public RegisterFrame() {

        setTitle("User Registration");
        setSize(450, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel panel = new JPanel(null);
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("Create New Account");
        title.setFont(new Font("Arial", Font.BOLD, 23));
        title.setBounds(90, 35, 280, 35);

        JLabel nameLabel = new JLabel("Full Name");
        nameLabel.setBounds(40, 110, 100, 25);

        JTextField nameField = new JTextField();
        nameField.setBounds(150, 110, 230, 30);

        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setBounds(40, 165, 100, 25);

        JTextField usernameField = new JTextField();
        usernameField.setBounds(150, 165, 230, 30);

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setBounds(40, 220, 100, 25);

        JPasswordField passwordField = new JPasswordField();
        passwordField.setBounds(150, 220, 230, 30);

        JButton registerButton = new JButton("Register");
        registerButton.setBounds(120, 300, 200, 40);
        registerButton.setBackground(new Color(255, 65, 80));
        registerButton.setForeground(Color.WHITE);

        registerButton.addActionListener(e -> {

            String name = nameField.getText().trim();
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {

                JOptionPane.showMessageDialog(this,
                        "Please fill all fields!");

            } else if (password.length() < 6) {

                JOptionPane.showMessageDialog(this,
                        "Password must contain at least 6 characters!");

            } else {

                try {

                    String hashedPassword =
                            PasswordUtil.hashPassword(password);

                    String sql = "INSERT INTO users (full_name, username, password) VALUES (?, ?, ?)";

                    try (Connection connection = DBConnection.getConnection();
                         PreparedStatement statement =
                                 connection.prepareStatement(sql)) {

                        statement.setString(1, name);
                        statement.setString(2, username);
                        statement.setString(3, hashedPassword);

                        statement.executeUpdate();

                        JOptionPane.showMessageDialog(this,
                                "Registration successful!");

                        dispose();
                    }

                } catch (SQLException ex) {

                    if (ex.getErrorCode() == 1062) {
                        JOptionPane.showMessageDialog(this,
                                "Username already exists!");
                    } else {
                        JOptionPane.showMessageDialog(this,
                                "Database Error: " + ex.getMessage());
                    }

                } catch (Exception ex) {

                    JOptionPane.showMessageDialog(this,
                            "Error: " + ex.getMessage());
                }
            }
        });

        panel.add(title);
        panel.add(nameLabel);
        panel.add(nameField);
        panel.add(usernameLabel);
        panel.add(usernameField);
        panel.add(passwordLabel);
        panel.add(passwordField);
        panel.add(registerButton);

        add(panel);
        setVisible(true);
    }
}
