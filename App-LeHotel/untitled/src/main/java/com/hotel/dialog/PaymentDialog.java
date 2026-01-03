package com.hotel.dialog;

import com.hotel.model.HotelModel;
import com.hotel.process.Manager;
import com.hotel.util.ButtonStyleHelper;
import com.hotel.util.CalendarDatePicker;
import com.hotel.util.DBQueries;
import org.json.JSONObject;

import javax.smartcardio.CardException;
import javax.swing.*;
import java.awt.*;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SignatureException;
import java.security.spec.InvalidKeySpecException;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class PaymentDialog extends JDialog {

    private List<Service> selectedServices = new ArrayList<>();
    private String pin = null;
    private Date renewalDate = null;
    private JButton datePickerButton;
    private Manager manager;
    private com.hotel.frame.HomePanel homePanel;
    private JLabel balanceLabel;

    public PaymentDialog(JFrame parent) {
        this(parent, null);
    }

    public PaymentDialog(JFrame parent, com.hotel.frame.HomePanel homePanel) {
        super(parent, "Thanh toán dịch vụ", true);
        manager = Manager.getInstance();
        this.homePanel = homePanel;
        setSize(750, 600);
        setLocationRelativeTo(parent);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(Color.WHITE);


        JLabel titleLabel = new JLabel("Thanh toán dịch vụ", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(30, 20, 20, 20));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel servicePanel = createServicePanel();
        servicePanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        mainPanel.add(servicePanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(Color.WHITE);
        
        JPanel balancePanel = createBalancePanel();
        balancePanel.setBorder(BorderFactory.createEmptyBorder(10, 40, 10, 40));
        bottomPanel.add(balancePanel, BorderLayout.NORTH);

        JPanel actionPanel = createActionPanel();
        actionPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 30, 20));
        bottomPanel.add(actionPanel, BorderLayout.SOUTH);
        
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
        
        updateBalance();
    }
    
    private JPanel createBalancePanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panel.setBackground(Color.WHITE);
        
        JLabel balanceTitleLabel = new JLabel("Số dư còn lại trong thẻ: ");
        balanceTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        panel.add(balanceTitleLabel);
        
        balanceLabel = new JLabel("0 VND");
        balanceLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        balanceLabel.setForeground(new Color(46, 125, 50));
        panel.add(balanceLabel);
        
        return panel;
    }
    
    private void updateBalance() {
        try {
            HotelModel hotelModel = manager.getCardHotelInfo();
            if (hotelModel != null) {
                String moneyStr = hotelModel.getCustomerMoney();
                try {
                    long money = Long.parseLong(moneyStr);
                    DecimalFormat df = new DecimalFormat("#,###");
                    balanceLabel.setText(df.format(money) + " VND");
                } catch (NumberFormatException e) {
                    balanceLabel.setText(moneyStr + " VND");
                }
            } else {
                balanceLabel.setText("Không có thông tin");
            }
        } catch (Exception e) {
            balanceLabel.setText("Lỗi khi tải số dư");
        }
    }

    private JPanel createServicePanel() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);

        JLabel instructionLabel = new JLabel("Chọn dịch vụ (có thể chọn nhiều):");
        instructionLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        instructionLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        mainPanel.add(instructionLabel, BorderLayout.NORTH);

        JPanel checkboxPanel = new JPanel(new GridLayout(2, 2, 15, 15));
        checkboxPanel.setBackground(Color.WHITE);

        Font checkboxFont = new Font("Segoe UI", Font.PLAIN, 18);

        String[] services = {"Spa", "Bar", "Ăn uống", "Gia hạn thẻ"};
        DBQueries dbQueries = new DBQueries();
        List<Service> serviceList = new ArrayList<>();
        try {
            List<JSONObject> listServiceJson = dbQueries.getAllService();
            for (JSONObject obj : listServiceJson) {
                Service service = new Service(obj.getInt("id"), obj.getString("name"), obj.getDouble("price_per_unit"), obj.getString("unit"));
                serviceList.add(service);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        checkboxPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int col = 0;
        int row = 0;
        for (Service service : serviceList) {
            JPanel serviceContainer = createServiceItem(service);

            gbc.gridx = col;
            gbc.gridy = row;
            checkboxPanel.add(serviceContainer, gbc);

            col++;
            if (col == 2) {
                col = 0;
                row++;
            }
        }

        JPanel contentPanel = new JPanel(new BorderLayout(0, 20));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.add(checkboxPanel, BorderLayout.CENTER);

        datePickerButton = new JButton("Chọn ngày gia hạn") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(46, 125, 50));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(getForeground());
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
        datePickerButton.setBackground(new Color(46, 125, 50));
        datePickerButton.setForeground(Color.WHITE);
        datePickerButton.setFocusPainted(false);
        datePickerButton.setBorderPainted(false);
        datePickerButton.setOpaque(false);
        datePickerButton.setContentAreaFilled(false);
        datePickerButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(27, 94, 32), 2),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));
        datePickerButton.setPreferredSize(new Dimension(350, 60));
        datePickerButton.setVisible(false);
        datePickerButton.addActionListener(e -> {
            CalendarDatePicker dateDialog = new CalendarDatePicker((JFrame) getParent());
            dateDialog.setVisible(true);
            if (dateDialog.getSelectedDate() != null) {
                renewalDate = dateDialog.getSelectedDate();
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                datePickerButton.setText("Ngày đã chọn: " + sdf.format(renewalDate));
            }
        });

        JPanel buttonContainer = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        buttonContainer.setBackground(Color.WHITE);
        buttonContainer.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        buttonContainer.add(datePickerButton);
        contentPanel.add(buttonContainer, BorderLayout.SOUTH);

        mainPanel.add(contentPanel, BorderLayout.CENTER);
        return mainPanel;
    }

    private long calculateDays(Date selectedDate) {
        Date today = new Date();
        long diff = selectedDate.getTime() - today.getTime();
        return TimeUnit.MILLISECONDS.toDays(diff);
    }

    private JPanel createActionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 0));
        panel.setBackground(Color.WHITE);

        Dimension buttonSize = new Dimension(180, 45);

        JButton cancelButton = ButtonStyleHelper.createCancelButton(buttonSize, () -> {
            selectedServices.clear();
            pin = null;
            dispose();
        });

        JButton confirmButton = ButtonStyleHelper.createConfirmButton("Xác nhận", buttonSize, () -> {
            if (selectedServices.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Vui lòng chọn ít nhất một dịch vụ!",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            PinInputDialog pinDialog = new PinInputDialog((JFrame) getParent(), "Nhập mã PIN để xác nhận thanh toán","LOGIN");
            pinDialog.setVisible(true);
            
            String enteredPin = pinDialog.getPin();
            if (enteredPin == null) {
                if (pinDialog.checkBlock()){
                    dispose();
                }
                return;
            }

            try {
                Integer retryCount = manager.verify(enteredPin);
                if (retryCount != null) {
                    if (retryCount > 0) {
                        JOptionPane.showMessageDialog(this,
                                "Mã PIN sai!\nSố lần thử còn lại: " + retryCount,
                                "Lỗi",
                                JOptionPane.ERROR_MESSAGE);
                        return;
                    } else {
                        JOptionPane.showMessageDialog(this,
                                "Thẻ đã bị khóa!",
                                "Lỗi",
                                JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }
            } catch (CardException e) {
                JOptionPane.showMessageDialog(this,
                        "Lỗi khi xác minh PIN: " + e.getMessage(),
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // PIN đúng, tiếp tục thanh toán
            double totalAmount = 0;

            for (Service s : selectedServices) {
                if (s.getName().equals("Gia hạn thẻ")) {
                    long days = calculateDays(renewalDate);
                    if (days <= 0) {
                        JOptionPane.showMessageDialog(this,
                                "Ngày gia hạn không hợp lệ!",
                                "Lỗi",
                                JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    totalAmount += days * s.getPrice();
                } else {
                    totalAmount += s.getPrice();
                }
            }
            HotelModel hotelModel = manager.getCardHotelInfo();
            Long currentMoney = Long.parseLong(hotelModel.getCustomerMoney());
            DecimalFormat df = new DecimalFormat("#,###");
            if (currentMoney < totalAmount) {
                JOptionPane.showMessageDialog(this,
                        "Số dư trong thẻ không đủ!",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
                return;
            } else {
                boolean checkRSA;
                try {
                    checkRSA = manager.verifyRSA(hotelModel);
                    System.out.println(checkRSA);
                } catch (CardException e) {
                    throw new RuntimeException(e);
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
                System.out.println();
                if (checkRSA) {
                    Long remainingMoney = currentMoney - (long) totalAmount;
                    hotelModel.setCustomerMoney(String.valueOf(remainingMoney));
                    try {
                        manager.updateCardHotelInfo(hotelModel);
                    } catch (CardException e) {
                        throw new RuntimeException(e);
                    }

                    String message = "Thanh toán thành công!\n\n";
                    DBQueries dbQueries = new DBQueries();

                    for (Service s : selectedServices) {
                        message += "- " + s.getName() + "\n";
                        try {
                            dbQueries.storeHisPayment(hotelModel,s.getName(), String.valueOf(s.getPrice()));
                        } catch (SQLException e) {
                            throw new RuntimeException(e);
                        }
                    }
                    message += "\nTổng tiền: " + df.format(totalAmount) + " VNĐ";

                    JOptionPane.showMessageDialog(this, message, "Thành công", JOptionPane.INFORMATION_MESSAGE);
                    if (homePanel != null) {
                        homePanel.reloadCustomerInfo();
                    }
                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                    String timeCheckOut = (renewalDate != null) ? sdf.format(renewalDate) + " 14:00" : null;
                    if (timeCheckOut != null) {
                        try {
                            dbQueries.updateTimeCheckout(hotelModel,timeCheckOut);
                        } catch (SQLException e) {
                            throw new RuntimeException(e);
                        }

                    }
                    updateBalance();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Xác minh thẻ thất bại!",
                            "Lỗi",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            dispose();
        });

        getRootPane().setDefaultButton(confirmButton);

        panel.add(cancelButton);
        panel.add(confirmButton);
        return panel;
    }
    private JPanel createServiceItem(Service service) {
        JPanel serviceContainer = new JPanel(new BorderLayout(10, 5));
        serviceContainer.setBackground(Color.WHITE);
        serviceContainer.setPreferredSize(new Dimension(300, 80));

        serviceContainer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 2),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JCheckBox checkBox = new JCheckBox(service.getName());
        checkBox.setFont(new Font("Segoe UI", Font.BOLD, 16));
        checkBox.setOpaque(false);

        JLabel priceLabel = new JLabel(
                String.format("%,.0f VNĐ / %s", service.getPrice(), service.getUnit())
        );
        priceLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        priceLabel.setForeground(Color.GRAY);

        checkBox.addActionListener(e -> {
            if (checkBox.isSelected()) {
                if (!selectedServices.contains(service)) {
                    selectedServices.add(service);
                }
                if (service.getName().equals("Gia hạn thẻ")) {
                    datePickerButton.setVisible(true);
                }
                serviceContainer.setBorder(BorderFactory.createLineBorder(
                        new Color(30, 144, 255), 3));
            } else {
                selectedServices.remove(service);
                if (service.getName().equals("Gia hạn thẻ")) {
                    datePickerButton.setVisible(false);
                }
                serviceContainer.setBorder(BorderFactory.createLineBorder(
                        new Color(200, 200, 200), 2));
            }
        });

        serviceContainer.add(checkBox, BorderLayout.NORTH);
        serviceContainer.add(priceLabel, BorderLayout.SOUTH);

        return serviceContainer;
    }


    public List<Service> getSelectedServices() {
        return selectedServices;
    }

    public String getPin() {
        return pin;
    }

    class Service {
        private int id;
        private String name;
        private double price;
        private String unit;

        public Service(int id, String name, double price, String unit) {
            this.id = id;
            this.name = name;
            this.price = price;
            this.unit = unit;
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public double getPrice() {
            return price;
        }

        public String getUnit() {
            return unit;
        }

        @Override
        public String toString() {
            return name + " - " + String.format("%,.0f", price) + " VNĐ/" + unit;
        }
    }
}


