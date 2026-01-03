package com.hotel.util;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class CalendarDatePicker extends JDialog {

    private Date selectedDate = null;
    private JLabel monthYearLabel;
    private JButton[][] dayButtons = new JButton[6][7];
    private Calendar calendar;
    private int selectedDay = -1;
    private int selectedMonth = -1;
    private int selectedYear = -1;

    public CalendarDatePicker(JFrame parent) {
        super(parent, "Vui lòng chọn ngày", true);
        setSize(450, 400);
        setLocationRelativeTo(parent);
        setResizable(false);

        calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, 1);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Vui lòng chọn ngày", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        JPanel calendarPanel = createCalendarPanel();
        mainPanel.add(calendarPanel, BorderLayout.CENTER);
        JPanel buttonPanel = createButtonPanel();
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
        updateCalendar();
    }

    private JPanel createCalendarPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);

        JPanel navPanel = new JPanel(new BorderLayout());
        navPanel.setBackground(Color.WHITE);

        JButton prevButton = new JButton("<");
        prevButton.setFont(new Font("Segoe UI", Font.BOLD, 18));
        prevButton.setPreferredSize(new Dimension(50, 35));
        prevButton.addActionListener(e -> {
            calendar.add(Calendar.MONTH, -1);
            updateCalendar();
        });

        monthYearLabel = new JLabel("", SwingConstants.CENTER);
        monthYearLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));

        JButton nextButton = new JButton(">");
        nextButton.setFont(new Font("Segoe UI", Font.BOLD, 18));
        nextButton.setPreferredSize(new Dimension(50, 35));
        nextButton.addActionListener(e -> {
            calendar.add(Calendar.MONTH, 1);
            updateCalendar();
        });

        navPanel.add(prevButton, BorderLayout.WEST);
        navPanel.add(monthYearLabel, BorderLayout.CENTER);
        navPanel.add(nextButton, BorderLayout.EAST);


        JPanel calendarGrid = new JPanel(new GridLayout(7, 7, 5, 5));
        calendarGrid.setBackground(Color.WHITE);


        String[] dayNames = {"T2", "T3", "T4", "T5", "T6", "T7", "CN"};
        for (String dayName : dayNames) {
            JLabel dayLabel = new JLabel(dayName, SwingConstants.CENTER);
            dayLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            dayLabel.setForeground(new Color(100, 100, 100));
            calendarGrid.add(dayLabel);
        }


        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 7; j++) {
                JButton dayButton = new JButton("");
                dayButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                dayButton.setPreferredSize(new Dimension(45, 35));
                dayButton.setFocusPainted(false);
                dayButton.setBackground(Color.WHITE);
                dayButton.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1));
                
                final int row = i;
                final int col = j;
                dayButton.addActionListener(e -> selectDay(row, col, dayButton));
                
                dayButtons[i][j] = dayButton;
                calendarGrid.add(dayButton);
            }
        }

        panel.add(navPanel, BorderLayout.NORTH);
        panel.add(calendarGrid, BorderLayout.CENTER);

        return panel;
    }

    private void updateCalendar() {
        SimpleDateFormat sdf = new SimpleDateFormat("MM/yyyy");
        monthYearLabel.setText(sdf.format(calendar.getTime()));

        Calendar cal = (Calendar) calendar.clone();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        int firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK);
        int daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
        
        int startDay = (firstDayOfWeek == Calendar.SUNDAY) ? 6 : firstDayOfWeek - 2;

        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 7; j++) {
                dayButtons[i][j].setText("");
                dayButtons[i][j].setEnabled(false);
                dayButtons[i][j].setBackground(Color.WHITE);
                dayButtons[i][j].setForeground(Color.BLACK);
            }
        }

        int day = 1;
        for (int i = 0; i < 6 && day <= daysInMonth; i++) {
            for (int j = 0; j < 7 && day <= daysInMonth; j++) {
                if (i == 0 && j < startDay) {
                    continue;
                }
                dayButtons[i][j].setText(String.valueOf(day));
                dayButtons[i][j].setEnabled(true);
                

                if (day == selectedDay && 
                    calendar.get(Calendar.MONTH) == selectedMonth &&
                    calendar.get(Calendar.YEAR) == selectedYear) {
                    dayButtons[i][j].setBackground(new Color(30, 144, 255));
                    dayButtons[i][j].setForeground(Color.WHITE);
                }
                
                day++;
            }
        }
    }

    private void selectDay(int row, int col, JButton button) {
        String dayText = button.getText();
        if (dayText.isEmpty() || !button.isEnabled()) {
            return;
        }


        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 7; j++) {
                if (dayButtons[i][j].isEnabled() && !dayButtons[i][j].getText().isEmpty()) {
                    dayButtons[i][j].setBackground(Color.WHITE);
                    dayButtons[i][j].setForeground(Color.BLACK);
                }
            }
        }


        button.setBackground(new Color(30, 144, 255));
        button.setForeground(Color.WHITE);

        selectedDay = Integer.parseInt(dayText);
        selectedMonth = calendar.get(Calendar.MONTH);
        selectedYear = calendar.get(Calendar.YEAR);
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 0));
        panel.setBackground(Color.WHITE);

        Dimension buttonSize = new Dimension(150, 45);
        
        JButton cancelButton = ButtonStyleHelper.createCancelButton(buttonSize, () -> {
            selectedDate = null;
            dispose();
        });

        JButton confirmButton = ButtonStyleHelper.createConfirmButton("Chọn", buttonSize, () -> {
            if (selectedDay == -1) {
                JOptionPane.showMessageDialog(this,
                        "Vui lòng chọn một ngày!",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            Calendar cal = Calendar.getInstance();
            cal.set(selectedYear, selectedMonth, selectedDay);
            selectedDate = cal.getTime();
            dispose();
        });

        panel.add(cancelButton);
        panel.add(confirmButton);
        return panel;
    }

    public Date getSelectedDate() {
        return selectedDate;
    }
}

