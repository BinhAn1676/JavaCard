package com.hotel.util;

import javax.swing.*;
import java.awt.*;

public class ButtonStyleHelper {

    public static void styleButton(JButton button, Color backgroundColor, Color foregroundColor, Dimension size) {
        button.setBackground(backgroundColor);
        button.setForeground(foregroundColor);
        if (size != null) {
            button.setPreferredSize(size);
            button.setMinimumSize(size);
            button.setMaximumSize(size);
        }
        button.setFont(new Font("Segoe UI", Font.BOLD, 18));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
    }

    public static void applyBackgroundFix(JButton button) {

        JButton originalButton = button;


    }

    public static JButton createCancelButton(Dimension size, Runnable onAction) {
        JButton button = new JButton("Hủy") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);


                g2.setColor(new Color(211, 47, 47));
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
        button.setBackground(new Color(211, 47, 47));
        button.setForeground(Color.WHITE);
        button.setPreferredSize(size);
        button.setMinimumSize(size);
        button.setMaximumSize(size);
        button.setFont(new Font("Segoe UI", Font.BOLD, 18));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        if (onAction != null) {
            button.addActionListener(e -> onAction.run());
        }
        return button;
    }

    public static JButton createConfirmButton(String text, Dimension size, Runnable onAction) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);


                g2.setColor(new Color(46, 125, 50));
                g2.fillRect(0, 0, getWidth(), getHeight());


                g2.setColor(getForeground());
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                String buttonText = getText();
                int textX = (getWidth() - fm.stringWidth(buttonText)) / 2;
                int textY = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(buttonText, textX, textY);

                g2.dispose();
            }
        };
        button.setBackground(new Color(46, 125, 50));
        button.setForeground(Color.WHITE);
        button.setPreferredSize(size);
        button.setMinimumSize(size);
        button.setMaximumSize(size);
        button.setFont(new Font("Segoe UI", Font.BOLD, 18));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        if (onAction != null) {
            button.addActionListener(e -> onAction.run());
        }
        return button;
    }

    public static JButton createStyledButton(String text, Color backgroundColor, Color foregroundColor, Dimension size, Runnable onAction) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        styleButton(button, backgroundColor, foregroundColor, size);
        if (onAction != null) {
            button.addActionListener(e -> onAction.run());
        }
        return button;
    }
}


