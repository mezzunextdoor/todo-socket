package client;

import com.formdev.flatlaf.intellijthemes.FlatArcIJTheme;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 * 로그인 프레임 (닉네임 입력 → 서버 연결 → MainFrame 이동)
 */
public class LoginFrame extends JFrame {

    private JTextField nicknameField;
    private JButton loginButton;
    private JLabel titleLabel;

    public LoginFrame() {
        try {
            FlatArcIJTheme.setup(); 
        } catch (Exception e) {
            e.printStackTrace();
        }

        setTitle("ToDoList 로그인");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(createMainPanel(), BorderLayout.CENTER);

        setVisible(true);
    }

    private JPanel createMainPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(245, 242, 255));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        titleLabel = new JLabel("ToDoList");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        titleLabel.setForeground(new Color(80, 70, 140));

        nicknameField = new JTextField();
        nicknameField.setPreferredSize(new Dimension(200, 35));
        nicknameField.putClientProperty("JTextField.placeholderText", "닉네임을 입력하세요");
        nicknameField.putClientProperty("JComponent.roundRect", true);

        loginButton = new JButton("로그인");
        loginButton.putClientProperty("JButton.buttonType", "roundRect");
        loginButton.setBackground(new Color(210, 200, 245));
        loginButton.addActionListener(this::connectToServer);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        gbc.gridy = 1;
        panel.add(nicknameField, gbc);

        gbc.gridy = 2;
        panel.add(loginButton, gbc);

        return panel;
    }

        private void connectToServer(ActionEvent e) {
        String nickname = nicknameField.getText().trim();

        if (nickname.isEmpty()) {
            JOptionPane.showMessageDialog(this, "닉네임을 입력하세요.", "입력 오류", JOptionPane.WARNING_MESSAGE);
            return;
        }

        dispose();
        new ToDoClient(nickname); 
    }
    
    public static void main(String[] args) {
        new LoginFrame(); 
    }


}
