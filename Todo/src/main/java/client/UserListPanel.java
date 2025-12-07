package client;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.util.List;


public class UserListPanel extends JPanel {

    private DefaultListModel<String> userModel;
    private JList<String> userList;
    private OnUserSelectedListener listener;

    private static final Color BG_NORMAL = new Color(244, 242, 255);
    private static final Color BG_SELECTED = new Color(226, 220, 255);
    private static final Color BG_HOVER = new Color(234, 230, 255);

    public UserListPanel(OnUserSelectedListener listener) {
        this.listener = listener;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(150, 0));
        setBackground(BG_NORMAL);

        userModel = new DefaultListModel<>();
        userList = new JList<>(userModel);
        userList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userList.setOpaque(false);
        userList.setCellRenderer(new UserCellRenderer());

        userList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && listener != null) {
                String selectedUser = userList.getSelectedValue();
                if (selectedUser != null) {
                    listener.onUserSelected(selectedUser);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(userList);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(BG_NORMAL);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        add(scrollPane, BorderLayout.CENTER);
    }

    public void setUsers(List<String> users) {
        removeAll(); // 기존 버튼들 제거

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));  // 세로 정렬

        for (String user : users) {
            JButton userButton = new JButton(user);
            userButton.setAlignmentX(Component.CENTER_ALIGNMENT);

            // 🎨 버튼 디자인 (FlatLaf 스타일 유지)
            userButton.setFocusPainted(false);
            userButton.setBackground(new Color(230, 230, 255));
            userButton.setMaximumSize(new Dimension(120, 32));

            // 🔹 버튼 클릭 시 해당 사용자 할 일 불러오기
            userButton.addActionListener(e -> {
                if (listener != null) {
                    listener.onUserSelected(user);
                }
            });

            add(userButton);
            add(Box.createVerticalStrut(5)); // 버튼 간격
        }

        revalidate();  // UI 갱신
        repaint();
    }


    public void addUser(String nickname) {
        if (!userModel.contains(nickname)) {
            userModel.addElement(nickname);
        }
    }

    public void removeUser(String nickname) {
        userModel.removeElement(nickname);
    }

    public String getSelectedUser() {
        return userList.getSelectedValue();
    }

    public interface OnUserSelectedListener {
        void onUserSelected(String nickname);
    }

    private static class UserCellRenderer extends JPanel implements ListCellRenderer<String> {

        private JLabel avatarLabel;
        private JLabel nameLabel;

        public UserCellRenderer() {
            setLayout(new BorderLayout(8, 0));
            setOpaque(true);
            setBorder(new EmptyBorder(6, 10, 6, 10));

            avatarLabel = new JLabel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    int size = Math.min(getWidth(), getHeight());
                    int x = (getWidth() - size) / 2;
                    int y = (getHeight() - size) / 2;

                    g2.setColor(new Color(180, 160, 255));
                    g2.fillOval(x, y, size, size);
                    g2.dispose();
                }
            };
            avatarLabel.setPreferredSize(new Dimension(28, 28));

            nameLabel = new JLabel();
            nameLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));

            add(avatarLabel, BorderLayout.WEST);
            add(nameLabel, BorderLayout.CENTER);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends String> list, String value,
                                                      int index, boolean isSelected, boolean cellHasFocus) {

            nameLabel.setText(value);

            String initial = value != null && !value.isBlank()
                    ? value.substring(0, 1).toUpperCase()
                    : "?";
            avatarLabel.setText(initial);
            avatarLabel.setHorizontalAlignment(SwingConstants.CENTER);
            avatarLabel.setForeground(Color.WHITE);

            if (isSelected) {
                setBackground(BG_SELECTED);
                nameLabel.setForeground(new Color(70, 60, 120));
            } else if (cellHasFocus) {
                setBackground(BG_HOVER);
                nameLabel.setForeground(new Color(70, 60, 120));
            } else {
                setBackground(BG_NORMAL);
                nameLabel.setForeground(new Color(90, 80, 140));
            }

            return this;
        }
    }
}
