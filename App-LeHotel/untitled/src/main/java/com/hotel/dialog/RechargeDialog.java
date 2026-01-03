package com.hotel.dialog;

import com.hotel.model.HotelModel;
import com.hotel.process.Manager;
import com.hotel.util.ButtonStyleHelper;
import com.hotel.util.DBQueries;

import javax.smartcardio.CardException;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;

public class RechargeDialog extends JDialog {

    private long selectedAmount = 0;
    private Manager manager;
    private com.hotel.frame.HomePanel homePanel;
    
    public RechargeDialog(JFrame parent) {
        this(parent, null);
    }
    
    public RechargeDialog(JFrame parent, com.hotel.frame.HomePanel homePanel) {
        super(parent, "Nạp tiền", true);
        manager = Manager.getInstance();
        this.homePanel = homePanel;
        setSize(600, 500);
        setLocationRelativeTo(parent);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Nạp tiền vào thẻ", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(30, 20, 20, 20));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel packagePanel = createPackagePanel();
        packagePanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        mainPanel.add(packagePanel, BorderLayout.CENTER);

        JPanel actionPanel = createActionPanel();
        actionPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 30, 20));
        mainPanel.add(actionPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createPackagePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;

        long[] amounts = {1000000, 2000000, 5000000, 10000000};
        NumberFormat formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"));

        ButtonGroup buttonGroup = new ButtonGroup();

        for (int i = 0; i < amounts.length; i++) {
            gbc.gridx = i % 2;
            gbc.gridy = i / 2;

            JRadioButton radioButton = new JRadioButton();
            radioButton.setText(formatter.format(amounts[i]) + " VND");
            radioButton.setFont(new Font("Segoe UI", Font.BOLD, 18));
            radioButton.setHorizontalAlignment(SwingConstants.CENTER);
            radioButton.setVerticalAlignment(SwingConstants.CENTER);
            radioButton.setBackground(new Color(250, 250, 250));
            radioButton.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200), 2),
                    BorderFactory.createEmptyBorder(25, 20, 25, 20)
            ));
            radioButton.setPreferredSize(new Dimension(220, 100));
            radioButton.setOpaque(true);
            radioButton.setFocusPainted(false);

            long amount = amounts[i];
            radioButton.addActionListener(e -> selectedAmount = amount);

            buttonGroup.add(radioButton);
            panel.add(radioButton, gbc);
        }

        return panel;
    }

    private JPanel createActionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 0));
        panel.setBackground(Color.WHITE);

        Dimension buttonSize = new Dimension(180, 45);

        JButton cancelButton = ButtonStyleHelper.createCancelButton(buttonSize, () -> {
            selectedAmount = 0;
            dispose();
        });

        JButton confirmButton = ButtonStyleHelper.createConfirmButton("Xác nhận nạp tiền", buttonSize, () -> {
            if (selectedAmount == 0) {
                JOptionPane.showMessageDialog(this,
                        "Vui lòng chọn gói nạp tiền!",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            HotelModel hotelModel = manager.getCardHotelInfo();
            Long moneyCurrent = Long.parseLong(hotelModel.getCustomerMoney());
            Long moneyTotal = moneyCurrent +  selectedAmount;
            hotelModel.setCustomerMoney(String.valueOf(moneyTotal));
            DBQueries dbQueries = new DBQueries();

            try {
                manager.updateCardHotelInfo(hotelModel);
                dbQueries.storeRecharge(hotelModel, String.valueOf(selectedAmount));
            } catch (CardException e) {
                throw new RuntimeException(e);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            NumberFormat formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"));
            JOptionPane.showMessageDialog(this,
                    "Đã nạp thành công " + formatter.format(selectedAmount) + " VND vào thẻ!",
                    "Thành công",
                    JOptionPane.INFORMATION_MESSAGE);
            

            if (homePanel != null) {
                homePanel.reloadCustomerInfo();
            }
            
            dispose();
        });

        panel.add(cancelButton);
        panel.add(confirmButton);
        return panel;
    }

    public long getSelectedAmount() {
        return selectedAmount;
    }
}


