package client;

import com.formdev.flatlaf.intellijthemes.FlatArcIJTheme;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class MainFrame extends JFrame {

    private UserListPanel userListPanel;
    private JPanel taskListPanel;
    private JTextField inputField;
    private JButton addButton;
    private JLabel connectionStatusLabel;
    private ToDoClient client;
    private String nickname;
    
    private String currentViewedUser; 
    private LocalDate currentSelectedDate; // 💡 필드 선언 (Cannot be resolved 오류 해결)

    public MainFrame(ToDoClient client) {
        this.client = client;
        this.nickname = client.getNickname();
        
        this.currentViewedUser = this.nickname; 
        this.currentSelectedDate = LocalDate.now();

        setTitle("ToDoList - " + nickname);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(550, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);

        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createUserListPanel(), BorderLayout.WEST); 
        add(createTaskPanel(), BorderLayout.CENTER);
        add(createInputBar(), BorderLayout.SOUTH);
        
        loadTasksForUser(this.nickname); 

        setVisible(true);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(245, 242, 255));
        header.setBorder(new EmptyBorder(10, 15, 10, 15));

        JLabel titleLabel = new JLabel("👤 " + nickname);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        titleLabel.setForeground(new Color(70, 60, 120));

        JLabel dateLabel = new JLabel(currentSelectedDate.format(DateTimeFormatter.ofPattern("yyyy년 MM월 dd일 (E)")));
        dateLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));

        JButton calendarButton = new JButton("📅");
        calendarButton.putClientProperty("JButton.buttonType", "roundRect");
        calendarButton.setPreferredSize(new Dimension(38, 38));
        calendarButton.addActionListener(e -> {
            // 💡 수정: 현재 저장된 currentSelectedDate를 CalendarPopup에 전달
        	new CalendarPopup(this, selectedDate -> { 
        		
        		this.currentSelectedDate = selectedDate;
        		
        		SwingUtilities.invokeLater(() -> {
        			dateLabel.setText(selectedDate.format(DateTimeFormatter.ofPattern("yyyy년 MM월 dd일 (E)")));
                
        			// 날짜 변경 시 현재 보고 있는 사용자의 목록을 다시 요청
        			loadTasksForUser(this.currentViewedUser);
        		});
        	}, this.currentSelectedDate) // 💡 currentSelectedDate 인자 추가
              .setVisible(true);
        });


        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        rightPanel.setOpaque(false);
        rightPanel.add(dateLabel);
        rightPanel.add(calendarButton);

        header.add(titleLabel, BorderLayout.WEST);
        header.add(rightPanel, BorderLayout.EAST);
        return header;
    }

    private JPanel createUserListPanel() {
        userListPanel = new UserListPanel(selectedUser -> loadTasksForUser(selectedUser));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setPreferredSize(new Dimension(150, 0));
        wrapper.add(userListPanel, BorderLayout.CENTER);
        return wrapper;
    }

    private JScrollPane createTaskPanel() {
        taskListPanel = new JPanel();
        taskListPanel.setLayout(new BoxLayout(taskListPanel, BoxLayout.Y_AXIS)); 
        taskListPanel.setBackground(Color.WHITE);
        taskListPanel.setBorder(new EmptyBorder(5, 5, 5, 5)); 

        JScrollPane scrollPane = new JScrollPane(taskListPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        return scrollPane;
    }


    private JPanel createInputBar() {
        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.setBackground(new Color(248, 248, 255));
        inputPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        inputField = new JTextField();
        inputField.putClientProperty("JComponent.roundRect", true);
        inputField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        inputField.putClientProperty("JTextField.placeholderText", "할 일을 입력하세요...");

        addButton = new JButton("추가");
        addButton.putClientProperty("JButton.buttonType", "roundRect");
        addButton.setBackground(new Color(210, 200, 245));
        addButton.addActionListener(e -> addTask());

        connectionStatusLabel = new JLabel("● Connected");
        connectionStatusLabel.setForeground(Color.GREEN);

        JPanel rightBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        rightBottom.setOpaque(false);
        rightBottom.add(addButton);
        rightBottom.add(connectionStatusLabel);

        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(rightBottom, BorderLayout.EAST);
        return inputPanel;
    }

    private void loadTasksForUser(String user) {
        this.currentViewedUser = user; 
        
        // 💡 날짜 필터 추가: YYYYMMDD 형식으로 변환하여 전송
        String dateString = currentSelectedDate.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        // 서버로 전송: REQUEST_TASKS|user|YYYYMMDD
        client.sendMessage("REQUEST_TASKS|" + user + "|" + dateString);
    }

    private void addTask() {
        String text = inputField.getText().trim();
        if (!text.isEmpty()) {
            // 💡 날짜 추가: YYYYMMDD 형식으로 변환하여 전송
            String dateString = currentSelectedDate.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            
            // 포맷: ADD|nickname|text|YYYYMMDD (4개 인자)
            client.sendMessage("ADD|" + nickname + "|" + text + "|" + dateString);
            inputField.setText("");
        }
    }
    
    private void addTaskItem(String id, String text, boolean completed, String taskOwner) {
    	TaskItemPanel item = new TaskItemPanel(id, text, completed, null, taskOwner, this.nickname);

        item.setListener(new TaskItemPanel.OnTaskActionListener() {
            @Override
            public void onTaskToggled(String taskId, boolean isCompleted) {
                client.sendMessage("TOGGLE|" + nickname + "|" + taskId + "||" + isCompleted);
            }

            @Override
            public void onTaskEdited(String taskId, String newText) {
                client.sendMessage("EDIT|" + nickname + "|" + taskId + "|" + newText + "|");
            }

            @Override
            public void onTaskDelete(String taskId) {
                client.sendMessage("DELETE|" + nickname + "|" + taskId + "||");
                
                taskListPanel.remove(item);
                taskListPanel.revalidate();
                taskListPanel.repaint();
            }
        });

        taskListPanel.add(item);
        taskListPanel.revalidate();
        taskListPanel.repaint();
    }
    
    public void updateUserList(String[] users) {
        for (String user : users) {
            userListPanel.addUser(user); 
        }
    }


    // 📌 2) 서버에서 받은 할 일 추가 (ADD 또는 RECEIVE_TASKS 항목 처리)
    // 💡 수정: 5개 인자를 받고, 날짜를 기반으로 필터링
    public void addTaskItemFromServer(String id, String text, boolean completed, String taskUser, String taskDate) {
        
        String currentFormattedDate = currentSelectedDate.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        // 💡 필터링: (1) 할 일 소유자 일치 AND (2) 날짜 일치
        if (taskUser != null && taskUser.equals(this.currentViewedUser) && 
            taskDate != null && taskDate.equals(currentFormattedDate)) {
            
        	addTaskItem(id, text, completed, taskUser);
        }
    }


    public void removeTaskItem(String taskId) {
        for (Component comp : taskListPanel.getComponents()) {
            if (comp instanceof TaskItemPanel) {
                TaskItemPanel item = (TaskItemPanel) comp;
                if (item.getTaskId().equals(taskId)) {
                    taskListPanel.remove(item);
                    break;
                }
            }
        }
        taskListPanel.revalidate();
        taskListPanel.repaint();
    }

    public void editTaskItem(String taskId, String newText) {
        for (Component comp : taskListPanel.getComponents()) {
            if (comp instanceof TaskItemPanel) {
                TaskItemPanel item = (TaskItemPanel) comp;
                if (item.getTaskId().equals(taskId)) {
                    item.setTaskText(newText);
                    break;
                }
            }
        }
        taskListPanel.revalidate();
        taskListPanel.repaint();
    }

    public void toggleTaskItem(String taskId, boolean isCompleted) {
        for (Component comp : taskListPanel.getComponents()) {
            if (comp instanceof TaskItemPanel) {
                TaskItemPanel item = (TaskItemPanel) comp;
                if (item.getTaskId().equals(taskId)) {
                    item.setCompleted(isCompleted);
                    break;
                }
            }
        }
    }

    // 💡 추가: UI를 완전히 비우는 메서드 (날짜 또는 사용자 변경 시 호출)
    public void clearTaskList() {
        taskListPanel.removeAll();
        taskListPanel.revalidate();
        taskListPanel.repaint();
    }
    
    // 💡 추가: 현재 보고 있는 사용자 닉네임을 반환하는 Getter
    public String getCurrentViewedUser() {
        return currentViewedUser;
    }
}