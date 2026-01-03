package com.hotel.dialog;

import com.hotel.util.ButtonStyleHelper;
import com.hotel.util.NumericDocumentFilter;
import com.hotel.util.RoundedPasswordField;

import javax.swing.*;
import javax.swing.text.AbstractDocument;
import java.awt.*;

public class PINDialog extends JDialog {

    private JPasswordField pinField;
    private JPasswordField confirmPinField;
    private String pin = null;

    public PINDialog(JFrame parent) {
        super(parent, "Nhập mã PIN", true);
        setSize(550, 400);
        setLocationRelativeTo(parent);
        setResizable(false);


        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(Color.WHITE);


        JLabel titleLabel = new JLabel("Nhập mã PIN", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(30, 20, 20, 20));
        mainPanel.add(titleLabel, BorderLayout.NORTH);


        JPanel formPanel = createFormPanel();
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        mainPanel.add(formPanel, BorderLayout.CENTER);


        JPanel actionPanel = createActionPanel();
        actionPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 30, 20));
        mainPanel.add(actionPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        Font labelFont = new Font("Segoe UI", Font.BOLD, 16);
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 18);


        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 8, 0);
        JLabel pinLabel = new JLabel("Nhập mã PIN (6 ký tự số):");
        pinLabel.setFont(labelFont);
        panel.add(pinLabel, gbc);


        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 25, 0);
        pinField = new RoundedPasswordField();
        pinField.setFont(fieldFont);
        pinField.setBackground(new Color(250, 250, 250));
        pinField.setPreferredSize(new Dimension(0, 45));

        ((AbstractDocument) pinField.getDocument()).setDocumentFilter(new NumericDocumentFilter(6));
        panel.add(pinField, gbc);


        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 8, 0);
        JLabel confirmPinLabel = new JLabel("Nhập lại mã PIN (6 ký tự số):");
        confirmPinLabel.setFont(labelFont);
        panel.add(confirmPinLabel, gbc);


        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 0, 0);
        confirmPinField = new RoundedPasswordField();
        confirmPinField.setFont(fieldFont);
        confirmPinField.setBackground(new Color(250, 250, 250));
        confirmPinField.setPreferredSize(new Dimension(0, 45));

        ((AbstractDocument) confirmPinField.getDocument()).setDocumentFilter(new NumericDocumentFilter(6));
        panel.add(confirmPinField, gbc);

        return panel;
    }

    private JPanel createActionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 0));
        panel.setBackground(Color.WHITE);

        Dimension buttonSize = new Dimension(180, 45);
        
        JButton cancelButton = ButtonStyleHelper.createCancelButton(buttonSize, () -> {
            pin = null;
            dispose();
        });

        JButton confirmButton = ButtonStyleHelper.createConfirmButton("Xác nhận", buttonSize, () -> validateAndSave());


        getRootPane().setDefaultButton(confirmButton);

        panel.add(cancelButton);
        panel.add(confirmButton);
        return panel;
    }

    private void validateAndSave() {
        String pin1 = new String(pinField.getPassword());
        String pin2 = new String(confirmPinField.getPassword());

        if (pin1.isEmpty() || pin2.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng nhập đầy đủ mã PIN!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }


        if (pin1.length() != 6) {
            JOptionPane.showMessageDialog(this,
                    "Mã PIN phải có đúng 6 ký tự số!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            pinField.setText("");
            confirmPinField.setText("");
            pinField.requestFocus();
            return;
        }


        if (!pin1.matches("\\d{6}")) {
            JOptionPane.showMessageDialog(this,
                    "Mã PIN chỉ được chứa ký tự số!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            pinField.setText("");
            confirmPinField.setText("");
            pinField.requestFocus();
            return;
        }

        if (!pin1.equals(pin2)) {
            JOptionPane.showMessageDialog(this,
                    "Mã PIN không khớp! Vui lòng nhập lại.",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            pinField.setText("");
            confirmPinField.setText("");
            pinField.requestFocus();
            return;
        }

        pin = pin1;
        JOptionPane.showMessageDialog(this,
                "Đã tạo mã PIN thành công!",
                "Thành công",
                JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }

    public String getPin() {
        return pin;
    }
}

