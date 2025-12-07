package client;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.font.TextAttribute;
import java.util.HashMap;
import java.util.Map;

public class TaskItemPanel extends JPanel {

    private String taskId;
    private String taskText;

    private JCheckBox checkBox;
    private JLabel taskLabel;
    private JButton editButton;
    private JButton deleteButton;
    private JTextField editField;

    private boolean isEditing = false;
    private OnTaskActionListener listener;
    
    private String taskOwner;
    private String currentUser;

    public TaskItemPanel(String taskId, String text, boolean completed, OnTaskActionListener listener, 
            String taskOwner, String currentUser) {
    		this.taskId = taskId;
    		this.taskText = text;
    		this.listener = listener;
 			this.taskOwner = taskOwner;     // 💡 소유자 저장
   			this.currentUser = currentUser; // 💡 현재 사용자 저장
    		initComponents(completed);
    }

    private void initComponents(boolean completed) {

        setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        setBorder(new EmptyBorder(4, 8, 4, 8));
        setBackground(Color.WHITE);

        boolean isOwner = currentUser.equals(taskOwner);
        
        // 🔹 체크박스
        checkBox = new JCheckBox();
        checkBox.setSelected(completed);
        checkBox.setEnabled(isOwner);
        checkBox.addActionListener(e -> {
            if(listener != null){
                listener.onTaskToggled(taskId, checkBox.isSelected());
            }
            updateTaskAppearance();
        });

        // 🔹 할 일 텍스트 라벨
        taskLabel = new JLabel(taskText);
        taskLabel.setFont(new Font("SansSerif", Font.BOLD, 14));

        // 🔹 수정 버튼
        editButton = new JButton("✏");
        styleButton(editButton, "edit");
        editButton.addActionListener(e -> {
            if (listener != null) {
                toggleEditMode();
            }
        });
        editButton.setVisible(isOwner);

        // 🔹 삭제 버튼
        deleteButton = new JButton("🗑");
        styleButton(deleteButton, "delete");
        deleteButton.addActionListener(e -> {
            if (listener != null) {
                listener.onTaskDelete(taskId); // 딱 삭제만
            }
        });
        deleteButton.setVisible(isOwner);

        // 🔹 UI 배치
        add(checkBox);
        add(Box.createHorizontalStrut(10));
        add(taskLabel);
        add(Box.createHorizontalGlue()); // 버튼은 오른쪽 정렬
        
        if (isOwner) {
        	add(editButton);
        	add(Box.createHorizontalStrut(5));
        	add(deleteButton);
        }

        updateTaskAppearance();
        addMouseHoverEffect();
    }

    /** 버튼 공통 스타일 적용 */
    private void styleButton(JButton btn, String type) {
        btn.putClientProperty("JButton.buttonType", "roundRect");
        btn.setPreferredSize(new Dimension(40, 28));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setForeground(Color.DARK_GRAY);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 13));

        // 🔹 타입별 색 지정
        if (type.equals("edit")) {
            btn.setBackground(new Color(210, 200, 245)); // 연보라
        } else if (type.equals("delete")) {
            btn.setBackground(new Color(245, 200, 200)); // 연핑크
        }

        // 🔹 Hover 효과
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (type.equals("edit")) {
                    btn.setBackground(new Color(180, 160, 230)); // 진보라
                } else if (type.equals("delete")) {
                    btn.setBackground(new Color(235, 150, 150)); // 진핑크
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (type.equals("edit")) {
                    btn.setBackground(new Color(210, 200, 245));
                } else if (type.equals("delete")) {
                    btn.setBackground(new Color(245, 200, 200));
                }
            }
        });
    }


    /** 수정 모드 전환 (라벨 → 입력필드) */
    private void toggleEditMode() {
        if (isEditing) return;
        isEditing = true;

        // 🔹 기존 라벨 위치 기억
        int labelIndex = -1;
        for (int i = 0; i < getComponentCount(); i++) {
            if (getComponent(i) == taskLabel) {
                labelIndex = i;
                break;
            }
        }

        remove(taskLabel); // 라벨 제거

        editField = new JTextField(taskText);
        editField.setFont(new Font("SansSerif", Font.PLAIN, 14));

        // 🔹 기존 라벨 위치에 텍스트필드 넣기
        add(editField, labelIndex);

        revalidate();
        repaint();
        editField.requestFocus();

        editField.addActionListener(e -> applyEdit());
        editField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                applyEdit();
            }
        });
    }

    private void applyEdit() {
        if (!isEditing) return;

        String newText = editField.getText().trim();

        if (!newText.isEmpty() && listener != null) {
            listener.onTaskEdited(taskId, newText); // 서버로 수정 전송
            taskText = newText;
        }

        int editIndex = -1;
        for (int i = 0; i < getComponentCount(); i++) {
            if (getComponent(i) == editField) {
                editIndex = i;
                break;
            }
        }

        remove(editField);
        taskLabel.setText(taskText);

        // 🔹 수정된 라벨을 원래 위치에 복귀
        add(taskLabel, editIndex);

        isEditing = false;
        revalidate();
        repaint();
    }


    /** 체크 시 취소선 스타일 적용 */
    private void updateTaskAppearance() {
        Font baseFont = new Font("SansSerif", Font.BOLD, 14);

        if (checkBox.isSelected()) {
            Map<TextAttribute, Object> attrs = new HashMap<>(baseFont.getAttributes());
            attrs.put(TextAttribute.STRIKETHROUGH, TextAttribute.STRIKETHROUGH_ON);
            taskLabel.setFont(baseFont.deriveFont(attrs));  // 취소선 폰트 적용
            taskLabel.setForeground(Color.GRAY);
        } else {
            taskLabel.setFont(baseFont);   // 원래 폰트 복구
            taskLabel.setForeground(Color.BLACK);
        }
    }



    /** 마우스 hover 효과 */
    private void addMouseHoverEffect() {
        Color hoverColor = new Color(245, 245, 255);
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { setBackground(hoverColor); }
            @Override public void mouseExited(MouseEvent e) { setBackground(Color.WHITE); }
        });
    }

    // ===== MainFrame에서 사용하는 메서드 =====

    public String getTaskId() {
        return taskId;
    }

    public void setTaskText(String newText) {
        this.taskText = newText;
        taskLabel.setText(newText);
    }

    public void setCompleted(boolean completed) {
        checkBox.setSelected(completed);
        updateTaskAppearance();
    }

    public void setListener(OnTaskActionListener listener) {
        this.listener = listener;
    }

    // ===== 이벤트 리스너 인터페이스 =====
    public interface OnTaskActionListener {
        void onTaskToggled(String taskId, boolean completed);
        void onTaskEdited(String taskId, String newText);
        void onTaskDelete(String taskId);
    }
}
