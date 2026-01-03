package com.hotel.dialog;

import com.hotel.dao.DBConnection;
import com.hotel.frame.HotelManagerCardFrame;
import com.hotel.model.HotelModel;
import com.hotel.process.Manager;
import com.hotel.util.ButtonStyleHelper;
import com.hotel.util.DBQueries;
import com.hotel.util.RoundedTextField;
import com.hotel.util.CalendarDatePicker;

import javax.smartcardio.CardException;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class CreateInformationDialog extends JDialog {

    private Date checkInDateTime;
    private Date checkOutDateTime;
    private RoundedTextField nameField;
    private RoundedTextField phoneField;
    private RoundedTextField addressField;
    private RoundedTextField roomNumberField;
    private Manager manager;
    private JButton avatarButton;
    private File selectedAvatarFile;
    private JLabel avatarFileNameLabel;

    public CreateInformationDialog(JFrame parent) {
        super(parent, "Thêm mới thông tin khách hàng", true);
        setSize(800, 750);
        setLocationRelativeTo(parent);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        mainPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Thêm mới thông tin khách hàng", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(46, 125, 50));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = createFormPanel();
        mainPanel.add(formPanel, BorderLayout.CENTER);

        JPanel actionPanel = createActionPanel();
        mainPanel.add(actionPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbcLabel = new GridBagConstraints();
        gbcLabel.gridx = 0;
        gbcLabel.anchor = GridBagConstraints.WEST;
        gbcLabel.insets = new Insets(20, 0, 10, 20);

        GridBagConstraints gbcField = new GridBagConstraints();
        gbcField.gridx = 1;
        gbcField.fill = GridBagConstraints.HORIZONTAL;
        gbcField.weightx = 1.0;
        gbcField.insets = new Insets(20, 0, 10, 0);

        Font labelFont = new Font("Segoe UI", Font.BOLD, 18);
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 18);

        String[] labels = {
                "Tên khách hàng:",
                "Số điện thoại:",
                "Địa chỉ:",
                "Số phòng:",
                "Ảnh khách hàng:",
                "Thời gian nhận phòng:",
                "Thời gian trả phòng:"
        };

        int row = 0;

        for (String labelText : labels) {
            gbcLabel.gridy = row;
            JLabel label = new JLabel(labelText);
            label.setFont(labelFont);
            panel.add(label, gbcLabel);

            gbcField.gridy = row;
            if (labelText.equals("Ảnh khách hàng:")) {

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

                panel.add(avatarPanel, gbcField);

            }
            else if (labelText.contains("Thời gian")) {
                boolean isCheckIn = labelText.contains("nhận phòng");
                JButton datePickerButton = createDatePickerButton(isCheckIn);
                datePickerButton.setPreferredSize(new Dimension(0, 34));
                panel.add(datePickerButton, gbcField);
            } else {
                RoundedTextField textField = new RoundedTextField();
                textField.setFont(fieldFont);
                textField.setBackground(new Color(250, 250, 250));
                textField.setPreferredSize(new Dimension(0, 50));
                panel.add(textField, gbcField);

                switch (row) {
                    case 0 -> nameField = textField;
                    case 1 -> phoneField = textField;
                    case 2 -> addressField = textField;
                    case 3 -> roomNumberField = textField;
                }
            }

            row++;
        }

        gbcField.gridy = row;
        gbcField.weighty = 1.0;
        panel.add(Box.createVerticalGlue(), gbcField);

        return panel;
    }

    private JButton createDatePickerButton(boolean isCheckIn) {
        JButton datePickerButton = new JButton("Chọn thời gian") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(new Color(46, 125, 50));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                String text = getText();
                int textX = (getWidth() - fm.stringWidth(text)) / 2;
                int textY = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(text, textX, textY);

                g2.dispose();
            }
        };

        datePickerButton.setFont(new Font("Segoe UI", Font.BOLD, 18));
        datePickerButton.setForeground(Color.WHITE);
        datePickerButton.setFocusPainted(false);
        datePickerButton.setBorderPainted(false);
        datePickerButton.setOpaque(false);
        datePickerButton.setContentAreaFilled(false);
        datePickerButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(27, 94, 32), 2),
                BorderFactory.createEmptyBorder(6, 18, 6, 18)
        ));

        datePickerButton.addActionListener(e -> {
            CalendarDatePicker dateDialog = new CalendarDatePicker((JFrame) getParent());
            dateDialog.setVisible(true);
            Date selected = dateDialog.getSelectedDate();

            if (selected != null) {
                if (isCheckIn) {
                    checkInDateTime = selected;
                } else {
                    checkOutDateTime = selected;
                }

                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                datePickerButton.setText(sdf.format(selected));
            }
        });

        return datePickerButton;
    }

    private JPanel createActionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 60, 30));
        panel.setBackground(Color.WHITE);

        Dimension buttonSize = new Dimension(200, 50);

        JButton exitButton = ButtonStyleHelper.createCancelButton(buttonSize, this::dispose);
        exitButton.setText("Thoát");
        exitButton.setFont(new Font("Segoe UI", Font.BOLD, 18));

        JButton saveButton = ButtonStyleHelper.createConfirmButton("Lưu", buttonSize, () -> {
            String name = nameField.getText();
            String phone = phoneField.getText();
            String address = addressField.getText();
            String roomNumber = roomNumberField.getText();
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            String checkInStr = (checkInDateTime != null) ? sdf.format(checkInDateTime) + " 14:00" : "Chưa chọn";
            String checkOutStr = (checkOutDateTime != null) ? sdf.format(checkOutDateTime) + " 12:00" : "Chưa chọn";
            System.out.println(checkInStr + " " + checkOutStr);

            String errValidate = checkValidate(name, phone, address, roomNumber, checkInStr, checkOutStr);
            if (errValidate != null) {
                JOptionPane.showMessageDialog(this,
                        errValidate,
                        "Lỗi khi thêm mới thông tin khách hàng",
                        JOptionPane.ERROR_MESSAGE);

            } else {
                PINDialog pinDialog = new PINDialog((JFrame) getParent());
                pinDialog.setVisible(true);
                if (pinDialog.getPin() != null) {
                    HotelModel hotelModel = new HotelModel();
                    manager = Manager.getInstance();
                    String idCard = manager.createIdCard();
                    hotelModel.setCustomerAddress(address);
                    hotelModel.setCustomerName(name);
                    hotelModel.setCustomerPhone(phone);
                    hotelModel.setIdCard(idCard);
                    hotelModel.setCustomerMoney("0");
                    hotelModel.setHotelNumberRoom(roomNumber);
                    hotelModel.setHotelTimeStart(checkInStr);
                    hotelModel.setHotelTimeEnd(checkOutStr);
                    
                    if (selectedAvatarFile != null && selectedAvatarFile.exists()) {
                        byte[] avatar = selectedAvatarFile != null ? fromFile(selectedAvatarFile) : null;
                        try {
                            manager.updateAvatar(avatar);
                        } catch (CardException e) {
                            throw new RuntimeException(e);
                        }
                        try {
                            File avatarDir = new File("avatars");
                            if (!avatarDir.exists()) {
                                avatarDir.mkdirs();
                            }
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
                        manager.getAvatar();
                        manager.createPIN( pinDialog.getPin());
                        manager.createCardHotelInfo(hotelModel);
                        DBQueries dbQueries = new DBQueries();
                        dbQueries.storeHisPIN(hotelModel,pinDialog.getPin());
                    } catch (CardException e) {
                        throw new RuntimeException(e);
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }

                    JOptionPane.showMessageDialog(this,
                            "Đã thêm mới thông tin khách hàng và tạo mã PIN thành công!",
                            "Thành công",
                            JOptionPane.INFORMATION_MESSAGE);
                    HotelManagerCardFrame hotelManagerCardFrame = (HotelManagerCardFrame) SwingUtilities.getWindowAncestor(this);
                    hotelManagerCardFrame.showInfoDetailPanel(hotelModel);
                    dispose();
                }
            }
        });
        saveButton.setFont(new Font("Segoe UI", Font.BOLD, 18));

        panel.add(exitButton);
        panel.add(saveButton);

        return panel;
    }
    public static byte [] fromFile( File file) {
        try {
            FileInputStream fileInputStream = new FileInputStream(file);
            byte[] buffer = new byte[(int) file.length()];
            fileInputStream.read(buffer);
            fileInputStream.close();
            return buffer;
        } catch (IOException e) {
            return null;
        }
    }
    public static String checkValidate(String name, String phone, String address, String roomNumber, String checkIn, String checkOut) {
        if (name == null || name.isEmpty()) {
            return "Tên không được để trống";
        }
        if (phone == null || phone.isEmpty()) {
            return "Số điện thoại không được để trống";
        }
        if (address == null || address.isEmpty()) {
            return "Địa chỉ không được để trống";
        }
        if (roomNumber == null || roomNumber.isEmpty()) {
            return "Số phòng không được để trống";
        }
        if (checkIn == null || checkIn.isEmpty()) {
            return "Thời gian check-in không được để trống";
        }
        if (checkOut == null || checkOut.isEmpty()) {
            return "Thời gian check-out không được để trống";
        }

        if (!phone.matches("\\d{10}")) {
            return "Số điện thoại phải gồm 10 chữ số";
        }
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        sdf.setLenient(false);
        Date now = new Date();
        Date checkInDate;
        Date checkOutDate;

        try {
            checkInDate = sdf.parse(checkIn);
        } catch (ParseException e) {
            return "Thời gian check-in không hợp lệ";
        }

        try {
            checkOutDate = sdf.parse(checkOut);
        } catch (ParseException e) {
            return "Thời gian check-out không hợp lệ";
        }

        if (checkInDate.before(now)) {
            return "Thời gian check-in phải lớn hơn hoặc bằng thời gian hiện tại";
        }

        if (!checkOutDate.after(checkInDate)) {
            return "Thời gian check-out phải lớn hơn thời gian check-in";
        }
        DBQueries dbQueries = new DBQueries();
        boolean isRoomBusy =false;
        try {
            isRoomBusy = dbQueries.isRoomBusy(roomNumber,checkIn,checkOut);
        } catch (SQLException e) {
            e.printStackTrace();
            isRoomBusy = false;
        }
        if (isRoomBusy) {
            return "Phòng này đã được đặt\nVui lòng chọn phòng khác hoặc thời gian khác";
        }
        return null;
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

    public Date getCheckInDateTime() {
        return checkInDateTime;
    }

    public Date getCheckOutDateTime() {
        return checkOutDateTime;
    }
}