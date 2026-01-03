package com.hotel.frame;

import com.hotel.dialog.CreateInformationDialog;
import com.hotel.dialog.LoginDialog;
import com.hotel.dialog.PinInputDialog;
import com.hotel.model.HotelModel;
import com.hotel.process.Manager;
import com.hotel.util.DBQueries;

import javax.smartcardio.CardException;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class HotelManagerCardFrame extends JFrame {

    private JPanel contentPanel;
    private CardLayout cardLayout;
    private JButton listButton, connectButton;
    private boolean isAdmin;
    private Manager manager;
    JLabel adminLabel;
    private boolean statusConnect;
    JLabel statusLabel;
    JLabel subtitle;
    JPanel headerPanel;
    JButton addButton;
    JButton unlockRoomButton;
    JButton loginSystemButton;
    JPanel navBar;
    JButton customerManagementButton;
    JButton serviceManagementButton;

    public HotelManagerCardFrame() {
        setTitle("QUẢN LÝ THẺ KHÁCH SẠN LE-HOTEL");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setLocationRelativeTo(null);
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        Font defaultFont = new Font("Segoe UI", Font.PLAIN, 16);
        UIManager.put("Label.font", defaultFont);
        UIManager.put("TextField.font", defaultFont);
        UIManager.put("Button.font", defaultFont);
        UIManager.put("ComboBox.font", defaultFont);
        UIManager.put("TitledBorder.font", defaultFont);


        headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        add(contentPanel, BorderLayout.CENTER);

        contentPanel.add(createHomePanel(), "Home");

        contentPanel.add(new HomePanel(this).getPanel(), "Detail");

        contentPanel.add(new CustomerManagementPanel(this).getPanel(), "CustomerManagement");
        contentPanel.add(new ServiceManagementPanel(this).getPanel(), "ServiceManagement");


    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(38, 40, 48));
        panel.setPreferredSize(new Dimension(getWidth(), 60));

        JLabel logo = new JLabel("SYSTEM MANAGER", SwingConstants.LEFT);
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 22));

        try {
            java.net.URL imgURL = getClass().getResource("/316821617_100620079560213_5586547661353507469_n.jpg");

            if (imgURL != null) {
                ImageIcon originalIcon = new ImageIcon(imgURL);
                Image scaledImage = originalIcon.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
                logo.setIcon(new ImageIcon(scaledImage));
                logo.setIconTextGap(15);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        logo.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));

        navBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 30, 18));
        navBar.setOpaque(false);
        JButton homeButton = createNavLink("Trang chủ", "Home");
        homeButton.addActionListener(e -> cardLayout.show(contentPanel, "Home"));
        navBar.add(homeButton);

        customerManagementButton = createNavLink("Quản lý khách hàng", "CustomerManagement");
        customerManagementButton.setVisible(false);
        customerManagementButton.addActionListener(e -> cardLayout.show(contentPanel, "CustomerManagement"));
        navBar.add(customerManagementButton);

        serviceManagementButton = createNavLink("Quản lý dịch vụ", "ServiceManagement");
        serviceManagementButton.setVisible(false);
        serviceManagementButton.addActionListener(e -> cardLayout.show(contentPanel, "ServiceManagement"));
        navBar.add(serviceManagementButton);


        JPanel userActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 12));
        userActions.setOpaque(false);

        adminLabel = new JLabel("Role User");
        adminLabel.setForeground(Color.WHITE);
        adminLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));

        statusLabel = new JLabel("Offline");
        statusLabel.setForeground(new Color(150, 150, 150));
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JPanel adminInfo = new JPanel(new BorderLayout());
        adminInfo.setOpaque(false);
        adminInfo.add(adminLabel, BorderLayout.NORTH);
        adminInfo.add(statusLabel, BorderLayout.SOUTH);

        connectButton = createActionButton("Kết nối thẻ", new Color(46, 125, 50));
        connectButton.addActionListener(e -> toggleConnection());
        userActions.add(connectButton);
        JButton logoutButton = createActionButton("Đăng xuất", new Color(245, 128, 0));
        logoutButton.addActionListener(e -> {
            int option = JOptionPane.showConfirmDialog(this,
                    "Bạn có chắc chắn muốn đăng xuất?",
                    "Xác nhận đăng xuất",
                    JOptionPane.YES_NO_OPTION);
            if (option == JOptionPane.YES_OPTION) {
                if (statusConnect) {
                    toggleConnection();
                }
                setVisible(false);
                LoginDialog loginDialog = new LoginDialog(this);
                loginDialog.setVisible(true);

                if (loginDialog.isLoginSuccessful()) {
                    setUserRole(loginDialog.isAdmin());
                    setVisible(true);
                    if (loginDialog.isAdmin()) {
                        adminLabel.setText("Admin");
                        subtitle.setVisible(false);
                    } else {
                        adminLabel.setText("Guest");
                        subtitle.setVisible(true);
                    }
                } else {
                    System.exit(0);
                }
            }
        });

        userActions.add(adminInfo);
        userActions.add(new JLabel(createIcon(Color.WHITE), SwingConstants.CENTER));
        userActions.add(connectButton);
        userActions.add(logoutButton);

        panel.add(logo, BorderLayout.WEST);
        panel.add(navBar, BorderLayout.CENTER);
        panel.add(userActions, BorderLayout.EAST);

        return panel;
    }


    private void toggleConnection() {
        statusConnect = !statusConnect;
        updateConnectButton();

        if (statusConnect) {
            System.out.println("Chạy vô đây");
            manager = Manager.getInstance();
            try {
                manager.connect();
                Thread.sleep(1000);
            } catch (CardException e) {
                System.out.println("Chạy JCIDE trước.........");
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            HotelModel hotelModel = manager.getCardHotelInfo();
            if (hotelModel != null) {
                addButton.setVisible(false);
                unlockRoomButton.setVisible(true);
                loginSystemButton.setVisible(true);
                cardLayout.show(contentPanel, "Home");
            } else {
                if (isAdmin) {
                    addButton.setVisible(true);
                    unlockRoomButton.setVisible(false);
                    loginSystemButton.setVisible(false);
                    cardLayout.show(contentPanel, "Home");
                } else {
                    PinInputDialog inputDialog = new PinInputDialog(this, "Nhập mã PIN mặc định", "CREATE");
                    inputDialog.setVisible(true);
                    if (inputDialog.getPin() != null) {
                        addButton.setVisible(true);
                        unlockRoomButton.setVisible(false);
                        loginSystemButton.setVisible(false);
                        cardLayout.show(contentPanel, "Home");
                    }
                }


            }

            System.out.println("Đã kết nối thẻ!");
            statusLabel.setText("Online");
            subtitle.setText("Đã kết nối thành công đến thẻ");
        } else {
            try {
                if (manager != null) {
                    manager.disconnect();
                }
            } catch (CardException e) {
                throw new RuntimeException(e);
            }
            addButton.setVisible(false);
            unlockRoomButton.setVisible(false);
            loginSystemButton.setVisible(false);
            cardLayout.show(contentPanel, "Home");
            System.out.println("Đã ngắt kết nối thẻ!");
            statusLabel.setText("Offline");
            subtitle.setText("Vui lòng kết nối thẻ để tiếp tục thao tác");
        }
    }

    private void updateConnectButton() {
        if (statusConnect) {
            connectButton.setText("Ngắt kết nối thẻ");
            connectButton.setBackground(new Color(200, 50, 50));
        } else {
            connectButton.setText("Kết nối thẻ");
            connectButton.setBackground(new Color(46, 125, 50));
        }
    }

    private JButton createNavLink(String text, String command) {
        JButton button = new JButton(text);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 18));
        button.setActionCommand(command);
        return button;
    }

    private JButton createActionButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        return button;
    }

    private Icon createIcon(Color color) {
        return new ImageIcon() {
            public int getIconWidth() {
                return 35;
            }

            public int getIconHeight() {
                return 35;
            }

            public void paintIcon(Component c, Graphics g, int x, int y) {
                g.setColor(new Color(150, 150, 150));
                g.fillOval(x, y, getIconWidth(), getIconHeight());
                g.setColor(color);
                g.fillOval(x + 5, y + 5, getIconWidth() - 10, getIconHeight() - 10);
            }
        };
    }

    private JPanel createHomePanel() {
        JPanel homePanel = new JPanel(new GridBagLayout());
        homePanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(20, 0, 20, 0);
        ImageIcon cardImage = new ImageIcon(getClass().getResource("/316821617_100620079560213_5586547661353507469_n.jpg"));
        JLabel cardIcon = new JLabel(cardImage, SwingConstants.CENTER);

        Image img = cardImage.getImage();
        Image resizedImg = img.getScaledInstance(200, 200, Image.SCALE_SMOOTH);
        cardIcon.setIcon(new ImageIcon(resizedImg));
        homePanel.add(cardIcon, gbc);

        gbc.gridy++;
        JLabel title = new JLabel("QUẢN LÝ THẺ KHÁCH SẠN", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        homePanel.add(title, gbc);

        gbc.gridy++;
        subtitle = new JLabel("Vui lòng kết nối thẻ để tiếp tục thao tác", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        homePanel.add(subtitle, gbc);

        gbc.gridy++;
        addButton = new JButton("Thêm thông tin khách hàng");
        addButton.setFont(new Font("Segoe UI", Font.BOLD, 18));
        addButton.setVisible(false);
        addButton.addActionListener(e -> new CreateInformationDialog(this).setVisible(true));
        homePanel.add(addButton, gbc);

        gbc.gridy++;
        JPanel buttonContainer = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonContainer.setOpaque(false);

        unlockRoomButton = new JButton("Mở khóa phòng");
        unlockRoomButton.setFont(new Font("Segoe UI", Font.BOLD, 18));
        unlockRoomButton.setPreferredSize(new Dimension(250, 50));
        unlockRoomButton.setVisible(false);
        unlockRoomButton.addActionListener(e -> {
            HotelModel hotelModel = manager.getCardHotelInfo();
            if (hotelModel != null) {
                DBQueries dbQueries = new DBQueries();
                try {
                    String roomNumberInDB = dbQueries.getRoomNumber(hotelModel);
                    boolean cardHasLock = false;
                    try {
                        cardHasLock = manager.statusCardIsLock();
                    } catch (CardException ex) {
                        ex.printStackTrace();
                    }
                    if (cardHasLock) {
                        JOptionPane.showMessageDialog(
                                this,
                                "Thẻ đã bị khóa, vui lòng liên hệ admin!",
                                "Thông báo",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                    } else {
                        if (roomNumberInDB == null) {
                            JOptionPane.showMessageDialog(
                                    this,
                                    "Thẻ đã hết hạn, vui lòng tạo lại thông tin!",
                                    "Thông báo",
                                    JOptionPane.INFORMATION_MESSAGE
                            );
                        } else {
                            String roomNumberInCard = hotelModel.getHotelNumberRoom();
                            if (roomNumberInDB.equals(roomNumberInCard)) {
                                JOptionPane.showMessageDialog(
                                        this,
                                        "Mở khóa phòng thành công!",
                                        "Thành công",
                                        JOptionPane.INFORMATION_MESSAGE
                                );
                            } else {
                                JOptionPane.showMessageDialog(
                                        this,
                                        "Đã nhầm phòng!",
                                        "Thông báo",
                                        JOptionPane.INFORMATION_MESSAGE
                                );
                            }
                        }
                    }
                } catch (SQLException ex) {
                    throw new RuntimeException(ex);
                }
            }
        });
        buttonContainer.add(unlockRoomButton);

        loginSystemButton = new JButton("Đăng nhập hệ thống");
        loginSystemButton.setFont(new Font("Segoe UI", Font.BOLD, 18));
        loginSystemButton.setPreferredSize(new Dimension(250, 50));
        loginSystemButton.setVisible(false);
        loginSystemButton.addActionListener(e -> {
            PinInputDialog inputDialog = new PinInputDialog(this, "Nhập mã PIN để đăng nhập", "LOGIN");
            inputDialog.setVisible(true);
            if (inputDialog.getPin() != null) {
                cardLayout.show(contentPanel, "Detail");
            }
        });
        buttonContainer.add(loginSystemButton);

        homePanel.add(buttonContainer, gbc);

        return homePanel;
    }

    private void setupNavigation(JPanel headerPanel) {
        for (Component comp : ((JPanel) headerPanel.getComponent(1)).getComponents()) {
            if (comp instanceof JButton) {
                ((JButton) comp).addActionListener(e -> {
                    String command = e.getActionCommand();
                    HotelModel hotelModel = manager.getCardHotelInfo();
                    System.out.println(hotelModel.toString());
                    if ("Home".equals(command) && hotelModel == null) {
                        cardLayout.show(contentPanel, "Home");
                    } else {
                        cardLayout.show(contentPanel, "Detail");
                    }
                });
            }
        }
    }

    public void setUserRole(boolean isAdmin) {
        this.isAdmin = isAdmin;
        if (isAdmin) {
            adminLabel.setText("Admin");
            contentPanel.add(new HomePanel(this).getPanel(), "Detail");
        } else {
            cardLayout.show(contentPanel, "Home");
            adminLabel.setText("Guest");
        }

        updateMenuVisibility();
    }

    private void updateMenuVisibility() {
        if (customerManagementButton != null) {
            customerManagementButton.setVisible(isAdmin);
        }
        if (serviceManagementButton != null) {
            serviceManagementButton.setVisible(isAdmin);
        }
        if (listButton != null) {
            listButton.setVisible(isAdmin);
        }
    }

    public Manager getManager() {
        return manager;
    }

    public void showInfoDetailPanel(HotelModel hotelModel) {
        HomePanel detailPanel = new HomePanel(this);
        contentPanel.add(detailPanel.getPanel(), "Detail");
        cardLayout.show(contentPanel, "Detail");
    }

    public void showHomeDetailPanel() {
        subtitle.setText("Bạn đã nhập mã PIN sai quá nhiều, Thẻ đã bị khóa");
        addButton.setVisible(false);
        unlockRoomButton.setVisible(false);
        loginSystemButton.setVisible(false);
        try {
            manager.disconnect();
        } catch (CardException e) {
            throw new RuntimeException(e);
        }
        statusLabel.setText("Offline");
        statusConnect = !statusConnect;
        updateConnectButton();
        cardLayout.show(contentPanel, "Home");
    }


}
