package com.hotel.dialog;

import com.hotel.frame.HotelManagerCardFrame;
import com.hotel.model.HotelModel;
import com.hotel.process.Manager;
import com.hotel.util.DBQueries;
import org.json.JSONObject;

import javax.smartcardio.CardException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class CustomerDetailDialog extends JDialog {
    private JSONObject customerData;
    private HotelManagerCardFrame parentFrame;
    private DBQueries dbQueries;
    private JTabbedPane tabbedPane;

    public CustomerDetailDialog(JFrame parent, JSONObject customerData, HotelManagerCardFrame parentFrame) {
        super(parent, "Chi tiết khách hàng", true);
        this.customerData = customerData;
        this.parentFrame = parentFrame;
        this.dbQueries = new DBQueries();
        
        setSize(800, 600);
        setLocationRelativeTo(parent);
        setResizable(true);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel infoPanel = createInfoPanel();
        mainPanel.add(infoPanel, BorderLayout.NORTH);

        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Lịch sử nạp tiền", createRechargeHistoryPanel());
        tabbedPane.addTab("Lịch sử sử dụng dịch vụ", createServiceUsageHistoryPanel());
        tabbedPane.addTab("Lịch sử đổi PIN", createPinChangeHistoryPanel());
        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton connectButton = new JButton("Kết nối");
        connectButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        connectButton.setPreferredSize(new Dimension(200, 40));
        connectButton.addActionListener(e -> connectToCustomerCard());
        buttonPanel.add(connectButton);

        JButton closeButton = new JButton("Đóng");
        closeButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        closeButton.setPreferredSize(new Dimension(200, 40));
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createInfoPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Thông tin khách hàng"));
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.anchor = GridBagConstraints.WEST;

        Font labelFont = new Font("Segoe UI", Font.BOLD, 14);
        Font valueFont = new Font("Segoe UI", Font.PLAIN, 14);

        String[] labels = {"ID thẻ:", "Tên khách hàng:", "Số điện thoại:", "Địa chỉ:", "Số phòng:", "Thời gian check-in:", "Thời gian check-out:"};
        String[] keys = {"id", "customer_name", "customer_phone", "customer_address", "room_number", "time_checkin", "time_checkout"};

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0;
            gbc.gridy = i;
            gbc.weightx = 0.0;
            JLabel label = new JLabel(labels[i]);
            label.setFont(labelFont);
            panel.add(label, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            JLabel value = new JLabel(customerData.optString(keys[i], ""));
            value.setFont(valueFont);
            value.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            value.setOpaque(true);
            value.setBackground(new Color(250, 250, 250));
            panel.add(value, gbc);
        }

        return panel;
    }

    private JPanel createRechargeHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        String[] columnNames = {"ID thẻ", "Số tiền", "Thời gian"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        try {
            List<JSONObject> history = dbQueries.getRechargeHistory(customerData.getString("id"));
            for (JSONObject record : history) {
                Object[] row = {
                        record.optString("id", ""),
                        record.optString("amount", ""),
                        record.optString("recharge_time", "")
                };
                model.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Lỗi khi tải lịch sử nạp tiền: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }

        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createServiceUsageHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        String[] columnNames = {"ID thẻ", "Tên khách hàng", "Số điện thoại", "Tên dịch vụ", "Số tiền"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        try {
            List<JSONObject> history = dbQueries.getServiceUsageHistory(customerData.getString("id"));
            for (JSONObject record : history) {
                Object[] row = {
                        record.optString("id", ""),
                        record.optString("customer_name", ""),
                        record.optString("customer_phone", ""),
                        record.optString("service_name", ""),
                        record.optString("money", "")
                };
                model.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Lỗi khi tải lịch sử sử dụng dịch vụ: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }

        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createPinChangeHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        String[] columnNames = {"ID thẻ", "Thời gian đổi PIN"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        try {
            List<JSONObject> history = dbQueries.getPinChangeHistory(customerData.getString("id"));
            for (JSONObject record : history) {
                Object[] row = {
                        record.optString("id", ""),
                        record.optString("change_time", "")
                };
                model.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Lỗi khi tải lịch sử đổi PIN: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }

        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void connectToCustomerCard() {
        Manager manager = Manager.getInstance();
        try {
            manager.connect();
        } catch (CardException e) {
            throw new RuntimeException(e);
        }

        HotelModel hotelModel = manager.getCardHotelInfo();
        if (hotelModel != null && hotelModel.getIdCard().equals(customerData.getString("id"))) {
            CardStatusDialog statusDialog = new CardStatusDialog(parentFrame, manager);
            statusDialog.setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Thông tin thẻ này hiện chưa được kết nối!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}

