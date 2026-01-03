package com.hotel.dialog;

import com.hotel.util.ButtonStyleHelper;
import com.hotel.util.DBQueries;
import com.hotel.util.PasswordUtil;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class LoginDialog extends JDialog {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private boolean loginSuccessful = false;
    private boolean isAdmin = false;

    public LoginDialog(JFrame parent, boolean modal) {
        super(parent, modal);
    }

    private DBQueries dbQueries = new DBQueries();

    public LoginDialog(JFrame parent) {
        super(parent, "Đăng nhập hệ thống", true);
        setSize(500, 400);
        setLocationRelativeTo(parent);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        mainPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("ĐĂNG NHẬP HỆ THỐNG", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = createFormPanel();
        mainPanel.add(formPanel, BorderLayout.CENTER);

        JPanel actionPanel = createActionPanel();
        mainPanel.add(actionPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(30, 0, 30, 0));
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(15, 20, 15, 20);

        Font labelFont = new Font("Segoe UI", Font.BOLD, 18);
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 18);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.3;
        JLabel usernameLabel = new JLabel("Tên đăng nhập:");
        usernameLabel.setFont(labelFont);
        panel.add(usernameLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        usernameField = new JTextField();
        usernameField.setFont(fieldFont);
        usernameField.setPreferredSize(new Dimension(0, 40));
        panel.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.3;
        JLabel passwordLabel = new JLabel("Mật khẩu:");
        passwordLabel.setFont(labelFont);
        panel.add(passwordLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        passwordField = new JPasswordField();
        passwordField.setFont(fieldFont);
        passwordField.setPreferredSize(new Dimension(0, 40));
        panel.add(passwordField, gbc);

        return panel;
    }

    private JPanel createActionPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        Dimension buttonSize = new Dimension(180, 45);

        JButton cancelButton = ButtonStyleHelper.createCancelButton(buttonSize, () -> {
            loginSuccessful = false;
            dispose();
        });
        cancelButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton loginButton = ButtonStyleHelper.createConfirmButton("Đăng nhập", buttonSize, () -> performLogin());
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        getRootPane().setDefaultButton(loginButton);

        panel.add(Box.createHorizontalGlue());
        panel.add(cancelButton);
        panel.add(Box.createHorizontalStrut(30));
        panel.add(loginButton);
        panel.add(Box.createHorizontalGlue());

        return panel;
    }

    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (!username.equals("GUEST") && (username.isEmpty() || password.isEmpty())) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu!",
                    "Lỗi đăng nhập",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (username.equals("GUEST")) {
            loginSuccessful = true;
            isAdmin = false;
            dispose();
        } else {
            try {
                if (dbQueries.checkLogin(username, PasswordUtil.hashPassword(password))) {
                    loginSuccessful = true;
                    isAdmin = true;
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Tên đăng nhập hoặc mật khẩu không đúng!",
                            "Lỗi đăng nhập",
                            JOptionPane.ERROR_MESSAGE);
                    passwordField.setText("");
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public boolean isLoginSuccessful() {
        return loginSuccessful;
    }
    public boolean isAdmin() {
        return isAdmin;
    }
}


