package com.hotel.dialog;

import com.hotel.frame.HomePanel;
import com.hotel.model.HotelModel;
import com.hotel.process.Manager;
import com.hotel.util.ButtonStyleHelper;
import com.hotel.util.DBQueries;
import com.hotel.util.RoundedTextField;

import javax.smartcardio.CardException;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.io.IOException;
import java.sql.SQLException;

public class EditInformationDialog extends JDialog {
    private RoundedTextField fullNameField;
    private RoundedTextField addressField;
    private RoundedTextField phoneField;
    private JButton avatarButton;
    private File selectedAvatarFile;
    private JLabel avatarFileNameLabel;
    private Manager manager;
    private HomePanel homePanel;

    public EditInformationDialog(JFrame parent, HomePanel homePanel) {
        super(parent, "Chỉnh sửa thông tin khách hàng", true);
        manager = Manager.getInstance();
        this.homePanel = homePanel;
        setSize(800, 700);
        setLocationRelativeTo(parent);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        mainPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Chỉnh sửa thông tin khách hàng", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = createFormPanel();
        mainPanel.add(formPanel, BorderLayout.CENTER);

        JPanel actionPanel = createActionPanel();
        mainPanel.add(actionPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createFormPanel() {
        HotelModel hotelModel = manager.getCardHotelInfo();
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 15, 15, 15);
        gbc.weightx = 1.0;

        Font labelFont = new Font("Segoe UI", Font.BOLD, 16);
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 18);

        int row = 0;
        gbc.gridwidth = 1;

        gbc.gridx = 0;
        gbc.gridy = row * 2;
        gbc.weightx = 0.0;
        gbc.anchor = GridBagConstraints.WEST;
        JLabel fullNameLabel = new JLabel("Họ tên:");
        fullNameLabel.setFont(labelFont);
        panel.add(fullNameLabel, gbc);

        gbc.gridy = row * 2 + 1;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(5, 15, 15, 15);
        fullNameField = new RoundedTextField();
        fullNameField.setFont(fieldFont);
        fullNameField.setBackground(new Color(250, 250, 250));
        fullNameField.setPreferredSize(new Dimension(0, 45));
        fullNameField.setText(hotelModel.getCustomerName());
        panel.add(fullNameField, gbc);

        row++;
        gbc.gridx = 0;
        gbc.gridy = row * 2;
        gbc.weightx = 0.0;
        gbc.insets = new Insets(10, 15, 15, 15);
        JLabel addressLabel = new JLabel("Địa chỉ:");
        addressLabel.setFont(labelFont);
        panel.add(addressLabel, gbc);

        gbc.gridy = row * 2 + 1;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(5, 15, 15, 15);
        addressField = new RoundedTextField();
        addressField.setFont(fieldFont);
        addressField.setBackground(new Color(250, 250, 250));
        addressField.setPreferredSize(new Dimension(0, 45));
        addressField.setText(hotelModel.getCustomerAddress());
        panel.add(addressField, gbc);

        row++;
        gbc.gridx = 0;
        gbc.gridy = row * 2;
        gbc.weightx = 0.0;
        gbc.insets = new Insets(10, 15, 15, 15);
        JLabel phoneLabel = new JLabel("Số điện thoại:");
        phoneLabel.setFont(labelFont);
        panel.add(phoneLabel, gbc);

        gbc.gridy = row * 2 + 1;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(5, 15, 15, 15);
        phoneField = new RoundedTextField();
        phoneField.setFont(fieldFont);
        phoneField.setBackground(new Color(250, 250, 250));
        phoneField.setPreferredSize(new Dimension(0, 45));
        phoneField.setText(hotelModel.getCustomerPhone());
        panel.add(phoneField, gbc);

        row++;
        gbc.gridx = 0;
        gbc.gridy = row * 2;
        gbc.weightx = 0.0;
        gbc.insets = new Insets(10, 15, 15, 15);
        JLabel avatarLabel = new JLabel("Avatar:");
        avatarLabel.setFont(labelFont);
        panel.add(avatarLabel, gbc);

        gbc.gridy = row * 2 + 1;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(5, 15, 15, 15);

        JPanel avatarPanel = new JPanel(new BorderLayout(10, 0));
        avatarPanel.setOpaque(false);

        avatarButton = new JButton("Chọn File") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };

