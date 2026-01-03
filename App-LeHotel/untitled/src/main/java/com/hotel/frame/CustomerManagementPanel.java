package com.hotel.frame;

import com.hotel.dialog.CustomerDetailDialog;
import com.hotel.util.DBQueries;
import org.json.JSONObject;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class CustomerManagementPanel {
    private JPanel panel;
    private JFrame parentFrame;
    private JTable customerTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private DBQueries dbQueries;

    public CustomerManagementPanel(JFrame parent) {
        this.parentFrame = parent;
        this.dbQueries = new DBQueries();
        panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(240, 240, 240));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel searchPanel = createSearchPanel();
        panel.add(searchPanel, BorderLayout.NORTH);

        JPanel tablePanel = createTablePanel();
        panel.add(tablePanel, BorderLayout.CENTER);

        loadCustomers();
    }

    private JPanel createSearchPanel() {
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchPanel.setBackground(new Color(240, 240, 240));
        searchPanel.setBorder(BorderFactory.createTitledBorder("Tìm kiếm khách hàng"));

        JLabel searchLabel = new JLabel("Tìm kiếm:");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        searchPanel.add(searchLabel);

        searchField = new JTextField(30);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.addActionListener(e -> searchCustomers());
        searchPanel.add(searchField);

        JButton searchButton = new JButton("Tìm kiếm");
        searchButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        searchButton.addActionListener(e -> searchCustomers());
        searchPanel.add(searchButton);

        JButton refreshButton = new JButton("Làm mới");
        refreshButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        refreshButton.addActionListener(e -> loadCustomers());
        searchPanel.add(refreshButton);

        return searchPanel;
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createTitledBorder("Danh sách khách hàng"));

        String[] columnNames = {"ID thẻ", "Tên khách hàng", "Số điện thoại", "Địa chỉ", "Số phòng", "Thời gian check-in", "Thời gian check-out"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        customerTable = new JTable(tableModel);
        customerTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        customerTable.setRowHeight(30);
        customerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        customerTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        customerTable.getTableHeader().setReorderingAllowed(false);

        customerTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int row = customerTable.getSelectedRow();
                    if (row >= 0) {
                        showCustomerDetail(row);
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(customerTable);
        scrollPane.setPreferredSize(new Dimension(1200, 500));
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        return tablePanel;
    }

    private void loadCustomers() {
        try {
            List<JSONObject> customers = dbQueries.getAllCustomers();
            updateTable(customers);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(parentFrame,
                    "Lỗi khi tải danh sách khách hàng: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void searchCustomers() {
        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            loadCustomers();
            return;
        }

        try {
            List<JSONObject> customers = dbQueries.searchCustomers(searchTerm);
            updateTable(customers);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(parentFrame,
                    "Lỗi khi tìm kiếm khách hàng: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateTable(List<JSONObject> customers) {
        tableModel.setRowCount(0);
        for (JSONObject customer : customers) {
            Object[] row = {
                    customer.optString("id", ""),
                    customer.optString("customer_name", ""),
                    customer.optString("customer_phone", ""),
                    customer.optString("customer_address", ""),
                    customer.optString("room_number", ""),
                    customer.optString("time_checkin", ""),
                    customer.optString("time_checkout", "")
            };
            tableModel.addRow(row);
        }
    }

    private void showCustomerDetail(int row) {
        String customerId = (String) tableModel.getValueAt(row, 0);
        String customerName = (String) tableModel.getValueAt(row, 1);
        String customerPhone = (String) tableModel.getValueAt(row, 2);
        String customerAddress = (String) tableModel.getValueAt(row, 3);
        String roomNumber = (String) tableModel.getValueAt(row, 4);
        String timeCheckin = (String) tableModel.getValueAt(row, 5);
        String timeCheckout = (String) tableModel.getValueAt(row, 6);

        JSONObject customerData = new JSONObject();
        customerData.put("id", customerId);
        customerData.put("customer_name", customerName);
        customerData.put("customer_phone", customerPhone);
        customerData.put("customer_address", customerAddress);
        customerData.put("room_number", roomNumber);
        customerData.put("time_checkin", timeCheckin);
        customerData.put("time_checkout", timeCheckout);

        CustomerDetailDialog dialog = new CustomerDetailDialog(parentFrame, customerData, (HotelManagerCardFrame) parentFrame);
        dialog.setVisible(true);
    }

    public JPanel getPanel() {
        return panel;
    }
}

