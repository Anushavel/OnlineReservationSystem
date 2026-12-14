
package com.reservation;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.Random;

public class ReservationFrame extends JFrame {

    private JTextField passengerField;
    private JComboBox<String> trainBox;
    private JTextField trainNameField;
    private JComboBox<String> classBox;
    private JTextField dateField;
    private JTextField sourceField;
    private JTextField destinationField;

    public ReservationFrame() {

        setTitle("Train Ticket Reservation");
        setSize(550, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel panel = new JPanel(null);
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("Book Your Train Ticket");
        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setBounds(115, 25, 350, 35);
        panel.add(title);

        // PASSENGER NAME
        addLabel(panel, "Passenger Name", 50, 90);
        passengerField = addTextField(panel, 210, 90);

        // TRAIN NUMBER
        addLabel(panel, "Train Number", 50, 145);

        trainBox = new JComboBox<>();
        trainBox.setBounds(210, 145, 260, 30);
        panel.add(trainBox);

        // TRAIN NAME
        addLabel(panel, "Train Name", 50, 200);
        trainNameField = addTextField(panel, 210, 200);
        trainNameField.setEditable(false);

        // TRAVEL CLASS
        addLabel(panel, "Travel Class", 50, 255);

        classBox = new JComboBox<>(
                new String[]{
                        "Sleeper",
                        "AC 3 Tier",
                        "AC 2 Tier",
                        "AC First Class"
                }
        );

        classBox.setBounds(210, 255, 260, 30);
        panel.add(classBox);

        // JOURNEY DATE
        addLabel(panel, "Journey Date (YYYY-MM-DD)", 50, 310);

        dateField = addTextField(panel, 210, 310);
        dateField.setText(
                LocalDate.now().plusDays(1).toString()
        );

        // SOURCE
        addLabel(panel, "Source", 50, 365);
        sourceField = addTextField(panel, 210, 365);
        sourceField.setEditable(false);

        // DESTINATION
        addLabel(panel, "Destination", 50, 420);
        destinationField = addTextField(panel, 210, 420);
        destinationField.setEditable(false);

        // BOOK TICKET BUTTON
        JButton bookButton = new JButton("Book Ticket");
        bookButton.setBounds(70, 490, 180, 45);
        bookButton.setBackground(new Color(255, 65, 80));
        bookButton.setForeground(Color.WHITE);
        panel.add(bookButton);

        // CANCEL TICKET BUTTON
        JButton cancelButton = new JButton("Cancel Ticket");
        cancelButton.setBounds(280, 490, 180, 45);
        cancelButton.setBackground(new Color(50, 80, 150));
        cancelButton.setForeground(Color.WHITE);
        panel.add(cancelButton);

        // LOGOUT BUTTON
        JButton logoutButton = new JButton("Logout");
        logoutButton.setBounds(190, 550, 150, 35);
        logoutButton.setBackground(Color.DARK_GRAY);
        logoutButton.setForeground(Color.WHITE);
        panel.add(logoutButton);

        // LOAD TRAINS
        loadTrains();

        trainBox.addActionListener(e -> updateTrainDetails());

        if (trainBox.getItemCount() > 0) {
            trainBox.setSelectedIndex(0);
            updateTrainDetails();
        }

        // BUTTON ACTIONS
        bookButton.addActionListener(e -> bookTicket());

        cancelButton.addActionListener(e ->
                new CancellationFrame()
        );

        logoutButton.addActionListener(e -> {

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to logout?",
                    "Logout Confirmation",
                    JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {
                dispose();
                new LoginFrame();
            }
        });

        add(panel);
        setVisible(true);
    }

    // ADD LABEL
    private void addLabel(JPanel panel, String text, int x, int y) {

        JLabel label = new JLabel(text);
        label.setBounds(x, y, 180, 30);
        panel.add(label);
    }

    // ADD TEXT FIELD
    private JTextField addTextField(JPanel panel, int x, int y) {

        JTextField field = new JTextField();
        field.setBounds(x, y, 260, 30);
        panel.add(field);

        return field;
    }

    // LOAD TRAINS FROM DATABASE
    private void loadTrains() {

        String sql = "SELECT train_number, train_name FROM trains";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                trainBox.addItem(
                        result.getInt("train_number") + " - " +
                                result.getString("train_name")
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(this,
                    "Unable to load trains: " + e.getMessage());
        }
    }

    // UPDATE TRAIN DETAILS
    private void updateTrainDetails() {

        String selectedTrain =
                (String) trainBox.getSelectedItem();

        if (selectedTrain == null) {
            return;
        }

        int trainNumber =
                Integer.parseInt(selectedTrain.split(" - ")[0]);

        String sql =
                "SELECT train_name, source, destination " +
                        "FROM trains WHERE train_number = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, trainNumber);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    trainNameField.setText(
                            result.getString("train_name"));

                    sourceField.setText(
                            result.getString("source"));

                    destinationField.setText(
                            result.getString("destination"));
                }
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(this,
                    "Unable to fetch train details: " + e.getMessage());
        }
    }

    // BOOK TICKET
    private void bookTicket() {

        String passenger =
                passengerField.getText().trim();

        String selectedTrain =
                (String) trainBox.getSelectedItem();

        String travelClass =
                (String) classBox.getSelectedItem();

        String journeyDate =
                dateField.getText().trim();

        if (passenger.isEmpty() ||
                selectedTrain == null ||
                journeyDate.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please fill all required fields!");

            return;
        }

        LocalDate date;

        try {

            date = LocalDate.parse(journeyDate);

            if (!date.isAfter(LocalDate.now())) {

                JOptionPane.showMessageDialog(this,
                        "Journey date must be in the future!");

                return;
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(this,
                    "Enter date in YYYY-MM-DD format!");

            return;
        }

        int trainNumber =
                Integer.parseInt(selectedTrain.split(" - ")[0]);

        long pnr =
                Math.abs(new Random().nextLong() % 9000000000L)
                        + 1000000000L;

        String sql =
                "INSERT INTO reservations " +
                        "(pnr, passenger_name, train_number, train_name, " +
                        "travel_class, journey_date, source, destination) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, pnr);
            statement.setString(2, passenger);
            statement.setInt(3, trainNumber);
            statement.setString(4, trainNameField.getText());
            statement.setString(5, travelClass);
            statement.setDate(6, java.sql.Date.valueOf(date));
            statement.setString(7, sourceField.getText());
            statement.setString(8, destinationField.getText());

            statement.executeUpdate();

            JOptionPane.showMessageDialog(this,
                    "Ticket booked successfully!\nYour PNR: " + pnr);

            dispose();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(this,
                    "Booking failed: " + e.getMessage());
        }
    }
}