        avatarButton.setBackground(new Color(1, 126, 255));
        avatarButton.setForeground(Color.WHITE);
        avatarButton.setFont(fieldFont);
        avatarButton.setFocusPainted(false);
        avatarButton.setBorderPainted(false);
        avatarButton.setContentAreaFilled(false);
        avatarButton.setOpaque(false);
        avatarButton.setPreferredSize(new Dimension(150, 45));
        avatarButton.addActionListener(e -> chooseAvatarFile());


        avatarFileNameLabel = new JLabel("Chưa chọn file");
        avatarFileNameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        avatarFileNameLabel.setForeground(new Color(100, 100, 100));

        avatarPanel.add(avatarButton, BorderLayout.WEST);
        avatarPanel.add(avatarFileNameLabel, BorderLayout.CENTER);
        panel.add(avatarPanel, gbc);

        return panel;
    }

    private JPanel createActionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 20));

        Dimension buttonSize = new Dimension(180, 45);

        JButton cancelButton = ButtonStyleHelper.createCancelButton(buttonSize, () -> dispose());

        JButton saveButton = ButtonStyleHelper.createConfirmButton("Lưu thay đổi", buttonSize, () -> {
            String fullName = fullNameField.getText().trim();
            String address = addressField.getText().trim();
            String phone = phoneField.getText().trim();
            if (fullName.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Vui lòng nhập họ tên!",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (address.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Vui lòng nhập địa chỉ!",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (phone.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Vui lòng nhập số điện thoại!",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!phone.matches("\\d{10}")) {
                JOptionPane.showMessageDialog(this,
                        "Số điện thoại phải gồm 10 chữ số",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            HotelModel hotelModel = manager.getCardHotelInfo();
            hotelModel.setCustomerPhone(phone);
            hotelModel.setCustomerName(fullName);
            hotelModel.setCustomerAddress(address);


            if (selectedAvatarFile != null && selectedAvatarFile.exists()) {
                try {
                    File avatarDir = new File("avatars");
                    if (!avatarDir.exists()) {
                        avatarDir.mkdirs();
                    }
                    
                    String idCard = hotelModel.getIdCard();
                    String originalFileName = selectedAvatarFile.getName();
                    String newFileName = idCard + "_" + originalFileName;
                    File targetFile = new File(avatarDir, newFileName);
                    Files.copy(selectedAvatarFile.toPath(), targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    
                    hotelModel.setCustomerAvatar(targetFile.getAbsolutePath());
                } catch (IOException e) {
                    JOptionPane.showMessageDialog(this,
                            "Lỗi khi lưu avatar: " + e.getMessage(),
                            "Lỗi",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
            
            try {
                manager.updateCardHotelInfo(hotelModel);
                DBQueries   dbQueries = new DBQueries();
                dbQueries.updateInformation(hotelModel);
            } catch (CardException e) {
                throw new RuntimeException(e);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            JOptionPane.showMessageDialog(this,
                    "Cập nhật thông tin khách hàng thành công",
                    "Thông báo",
                    JOptionPane.INFORMATION_MESSAGE);
            if (homePanel != null) {
                homePanel.reloadCustomerInfo();
            }
            dispose();
        });

        panel.add(cancelButton);
        panel.add(saveButton);
        return panel;
    }

    private void chooseAvatarFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Chọn file avatar");

        javax.swing.filechooser.FileFilter imageFilter = new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(File f) {
                if (f.isDirectory()) {
                    return true;
                }
                String name = f.getName().toLowerCase();
                return name.endsWith(".jpg") || name.endsWith(".jpeg") ||
                        name.endsWith(".png") || name.endsWith(".gif") ||
                        name.endsWith(".bmp");
            }

            @Override
            public String getDescription() {
                return "Image Files (*.jpg, *.jpeg, *.png, *.gif, *.bmp)";
            }
        };
        fileChooser.setFileFilter(imageFilter);

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            selectedAvatarFile = fileChooser.getSelectedFile();
            avatarFileNameLabel.setText(selectedAvatarFile.getName());
            avatarFileNameLabel.setForeground(new Color(46, 125, 50));
        }
    }
}
