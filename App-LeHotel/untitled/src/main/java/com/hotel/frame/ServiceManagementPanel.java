package com.hotel.frame;

import com.hotel.util.DBQueries;
import org.json.JSONObject;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ServiceManagementPanel {
    private JPanel panel;
    private JFrame parentFrame;
    private JTable serviceTable;
    private DefaultTableModel tableModel;
    private DBQueries dbQueries;

    public ServiceManagementPanel(JFrame parent) {
        this.parentFrame = parent;
        this.dbQueries = new DBQueries();
        panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(240, 240, 240));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel buttonPanel = createButtonPanel();
        panel.add(buttonPanel, BorderLayout.NORTH);

        JPanel tablePanel = createTablePanel();
        panel.add(tablePanel, BorderLayout.CENTER);

        loadServices();
    }

    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttonPanel.setBackground(new Color(240, 240, 240));
        buttonPanel.setBorder(BorderFactory.createTitledBorder("Thao tác"));

        JButton addButton = new JButton("Thêm dịch vụ");
        addButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        addButton.addActionListener(e -> showAddServiceDialog());
        buttonPanel.add(addButton);

        JButton editButton = new JButton("Sửa dịch vụ");
        editButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        editButton.addActionListener(e -> showEditServiceDialog());
        buttonPanel.add(editButton);

        JButton deleteButton = new JButton("Xóa dịch vụ");
        deleteButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        deleteButton.addActionListener(e -> deleteService());
        buttonPanel.add(deleteButton);

        JButton refreshButton = new JButton("Làm mới");
        refreshButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        refreshButton.addActionListener(e -> loadServices());
        buttonPanel.add(refreshButton);

        return buttonPanel;
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createTitledBorder("Danh sách dịch vụ"));

        String[] columnNames = {"ID", "Tên dịch vụ", "Giá", "Đơn vị"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        serviceTable = new JTable(tableModel);
        serviceTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        serviceTable.setRowHeight(30);
        serviceTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        serviceTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        serviceTable.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(serviceTable);
        scrollPane.setPreferredSize(new Dimension(1200, 500));
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        return tablePanel;
    }

    private void loadServices() {
        try {
            List<JSONObject> services = dbQueries.getAllService();
            updateTable(services);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(parentFrame,
                    "Lỗi khi tải danh sách dịch vụ: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateTable(List<JSONObject> services) {
        tableModel.setRowCount(0);
        for (JSONObject service : services) {
            System.out.println(service);
            Object[] row = {
                    service.optString("id", ""),
                    service.optString("name", ""),
                    formatPrice(service.optString("price_per_unit", "0")),
                    service.optString("unit", "")
            };
            tableModel.addRow(row);
        }
    }

    private String formatPrice(String priceStr) {
        try {
            double price = Double.parseDouble(priceStr);
            return String.format("%,.0f VND", price);
        } catch (NumberFormatException e) {
            return priceStr + " VND";
        }
    }

    private void showAddServiceDialog() {
        JDialog dialog = new JDialog(parentFrame, "Thêm dịch vụ", true);
        dialog.setSize(500, 300);
        dialog.setLocationRelativeTo(parentFrame);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel nameLabel = new JLabel("Tên dịch vụ:");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(nameLabel, gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        JTextField nameField = new JTextField(20);
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0.0;
        JLabel priceLabel = new JLabel("Giá:");
        priceLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(priceLabel, gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        JTextField priceField = new JTextField(20);
        priceField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(priceField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0.0;
        JLabel unitLabel = new JLabel("Đơn vị:");
        unitLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(unitLabel, gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        JTextField unitField = new JTextField(20);
        priceField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(unitField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton saveButton = new JButton("Lưu");
        saveButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        saveButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String priceStr = priceField.getText().trim();
            String unit =  unitField.getText().trim();
            
            if (name.isEmpty() || priceStr.isEmpty()) {
                JOptionPane.showMessageDialog(dialog,
                        "Vui lòng nhập đầy đủ thông tin!",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                double price = Double.parseDouble(priceStr);
                dbQueries.insertService(name, price,unit);
                JOptionPane.showMessageDialog(dialog,
                        "Thêm dịch vụ thành công!",
                        "Thành công",
                        JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                loadServices();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Giá phải là số hợp lệ!",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Lỗi khi thêm dịch vụ: " + ex.getMessage(),
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
        buttonPanel.add(saveButton);

        JButton cancelButton = new JButton("Hủy");
        cancelButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        cancelButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(cancelButton);

        panel.add(buttonPanel, gbc);
        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showEditServiceDialog() {
        int selectedRow = serviceTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(parentFrame,
                    "Vui lòng chọn dịch vụ cần sửa!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String serviceId = (String) tableModel.getValueAt(selectedRow, 0);
        String serviceName = (String) tableModel.getValueAt(selectedRow, 1);
        String priceStr = ((String) tableModel.getValueAt(selectedRow, 2)).replaceAll("[^0-9.]", "");
        String unitOld = (String) tableModel.getValueAt(selectedRow, 3);

        JDialog dialog = new JDialog(parentFrame, "Sửa dịch vụ", true);
        dialog.setSize(500, 300);
        dialog.setLocationRelativeTo(parentFrame);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel nameLabel = new JLabel("Tên dịch vụ:");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(nameLabel, gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        JTextField nameField = new JTextField(serviceName, 20);
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0.0;
        JLabel priceLabel = new JLabel("Giá:");
        priceLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(priceLabel, gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        JTextField priceField = new JTextField(priceStr, 20);
        priceField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(priceField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0.0;
        JLabel unitLabel = new JLabel("Đơn vị:");
        unitLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(unitLabel, gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        JTextField unitField = new JTextField(unitOld,20);
        priceField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(unitField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton saveButton = new JButton("Lưu");
        saveButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        saveButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String priceStrNew = priceField.getText().trim();
            String unit =  unitField.getText().trim();
            
            if (name.isEmpty() || priceStrNew.isEmpty()) {
                JOptionPane.showMessageDialog(dialog,
                        "Vui lòng nhập đầy đủ thông tin!",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                double price = Double.parseDouble(priceStrNew);
                int id = Integer.parseInt(serviceId);
                dbQueries.updateService(id, name, price,unit);
                JOptionPane.showMessageDialog(dialog,
                        "Sửa dịch vụ thành công!",
                        "Thành công",
                        JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                loadServices();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Giá phải là số hợp lệ!",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Lỗi khi sửa dịch vụ: " + ex.getMessage(),
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
        buttonPanel.add(saveButton);

        JButton cancelButton = new JButton("Hủy");
        cancelButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        cancelButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(cancelButton);

        panel.add(buttonPanel, gbc);
        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void deleteService() {
        int selectedRow = serviceTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(parentFrame,
                    "Vui lòng chọn dịch vụ cần xóa!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String serviceId = (String) tableModel.getValueAt(selectedRow, 0);
        String serviceName = (String) tableModel.getValueAt(selectedRow, 1);

        int option = JOptionPane.showConfirmDialog(parentFrame,
                "Bạn có chắc chắn muốn xóa dịch vụ \"" + serviceName + "\"?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION);

        if (option == JOptionPane.YES_OPTION) {
            try {
                int id = Integer.parseInt(serviceId);
                dbQueries.deleteService(id);
                JOptionPane.showMessageDialog(parentFrame,
                        "Xóa dịch vụ thành công!",
                        "Thành công",
                        JOptionPane.INFORMATION_MESSAGE);
                loadServices();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(parentFrame,
                        "Lỗi khi xóa dịch vụ: " + e.getMessage(),
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public JPanel getPanel() {
        return panel;
    }
}

