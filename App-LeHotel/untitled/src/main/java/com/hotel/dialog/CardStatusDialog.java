package com.hotel.dialog;

import com.hotel.process.Manager;
import com.hotel.util.ButtonStyleHelper;
import com.hotel.util.DBQueries;

import javax.smartcardio.CardException;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class CardStatusDialog extends JDialog {

    private Manager manager;
    private JButton unlockButton;

    public CardStatusDialog(JFrame parent, Manager manager) {
        super(parent, "Trạng thái thẻ", true);
        this.manager = manager;

        setSize(450, 250);
        setLocationRelativeTo(parent);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 20, 30));
        mainPanel.setBackground(Color.WHITE);

        JLabel statusLabel = new JLabel("", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        boolean cardHasLock;
        try {
            manager.connect();
            cardHasLock = manager.statusCardIsLock();
        } catch (CardException e) {
            throw new RuntimeException(e);
        }

        if (cardHasLock) {
            statusLabel.setText("Thẻ đang bị khóa");
            statusLabel.setForeground(new Color(200, 50, 50));
        } else {
            statusLabel.setText("Thẻ đang hoạt động bình thường");
            statusLabel.setForeground(new Color(46, 125, 50));
        }

        mainPanel.add(statusLabel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        buttonPanel.setBackground(Color.WHITE);

        Dimension buttonSize = new Dimension(180, 45);

        JButton resetPinButton = ButtonStyleHelper.createConfirmButton(
                "Reset mã PIN",
                buttonSize,
                () -> {
                    int option = JOptionPane.showConfirmDialog(
                            this,
                            "Bạn có chắc chắn muốn reset mã PIN?",
                            "Xác nhận reset PIN",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE
                    );

                    if (option == JOptionPane.YES_OPTION) {
                        try {
                            DBQueries dbQueries = new DBQueries();
                            String pinDefault = "";
                            try {
                                pinDefault = dbQueries.getPinDefault();
                            } catch (SQLException e) {
                                throw new RuntimeException(e);
                            }
                            manager.resetPIN(pinDefault);
                            JOptionPane.showMessageDialog(
                                    this,
                                    "Reset mã PIN thành công!\nPIN mặc định: "+pinDefault,
                                    "Thành công",
                                    JOptionPane.INFORMATION_MESSAGE
                            );
                        } catch (CardException e) {
                            JOptionPane.showMessageDialog(
                                    this,
                                    "Không thể reset mã PIN!",
                                    "Lỗi",
                                    JOptionPane.ERROR_MESSAGE
                            );
                        }
                    }
                }
        );

        JButton closeButton = new JButton("Đóng");
        closeButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        closeButton.setPreferredSize(buttonSize);
        closeButton.addActionListener(e -> dispose());

        buttonPanel.add(resetPinButton);
        buttonPanel.add(closeButton);

        if (cardHasLock) {
            JPanel unlockPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
            unlockPanel.setBackground(Color.WHITE);

            unlockButton = ButtonStyleHelper.createConfirmButton(
                    "Mở khóa thẻ",
                    buttonSize,
                    () -> {
                        try {
                            manager.unlockCard();
                            JOptionPane.showMessageDialog(
                                    this,
                                    "Thẻ đã được mở khóa.",
                                    "Thông báo",
                                    JOptionPane.INFORMATION_MESSAGE
                            );
                            dispose();
                        } catch (CardException e) {
                            throw new RuntimeException(e);
                        }
                    }
            );

            unlockPanel.add(unlockButton);
            mainPanel.add(unlockPanel, BorderLayout.NORTH);
        }

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(mainPanel);
    }
}
