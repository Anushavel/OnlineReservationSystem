
package com.reservation;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class CancellationFrame extends JFrame {

    private JTextField pnrField;
    private JLabel passengerLabel;
    private JLabel trainLabel;
    private JLabel dateLabel;
    private JLabel sourceLabel;
    private JLabel destinationLabel;

    private JButton cancelButton;

    public CancellationFrame() {

        setTitle("Ticket Cancellation");
        setSize(550, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel panel = new JPanel(null);
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("Cancel Train Ticket");
        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setBounds(135, 25, 300, 35);
        panel.add(title);

        JLabel pnrLabel = new JLabel("Enter PNR Number:");
        pnrLabel.setBounds(40, 100, 150, 30);
        panel.add(pnrLabel);

        pnrField = new JTextField();
        pnrField.setBounds(190, 100, 200, 30);
        panel.add(pnrField);

        JButton searchButton = new JButton("Search");
        searchButton.setBounds(190, 145, 120, 35);
        panel.add(searchButton);

        JLabel passengerTitle = new JLabel("Passenger Name:");
        passengerTitle.setBounds(40, 220, 150, 25);
        panel.add(passengerTitle);

        passengerLabel = createValueLabel(panel, 200, 220);

        JLabel trainTitle = new JLabel("Train:");
        trainTitle.setBounds(40, 260, 150, 25);
        panel.add(trainTitle);

        trainLabel = createValueLabel(panel, 200, 260);

        JLabel dateTitle = new JLabel("Journey Date:");
        dateTitle.setBounds(40, 300, 150, 25);
        panel.add(dateTitle);

        dateLabel = createValueLabel(panel, 200, 300);

        JLabel sourceTitle = new JLabel("Source:");
        sourceTitle.setBounds(40, 340, 150, 25);
        panel.add(sourceTitle);

        sourceLabel = createValueLabel(panel, 200, 340);

        JLabel destinationTitle = new JLabel("Destination:");
        destinationTitle.setBounds(40, 380, 150, 25);
        panel.add(destinationTitle);

        destinationLabel = createValueLabel(panel, 200, 380);

        cancelButton = new JButton("Cancel Ticket");
        cancelButton.setBounds(170, 440, 200, 40);
        cancelButton.setBackground(new Color(255, 65, 80));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setEnabled(false);
        panel.add(cancelButton);

        searchButton.addActionListener(e -> searchTicket());

        cancelButton.addActionListener(e -> cancelTicket());

        add(panel);
        setVisible(true);
    }

    private JLabel createValueLabel(
            JPanel panel, int x, int y) {

        JLabel label = new JLabel("-");
        label.setBounds(x, y, 300, 25);
        panel.add(label);

        return label;
    }

    private void searchTicket() {

        String pnr = pnrField.getText().trim();

        if (pnr.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter PNR number!");
            return;
        }

        if (!pnr.matches("\\d+")) {
            JOptionPane.showMessageDialog(this,
                    "PNR must contain only numbers!");
            return;
        }

        String sql = "SELECT * FROM reservations WHERE pnr = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, Long.parseLong(pnr));

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    passengerLabel.setText(
                            result.getString("passenger_name"));

                    trainLabel.setText(
                            result.getString("train_number") + " - " +
                                    result.getString("train_name"));

                    dateLabel.setText(
                            result.getDate("journey_date").toString());

                    sourceLabel.setText(
                            result.getString("source"));

                    destinationLabel.setText(
                            result.getString("destination"));

                    cancelButton.setEnabled(true);

                } else {

                    clearDetails();

                    JOptionPane.showMessageDialog(this,
                            "No reservation found for this PNR!");

                }
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(this,
                    "Search Error: " + ex.getMessage());
        }
    }

    private void cancelTicket() {

        String pnr = pnrField.getText().trim();

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to cancel this ticket?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM reservations WHERE pnr = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, Long.parseLong(pnr));

            int rows = statement.executeUpdate();

            if (rows > 0) {

                JOptionPane.showMessageDialog(this,
                        "Ticket cancelled successfully!");

                clearDetails();
                pnrField.setText("");

            } else {

                JOptionPane.showMessageDialog(this,
                        "Reservation not found!");
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(this,
                    "Cancellation Error: " + ex.getMessage());
        }
    }

    private void clearDetails() {

        passengerLabel.setText("-");
        trainLabel.setText("-");
        dateLabel.setText("-");
        sourceLabel.setText("-");
        destinationLabel.setText("-");

        cancelButton.setEnabled(false);
    }
}

