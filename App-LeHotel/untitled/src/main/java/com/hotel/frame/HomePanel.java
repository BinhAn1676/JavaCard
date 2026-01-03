package com.hotel.frame;

import com.hotel.dialog.ChangePINDialog;
import com.hotel.dialog.EditInformationDialog;
import com.hotel.dialog.PaymentDialog;
import com.hotel.dialog.RechargeDialog;
import com.hotel.model.HotelModel;
import com.hotel.process.Manager;

import javax.smartcardio.CardException;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.text.NumberFormat;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class HomePanel {

    private JPanel detailPanel;
    private JFrame parentFrame;
    Map<String, String> data;
    private Manager manager;
    private JPanel cardContainer;
    private JPanel infoPanel;

    public HomePanel() {
        this(null);
    }

    public HomePanel(JFrame parent) {
        this.parentFrame = parent;
        manager = Manager.getInstance();
        detailPanel = new JPanel(new GridBagLayout());
        detailPanel.setBackground(new Color(240, 240, 240));

        cardContainer = new JPanel(new BorderLayout(30, 30));

        cardContainer.setPreferredSize(new Dimension(1200, 700));
        cardContainer.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        cardContainer.setBackground(Color.WHITE);
        cardContainer.setBorder(BorderFactory.createEmptyBorder(50, 50, 30, 50));


        infoPanel = createInfoPanel();
        cardContainer.add(infoPanel, BorderLayout.CENTER);


        JPanel buttonPanel = createButtonPanel();
        cardContainer.add(buttonPanel, BorderLayout.SOUTH);

        detailPanel.add(cardContainer);
    }

    private JPanel createInfoPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();

        HotelModel hotelModel = new HotelModel();
        if (!manager.getStatusConnect()) {
            try {
                manager.connect();
            } catch (CardException e) {
                throw new RuntimeException(e);
            }
        }
        hotelModel = manager.getCardHotelInfo();
        data = new LinkedHashMap<>();
        if (hotelModel != null) {
            data.put("ID thẻ:", hotelModel.getIdCard());
            data.put("Họ tên khách hàng:", hotelModel.getCustomerName());
            data.put("Số điện thoại:", hotelModel.getCustomerPhone());
            data.put("Địa chỉ:", hotelModel.getCustomerAddress());
            data.put("Số phòng:", hotelModel.getHotelNumberRoom());

            String moneyStr = hotelModel.getCustomerMoney();
            try {
                long money = Long.parseLong(moneyStr);
                NumberFormat formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"));
                data.put("Số tiền:", formatter.format(money) + " VND");
            } catch (NumberFormatException | NullPointerException e) {
                data.put("Số tiền:", moneyStr == null ? "" : moneyStr);
            }

            data.put("Thời gian nhận phòng:", hotelModel.getHotelTimeStart());
            data.put("Thời gian trả phòng:", hotelModel.getHotelTimeEnd());
        }


        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setBackground(Color.WHITE);
        GridBagConstraints leftGbc = new GridBagConstraints();
        leftGbc.gridx = 0;
        leftGbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel avatar = new JLabel("👤", SwingConstants.CENTER);
        avatar.setFont(new Font("Segoe UI", Font.PLAIN, 120));
        avatar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 2),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        avatar.setPreferredSize(new Dimension(250, 250));
        avatar.setMinimumSize(new Dimension(250, 250));

        if (hotelModel != null && hotelModel.getCustomerAvatar() != null && !hotelModel.getCustomerAvatar().isEmpty()) {
            try {
                File avatarFile = new File(hotelModel.getCustomerAvatar());
                if (avatarFile.exists()) {
                    ImageIcon icon = new ImageIcon(avatarFile.getAbsolutePath());
                    Image img = icon.getImage().getScaledInstance(250, 250, Image.SCALE_SMOOTH);
                    avatar.setIcon(new ImageIcon(img));
                    avatar.setText("");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        leftGbc.gridy = 0;
        leftGbc.insets = new Insets(0, 0, 15, 0);
        leftPanel.add(avatar, leftGbc);

        JLabel logoLabel = new JLabel();
        logoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        try {
            ImageIcon icon = new ImageIcon(getClass().getResource("/316821617_100620079560213_5586547661353507469_n.jpg"));
            Image img = icon.getImage().getScaledInstance(250, 250, Image.SCALE_SMOOTH);
            logoLabel.setIcon(new ImageIcon(img));
        } catch (Exception e) {
            logoLabel.setText("LOGO");
            logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        }

        leftGbc.gridy = 1;
        leftGbc.insets = new Insets(0, 0, 0, 0);
        leftPanel.add(logoLabel, leftGbc);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridheight = Math.max(1, data.size());
        gbc.weightx = 0.0;
        gbc.anchor = GridBagConstraints.NORTH;
        gbc.insets = new Insets(15, 20, 15, 20);
        panel.add(leftPanel, gbc);


        gbc.gridheight = 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.BOTH;

        int row = 0;
        Font labelFont = new Font("Segoe UI", Font.BOLD, 16);
        Font valueFont = new Font("Segoe UI", Font.PLAIN, 16);

        for (Map.Entry<String, String> entry : data.entrySet()) {
            gbc.gridx = 1;
            gbc.gridy = row;
            gbc.weightx = 0.3;
            gbc.insets = new Insets(12, 20, 12, 10);

            JLabel label = new JLabel(entry.getKey());
            label.setFont(labelFont);
            panel.add(label, gbc);

            gbc.gridx = 2;
            gbc.weightx = 0.7;
            gbc.insets = new Insets(12, 10, 12, 20);

            JLabel value = new JLabel(entry.getValue());
            value.setFont(valueFont);
            value.setOpaque(true);
            value.setBackground(new Color(250, 250, 250));
            value.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)
            ));

            value.setVerticalAlignment(SwingConstants.TOP);
            if (entry.getKey().equals("Địa chỉ:") || entry.getKey().equals("Họ tên khách hàng:")) {
                value.setToolTipText(entry.getValue());
                String htmlValue = "<html><div style='width:" + 350 + "px'>" +
                        (entry.getValue() != null ? entry.getValue().replace("\n", "<br>") : "") +
                        "</div></html>";
                value.setText(htmlValue);
            }

            panel.add(value, gbc);
            row++;
        }

        return panel;
    }

    private JPanel createInfoPanelBK() {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(15, 20, 15, 20);
        HotelModel hotelModel = new HotelModel();

        if (!manager.getStatusConnect()) {
            try {
                manager.connect();
            } catch (CardException e) {
                throw new RuntimeException(e);
            }
        }
        hotelModel = manager.getCardHotelInfo();
        data = new LinkedHashMap<>();
        if (hotelModel != null) {
            data.put("ID thẻ:", hotelModel.getIdCard());
            data.put("Họ tên khách hàng:", hotelModel.getCustomerName());
            data.put("Số điện thoại:", hotelModel.getCustomerPhone());
            data.put("Địa chỉ:", hotelModel.getCustomerAddress());
            data.put("Số phòng:", hotelModel.getHotelNumberRoom());


            String moneyStr = hotelModel.getCustomerMoney();
            try {
                long money = Long.parseLong(moneyStr);
                NumberFormat formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"));
                data.put("Số tiền:", formatter.format(money) + " VND");
            } catch (NumberFormatException e) {
                data.put("Số tiền:", moneyStr);
            }

            data.put("Thời gian nhận phòng:", hotelModel.getHotelTimeStart());
            data.put("Thời gian trả phòng:", hotelModel.getHotelTimeEnd());
        }


        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridheight = data.size();
        gbc.weightx = 0.0;
        gbc.anchor = GridBagConstraints.NORTH;

        JLabel avatar = new JLabel("👤", SwingConstants.CENTER);
        avatar.setFont(new Font("Segoe UI", Font.PLAIN, 120));
        avatar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 2),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        avatar.setPreferredSize(new Dimension(250, 250));
        avatar.setMinimumSize(new Dimension(250, 250));

        if (hotelModel != null && hotelModel.getCustomerAvatar() != null && !hotelModel.getCustomerAvatar().isEmpty()) {
            try {
                File avatarFile = new File(hotelModel.getCustomerAvatar());
                if (avatarFile.exists()) {
                    ImageIcon icon = new ImageIcon(avatarFile.getAbsolutePath());
                    Image img = icon.getImage().getScaledInstance(250, 250, Image.SCALE_SMOOTH);
                    avatar.setIcon(new ImageIcon(img));
                    avatar.setText("");
                }
            } catch (Exception e) {

            }
        }

        panel.add(avatar, gbc);



        gbc.gridy = 1;
        gbc.insets = new Insets(10, 20, 20, 20);
        JLabel logoLabel = new JLabel();
        logoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        logoLabel.setVerticalAlignment(SwingConstants.CENTER);
        try {
            ImageIcon icon = new ImageIcon(getClass().getResource("/316821617_100620079560213_5586547661353507469_n.jpg"));
            Image img = icon.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH);
            logoLabel.setIcon(new ImageIcon(img));
        } catch (Exception e) {
            logoLabel.setText("LOGO");
            logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        }
        panel.add(logoLabel, gbc);








        gbc.gridheight = 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.BOTH;

        int row = 0;
        Font labelFont = new Font("Segoe UI", Font.BOLD, 16);
        Font valueFont = new Font("Segoe UI", Font.PLAIN, 16);


        for (Map.Entry<String, String> entry : data.entrySet()) {

            gbc.gridx = 1;
            gbc.gridy = row;
            gbc.weightx = 0.3;
            gbc.insets = new Insets(12, 20, 12, 10);
            JLabel label = new JLabel(entry.getKey());
            label.setFont(labelFont);
            panel.add(label, gbc);


            gbc.gridx = 2;
            gbc.weightx = 0.7;
            gbc.insets = new Insets(12, 10, 12, 20);
            
            JLabel value = new JLabel(entry.getValue());
            value.setFont(valueFont);
            value.setOpaque(true);
            value.setBackground(new Color(250, 250, 250));
            value.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)
            ));
            

            value.setVerticalAlignment(SwingConstants.TOP);
            if (entry.getKey().equals("Địa chỉ:") || entry.getKey().equals("Họ tên khách hàng:")) {
                value.setToolTipText(entry.getValue());
                String htmlValue = "<html><div style='width:" + 350 + "px'>" +
                                   entry.getValue().replace("\n", "<br>") + "</div></html>";
                value.setText(htmlValue);
            }
            
            panel.add(value, gbc);

            row++;
        }

        return panel;
    }

    public void reloadCustomerInfo() {
        cardContainer.remove(infoPanel);
        infoPanel = createInfoPanel();
        cardContainer.add(infoPanel, BorderLayout.CENTER);
        cardContainer.revalidate();
        cardContainer.repaint();
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 20));
        panel.setBackground(Color.WHITE);

        String[] buttonTexts = {"Đổi mã PIN", "Chỉnh sửa", "Nạp tiền", "Thanh toán dịch vụ"};
        for (String text : buttonTexts) {
            JButton button = new JButton(text);
            button.setBackground(new Color(230, 230, 230));
            button.setForeground(Color.BLACK);
            button.setFocusPainted(false);
            button.setFont(new Font("Segoe UI", Font.BOLD, 16));
            button.setPreferredSize(new Dimension(200, 40));

            if (parentFrame != null) {
                if (text.equals("Chỉnh sửa")) {
                    button.addActionListener(e -> {
                        EditInformationDialog editDialog = new EditInformationDialog(parentFrame, this);
                        editDialog.setVisible(true);
                    });
                } else if (text.equals("Đổi mã PIN")) {
                    button.addActionListener(e -> {
                        ChangePINDialog changePinDialog = new ChangePINDialog(parentFrame);
                        changePinDialog.setVisible(true);
                    });
                } else if (text.equals("Nạp tiền")) {
                    button.addActionListener(e -> {
                        RechargeDialog rechargeDialog = new RechargeDialog(parentFrame, HomePanel.this);
                        rechargeDialog.setVisible(true);
                    });
                } else if (text.equals("Thanh toán dịch vụ")) {
                    button.addActionListener(e -> {
                        PaymentDialog paymentDialog = new PaymentDialog(parentFrame, HomePanel.this);
                        paymentDialog.setVisible(true);
                    });
                }
            }

            panel.add(button);
        }
        return panel;
    }

    public JPanel getPanel() {
        return detailPanel;
    }
}