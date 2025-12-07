package client;

import com.formdev.flatlaf.FlatClientProperties;
import javax.swing.*;
import java.awt.*;
import java.time.*;

public class CalendarPopup extends JDialog {

    private YearMonth currentMonth;
    private JLabel titleLabel;
    private JPanel calendarPanel;
    
    private OnDateSelectedListener dateSelectedListener;

    public interface OnDateSelectedListener {
        void onDateSelected(LocalDate date);
    }

    public CalendarPopup(JFrame parent, OnDateSelectedListener listener, LocalDate initialDate) {
        super(parent, "📅 날짜 선택", true);
        this.currentMonth = YearMonth.from(initialDate);
        this.dateSelectedListener = listener; // 💡 리스너 저장

        setSize(420, 420);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(250, 248, 255));

        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createCalendarPanel(this.dateSelectedListener), BorderLayout.CENTER); // 💡 저장된 리스너 전달
        add(createBottomPanel(), BorderLayout.SOUTH);
    }

    /** 🔹 상단 월/년도 표시 + 이전/다음 버튼 */
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(245, 242, 255));
        header.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton prevButton = new JButton("◀");
        styleNavButton(prevButton);
        prevButton.addActionListener(e -> moveMonth(-1));

        JButton nextButton = new JButton("▶");
        styleNavButton(nextButton);
        nextButton.addActionListener(e -> moveMonth(1));

        titleLabel = new JLabel(getMonthTitle(), SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        titleLabel.setForeground(new Color(60, 50, 120));

        header.add(prevButton, BorderLayout.WEST);
        header.add(titleLabel, BorderLayout.CENTER);
        header.add(nextButton, BorderLayout.EAST);

        return header;
    }

    /** 🔹 달력 생성 패널 */
    private JPanel createCalendarPanel(OnDateSelectedListener listener) {
        if (calendarPanel != null) remove(calendarPanel);

        calendarPanel = new JPanel(new GridLayout(0, 7, 6, 6));
        calendarPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        calendarPanel.setBackground(Color.WHITE);

        // 요일 표시
        String[] days = {"월", "화", "수", "목", "금", "토", "일"};
        for (String d : days) {
            JLabel label = new JLabel(d, SwingConstants.CENTER);
            label.setOpaque(true);
            label.setBackground(new Color(230, 225, 255));
            label.setFont(new Font("SansSerif", Font.BOLD, 13));

            if (d.equals("일")) label.setForeground(new Color(200, 50, 50));
            else if (d.equals("토")) label.setForeground(new Color(50, 80, 200));
            else label.setForeground(new Color(60, 60, 80));

            label.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
            calendarPanel.add(label);
        }

        // 빈칸 채우기
        LocalDate first = currentMonth.atDay(1);
        int startDay = first.getDayOfWeek().getValue();
        if (startDay == 7) startDay = 0;
        for (int i = 1; i < startDay; i++) {
            calendarPanel.add(new JLabel(""));
        }

        // 날짜 버튼
        int lastDay = currentMonth.lengthOfMonth();
        for (int day = 1; day <= lastDay; day++) {
            LocalDate date = currentMonth.atDay(day);

            JButton btn = new JButton(String.valueOf(day));
            styleDayButton(btn);

            // 오늘 날짜 강조
            if (date.equals(LocalDate.now())) {
                btn.putClientProperty(FlatClientProperties.STYLE, ""
                        + "background: #E8E3FF;"
                        + "borderColor: #7A5AF5;"
                        + "foreground: #2F1E82;"
                        + "font: bold;"
                        + "arc: 15;");
            }

            // 토요일 파란색 / 일요일 빨간색 텍스트
            DayOfWeek dow = date.getDayOfWeek();
            if (dow == DayOfWeek.SUNDAY) {
                btn.setForeground(new Color(200, 50, 50));
            } else if (dow == DayOfWeek.SATURDAY) {
                btn.setForeground(new Color(50, 80, 200));
            }

            btn.addActionListener(e -> {
                listener.onDateSelected(date); // 날짜 전달
                dispose(); // 팝업 닫기
            });

            calendarPanel.add(btn);
        }

        add(calendarPanel, BorderLayout.CENTER);
        revalidate();
        repaint();
        return calendarPanel;
    }

    /** 🔹 닫기 버튼 */
    private JPanel createBottomPanel() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        bottom.setBackground(new Color(245, 242, 255));

        JButton closeBtn = new JButton("닫기");
        styleNavButton(closeBtn);
        closeBtn.setText("닫기");
        closeBtn.addActionListener(e -> dispose());

        bottom.add(closeBtn);
        return bottom;
    }

    /** 🔹 이전/다음/닫기 버튼 스타일 */
    private void styleNavButton(JButton btn) {
        btn.putClientProperty("JButton.buttonType", "roundRect");
        btn.setPreferredSize(new Dimension(70, 32));
        btn.setFocusPainted(false);
        btn.setBackground(new Color(210, 200, 245));
        btn.setForeground(new Color(70, 60, 120));
    }

    /** 🔹 날짜 버튼 스타일 */
    private void styleDayButton(JButton btn) {
        btn.putClientProperty("JButton.buttonType", "roundRect");
        btn.setFocusPainted(false);
        btn.setBackground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
    }

    /** 🔹 월 변경 후 UI 갱신 */
    private void moveMonth(int amount) {
        currentMonth = currentMonth.plusMonths(amount);
        titleLabel.setText(getMonthTitle());
        // 💡 수정: 저장된 리스너를 createCalendarPanel에 다시 전달
        createCalendarPanel(this.dateSelectedListener);
    }

    private String getMonthTitle() {
        return currentMonth.getYear() + "년 " + currentMonth.getMonthValue() + "월";
    }
}