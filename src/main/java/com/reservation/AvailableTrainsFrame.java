
package com.reservation;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AvailableTrainsFrame extends JFrame {

    public AvailableTrainsFrame() {

        setTitle("Available Trains");
        setSize(750, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Available Trains", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 26));

        panel.add(title, BorderLayout.NORTH);

        String[] columns = {
                "Train Number",
                "Train Name",
                "Source",
                "Destination"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 14));

        JScrollPane scrollPane = new JScrollPane(table);

        panel.add(scrollPane, BorderLayout.CENTER);

        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(closeButton);

        panel.add(bottomPanel, BorderLayout.SOUTH);

        add(panel);

        loadTrains(model);

        setVisible(true);
    }

    private void loadTrains(DefaultTableModel model) {

        String sql = "SELECT * FROM trains ORDER BY train_number";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                model.addRow(new Object[]{
                        result.getInt("train_number"),
                        result.getString("train_name"),
                        result.getString("source"),
                        result.getString("destination")
                });
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(this,
                    "Unable to load trains: " + e.getMessage());
        }
    }
}

