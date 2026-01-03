package com.hotel.dialog;

import com.hotel.frame.HomePanel;
import com.hotel.frame.HotelManagerCardFrame;
import com.hotel.model.HotelModel;
import com.hotel.process.Manager;
import com.hotel.util.ButtonStyleHelper;
import com.hotel.util.DBQueries;
import com.hotel.util.NumericDocumentFilter;
import com.hotel.util.RoundedPasswordField;

import javax.smartcardio.CardException;
import javax.swing.*;
import javax.swing.text.AbstractDocument;
import java.awt.*;
import java.sql.SQLException;

public class ChangePINDialog extends JDialog {

    private JPasswordField oldPinField;
    private JPasswordField newPinField;
    private JPasswordField confirmPinField;
    private String newPin = null;
    private Manager manager;

    public ChangePINDialog(JFrame parent) {
        super(parent, "Đổi mã PIN", true);
        manager = Manager.getInstance();
        setSize(550, 500);
        setLocationRelativeTo(parent);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Đổi mã PIN", SwingConstants.CENTER);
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
        gbc.weightx = 1.0;

        Font labelFont = new Font("Segoe UI", Font.BOLD, 16);
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 18);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 8, 0);
        JLabel oldPinLabel = new JLabel("Nhập mã PIN cũ (6 ký tự số):");
        oldPinLabel.setFont(labelFont);
        panel.add(oldPinLabel, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 25, 0);
        oldPinField = new RoundedPasswordField();
        oldPinField.setFont(fieldFont);
        oldPinField.setBackground(new Color(250, 250, 250));
        oldPinField.setPreferredSize(new Dimension(0, 45));
        ((AbstractDocument) oldPinField.getDocument()).setDocumentFilter(new NumericDocumentFilter(6));
        panel.add(oldPinField, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 8, 0);
        JLabel newPinLabel = new JLabel("Nhập mã PIN mới (6 ký tự số):");
        newPinLabel.setFont(labelFont);
        panel.add(newPinLabel, gbc);


        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 25, 0);
        newPinField = new RoundedPasswordField();
        newPinField.setFont(fieldFont);
        newPinField.setBackground(new Color(250, 250, 250));
        newPinField.setPreferredSize(new Dimension(0, 45));
        ((AbstractDocument) newPinField.getDocument()).setDocumentFilter(new NumericDocumentFilter(6));
        panel.add(newPinField, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 8, 0);
        JLabel confirmPinLabel = new JLabel("Nhập lại mã PIN mới (6 ký tự số):");
        confirmPinLabel.setFont(labelFont);
        panel.add(confirmPinLabel, gbc);
        gbc.gridy = 5;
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
            newPin = null;
            dispose();
        });

        JButton confirmButton = ButtonStyleHelper.createConfirmButton("Xác nhận đổi PIN", buttonSize, () -> validateAndSave());

        getRootPane().setDefaultButton(confirmButton);

        panel.add(cancelButton);
        panel.add(confirmButton);
        return panel;
    }

    private void validateAndSave() {
        String oldPin = new String(oldPinField.getPassword());
        String pin1 = new String(newPinField.getPassword());
        String pin2 = new String(confirmPinField.getPassword());

        if (oldPin.isEmpty() || pin1.isEmpty() || pin2.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng nhập đầy đủ thông tin!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (oldPin.length() != 6 || !oldPin.matches("\\d{6}")) {
            JOptionPane.showMessageDialog(this,
                    "Mã PIN cũ không hợp lệ!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            oldPinField.setText("");
            oldPinField.requestFocus();
            return;
        }


        if (pin1.length() != 6 || !pin1.matches("\\d{6}")) {
            JOptionPane.showMessageDialog(this,
                    "Mã PIN mới phải có đúng 6 ký tự số!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            newPinField.setText("");
            confirmPinField.setText("");
            newPinField.requestFocus();
            return;
        }


        if (!pin1.equals(pin2)) {
            JOptionPane.showMessageDialog(this,
                    "Mã PIN mới không khớp! Vui lòng nhập lại.",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            newPinField.setText("");
            confirmPinField.setText("");
            newPinField.requestFocus();
            return;
        }


//        if (oldPin.equals(pin1)) {
//            JOptionPane.showMessageDialog(this,
//                    "Mã PIN mới phải khác mã PIN cũ!",
//                    "Lỗi",
//                    JOptionPane.ERROR_MESSAGE);
//            newPinField.setText("");
//            confirmPinField.setText("");
//            newPinField.requestFocus();
//            return;
//        }
        DBQueries dbQueries = new DBQueries();
        boolean checkExistPIN = false;
        try {
            checkExistPIN = dbQueries.checkExistPIN(manager.getCardHotelInfo(),pin1);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        if (!checkExistPIN) {
            JOptionPane.showMessageDialog(this,
                    "Mã PIN mới phải khác mã PIN cũ!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            newPinField.setText("");
            confirmPinField.setText("");
            newPinField.requestFocus();
            return;
        }

        try {
            Integer numberRetry = manager.updatePin(oldPin, pin1);
            if (numberRetry != null) {
                if (numberRetry > 0) {
                    JOptionPane.showMessageDialog(this,
                            "Nhập sai mã PIN!\nSố lần thử lại còn: " + numberRetry,
                            "Lỗi",
                            JOptionPane.ERROR_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Bạn đã nhập sai quá số lần, thẻ đã bị khóa.",
                            "Lỗi",
                            JOptionPane.ERROR_MESSAGE);
                    dispose();
                    HotelManagerCardFrame hotelManagerCardFrame = (HotelManagerCardFrame) SwingUtilities.getWindowAncestor(this);
                    hotelManagerCardFrame.showHomeDetailPanel();

                }
            } else {
//                manager.createPIN(pin1);

                HotelModel hotelModel = manager.getCardHotelInfo();
                dbQueries.storeHisPIN(hotelModel,pin2);
                JOptionPane.showMessageDialog(this,
                        "Đã đổi mã PIN thành công!",
                        "Thành công",
                        JOptionPane.INFORMATION_MESSAGE);
                dispose();
            }
        } catch (CardException ex) {
            throw new RuntimeException(ex);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    public String getNewPin() {
        return newPin;
    }
}


