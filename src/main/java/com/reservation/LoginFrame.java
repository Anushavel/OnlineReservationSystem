
package com.reservation;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginFrame extends JFrame {

    public LoginFrame() {

        setTitle("Train Ticket Reservation System");
        setSize(900, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        // MAIN PANEL
        JPanel mainPanel = new JPanel(new GridLayout(1, 2));

        // LEFT PANEL - BACKGROUND IMAGE
        JPanel leftPanel = new JPanel() {

            Image backgroundImage;

            {
                java.net.URL imageURL =
                        getClass().getResource("/images/train_background.jpg");

                if (imageURL != null) {
                    backgroundImage = new ImageIcon(imageURL).getImage();
                }
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                if (backgroundImage != null) {
                    g.drawImage(backgroundImage, 0, 0,
                            getWidth(), getHeight(), this);
                } else {
                    g.setColor(new Color(20, 40, 70));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };

        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(
                BorderFactory.createEmptyBorder(150, 30, 30, 30));

        JLabel heading = new JLabel("Train Ticket");
        heading.setFont(new Font("Arial", Font.BOLD, 34));
        heading.setForeground(Color.WHITE);
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subHeading = new JLabel("Reservation System");
        subHeading.setFont(new Font("Arial", Font.BOLD, 27));
        subHeading.setForeground(Color.WHITE);
        subHeading.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton availableButton =
                new JButton("See Available Trains");
        availableButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        availableButton.addActionListener(e ->
                new AvailableTrainsFrame());

        leftPanel.add(heading);
        leftPanel.add(Box.createVerticalStrut(10));
        leftPanel.add(subHeading);
        leftPanel.add(Box.createVerticalStrut(30));
        leftPanel.add(availableButton);

        // RIGHT PANEL - LOGIN FORM
        JPanel rightPanel = new JPanel();
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setLayout(null);

        // TRAIN LOGO
        java.net.URL logoURL =
                getClass().getResource("/images/train_logo.png");

        if (logoURL != null) {

            ImageIcon originalIcon = new ImageIcon(logoURL);

            Image scaledImage = originalIcon.getImage()
                    .getScaledInstance(100, 100, Image.SCALE_SMOOTH);

            JLabel logo = new JLabel(new ImageIcon(scaledImage));
            logo.setBounds(200, 35, 100, 100);

            rightPanel.add(logo);

        } else {
            System.out.println("Train logo not found!");
        }

        JLabel loginTitle = new JLabel("User Login");
        loginTitle.setFont(new Font("Arial", Font.BOLD, 27));
        loginTitle.setBounds(165, 145, 200, 40);

        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setBounds(80, 215, 100, 25);

        JTextField usernameField = new JTextField();
        usernameField.setBounds(80, 245, 340, 35);

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setBounds(80, 295, 100, 25);

        JPasswordField passwordField = new JPasswordField();
        passwordField.setBounds(80, 325, 340, 35);

        JButton loginButton = new JButton("Login");
        loginButton.setBounds(80, 390, 160, 40);
        loginButton.setBackground(new Color(255, 65, 80));
        loginButton.setForeground(Color.WHITE);

        JButton registerButton = new JButton("Register");
        registerButton.setBounds(260, 390, 160, 40);
        registerButton.setBackground(new Color(255, 65, 80));
        registerButton.setForeground(Color.WHITE);

        // LOGIN BUTTON - DATABASE CONNECTION
        loginButton.addActionListener(e -> {

            String username = usernameField.getText().trim();

            String password =
                    new String(passwordField.getPassword());

            if (username.isEmpty() || password.isEmpty()) {

                JOptionPane.showMessageDialog(this,
                        "Please enter username and password!");

                return;
            }

            String sql =
                    "SELECT password FROM users WHERE username = ?";

            try (Connection connection = DBConnection.getConnection();
                 PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setString(1, username);

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {

                        String storedHash =
                                result.getString("password");

                        boolean valid =
                                PasswordUtil.verifyPassword(
                                        password, storedHash);

                        if (valid) {

                            JOptionPane.showMessageDialog(this,
                                    "Login successful! Welcome " + username);

                            dispose();

                            new ReservationFrame();

                        } else {

                            JOptionPane.showMessageDialog(this,
                                    "Incorrect password!");
                        }

                    } else {

                        JOptionPane.showMessageDialog(this,
                                "Username not found!");
                    }
                }

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(this,
                        "Login Error: " + ex.getMessage());

                ex.printStackTrace();
            }
        });

        // REGISTER BUTTON
        registerButton.addActionListener(e -> new RegisterFrame());

        rightPanel.add(loginTitle);
        rightPanel.add(usernameLabel);
        rightPanel.add(usernameField);
        rightPanel.add(passwordLabel);
        rightPanel.add(passwordField);
        rightPanel.add(loginButton);
        rightPanel.add(registerButton);

        mainPanel.add(leftPanel);
        mainPanel.add(rightPanel);

        add(mainPanel);

        setVisible(true);
    }
}
