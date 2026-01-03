package com.hotel.dialog;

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

public class PinInputDialog extends JDialog {

    private JPasswordField pinField;
    private String pin = null;
    private Manager manager;
    private JPanel actionPanel;
    private JPanel formPanel;
    private JPanel mainPanel;
    private String type;
    private boolean isBlock = false;

    public PinInputDialog(JFrame parent, String title, String type) {
        super(parent, title, true);
        manager = Manager.getInstance();
        setSize(500, 320);
        setLocationRelativeTo(parent);
        setResizable(false);
        this.type = type;

        mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(Color.WHITE);


        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(30, 20, 20, 20));
        mainPanel.add(titleLabel, BorderLayout.NORTH);


        formPanel = createFormPanel();
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        mainPanel.add(formPanel, BorderLayout.CENTER);


        actionPanel = createActionPanel();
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
        JLabel pinLabel = new JLabel("Nhập mã PIN (6 ký tự số):");
        pinLabel.setFont(labelFont);
        panel.add(pinLabel, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 0, 0);
        pinField = new RoundedPasswordField();
        pinField.setFont(fieldFont);
        pinField.setBackground(new Color(250, 250, 250));
        pinField.setPreferredSize(new Dimension(0, 45));
        ((AbstractDocument) pinField.getDocument())
                .setDocumentFilter(new NumericDocumentFilter(6));

        panel.add(pinField, gbc);

        return panel;
    }

    private JPanel createActionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 0));
        panel.setBackground(Color.WHITE);

        Dimension buttonSize = new Dimension(180, 45);

        JButton cancelButton = ButtonStyleHelper.createCancelButton(
                buttonSize,
                () -> {
                    pin = null;
                    dispose();
                }
        );

        JButton loginButton = ButtonStyleHelper.createConfirmButton(
                "Xác nhận",
                buttonSize,
                this::validateAndLogin
        );
        getRootPane().setDefaultButton(loginButton);

        panel.add(cancelButton);
        panel.add(loginButton);
        return panel;
    }

    private void showRoomUnlockPanel() {
        HotelModel hotelModel = manager.getCardHotelInfo();
        DBQueries queries = new DBQueries();
        if (hotelModel != null && hotelModel.getHotelNumberRoom() != null) {
            String roomNumber = hotelModel.getHotelNumberRoom();
            String roomNumberDB = "";
            try {
                roomNumberDB = queries.getRoomNumber(hotelModel);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            if (roomNumberDB.equals(roomNumber)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Mở khóa phòng thành công!",
                        "Thành công",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Phòng không khớp. Vui lòng thử lại",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        }
    }


    private void validateAndLoginBK() {

        String enteredPin = new String(pinField.getPassword());

        if (enteredPin.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng nhập mã PIN!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        if (!enteredPin.matches("\\d{6}")) {
            JOptionPane.showMessageDialog(
                    this,
                    "Mã PIN phải gồm đúng 6 ký tự số!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
            pinField.setText("");
            pinField.requestFocus();
            return;
        }
        try {
            Integer numberRetry = 0;
            if (type.equals("LOGIN")) {
                numberRetry = manager.verify(enteredPin);
            }
            if (type.equals("CREATE")) {

            }
            if (numberRetry != null) {
                System.out.println(numberRetry);
                if (numberRetry > 0) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Mã PIN sai!\n Số lần thử còn lại: " + numberRetry,
                            "Lỗi",
                            JOptionPane.ERROR_MESSAGE
                    );
                    return;
                } else {
                    JOptionPane.showMessageDialog(
                            this,
                            "Thẻ đã bị khóa",
                            "Lỗi",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            } else {
                pin = enteredPin;

                formPanel.setVisible(false);
                actionPanel.removeAll();
                Dimension unlockButtonSize = new Dimension(200, 45);
                JButton closeButton = ButtonStyleHelper.createCancelButton(
                        unlockButtonSize,
                        () -> dispose()
                );
                closeButton.setText("Đóng");

                actionPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 30, 20));

                actionPanel.add(closeButton);
                actionPanel.revalidate();
                actionPanel.repaint();
                JLabel successLabel = new JLabel("Xác thực thành công!", SwingConstants.CENTER);
                successLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
                successLabel.setForeground(new Color(46, 125, 50));
                successLabel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
                mainPanel.add(successLabel, BorderLayout.CENTER);
                mainPanel.revalidate();
                mainPanel.repaint();

                setSize(550, 350);
                setLocationRelativeTo(getParent());

                return;
            }
        } catch (CardException e) {
            throw new RuntimeException(e);
        }

        dispose();
    }

    private void validateAndLogin() {

        String enteredPin = new String(pinField.getPassword());

        if (enteredPin.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng nhập mã PIN!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        if (!enteredPin.matches("\\d{6}")) {
            JOptionPane.showMessageDialog(
                    this,
                    "Mã PIN phải gồm đúng 6 ký tự số!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
            pinField.setText("");
            pinField.requestFocus();
            return;
        }

        try {
            Integer numberRetry = null;

            if ("LOGIN".equals(type)) {
                numberRetry = manager.verify(enteredPin);
            } else if ("CREATE".equals(type)) {
                DBQueries dbQueries = new DBQueries();
                String pinDefault = dbQueries.getPinDefault();

                if (!enteredPin.equals(pinDefault)) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Mã PIN mặc định không hợp lệ!",
                            "Lỗi",
                            JOptionPane.ERROR_MESSAGE
                    );
                    pinField.setText("");
                    pinField.requestFocus();
                    return;
                }

                numberRetry = null;
            }

            if (numberRetry != null) {

                if ("LOGIN".equals(type)) {
                    if (numberRetry > 0) {
                        JOptionPane.showMessageDialog(
                                this,
                                "Mã PIN sai!\nSố lần thử còn lại: " + numberRetry,
                                "Lỗi",
                                JOptionPane.ERROR_MESSAGE
                        );
                    } else {
                        JOptionPane.showMessageDialog(
                                this,
                                "Thẻ đã bị khóa",
                                "Lỗi",
                                JOptionPane.ERROR_MESSAGE
                        );

                        HotelManagerCardFrame hotelManagerCardFrame = (HotelManagerCardFrame) SwingUtilities.getWindowAncestor(this);
                        hotelManagerCardFrame.showHomeDetailPanel();
                        dispose();
                    }
                }

                return;
            }

            pin = enteredPin;
            isBlock = false;
            formPanel.setVisible(false);
            actionPanel.removeAll();

            Dimension buttonSize = new Dimension(200, 45);
            JButton closeButton = ButtonStyleHelper.createCancelButton(
                    buttonSize,
                    () -> dispose()
            );
            closeButton.setText("Đóng");

            actionPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 30, 20));
            actionPanel.add(closeButton);
            actionPanel.revalidate();
            actionPanel.repaint();

            JLabel successLabel = new JLabel("Xác thực thành công!", SwingConstants.CENTER);
            successLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
            successLabel.setForeground(new Color(46, 125, 50));
            successLabel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

            mainPanel.add(successLabel, BorderLayout.CENTER);
            mainPanel.revalidate();
            mainPanel.repaint();

            setSize(550, 350);
            setLocationRelativeTo(getParent());

        } catch (CardException | SQLException e) {
            throw new RuntimeException(e);
        }
    }


    public String getPin() {
        System.out.println(pin);
        return pin;
    }
    public boolean checkBlock(){
        isBlock = true;
        return isBlock;
    }
}
