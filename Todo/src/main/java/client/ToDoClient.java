package client;

import java.io.*;
import java.net.*;
import javax.swing.*;
import java.util.*;

public class ToDoClient {

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    private String nickname;
    private MainFrame mainFrame;

    private final String SERVER_IP = "127.0.0.1";
    private final int SERVER_PORT = 9190;

    public ToDoClient(String nickname) {
        this.nickname = nickname;
        connectToServer();
    }

    private void connectToServer() {
        try {
            socket = new Socket(SERVER_IP, SERVER_PORT);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);

            // 최초 닉네임 서버로 전송
            out.println(nickname);

            // 🔹 MainFrame은 반드시 EDT에서 생성해야 함
            SwingUtilities.invokeLater(() -> {
                mainFrame = new MainFrame(this);
            });

            // 🔹 메시지 수신 스레드 시작
            new Thread(this::listenMessages).start();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "서버 연결 실패!", "오류", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * 📩 서버로부터 메시지를 계속 수신하는 메서드
     */
    private void listenMessages() {
        try {
            String msg;
            while ((msg = in.readLine()) != null) {
                processMessage(msg);
            }
        } catch (IOException e) {
            System.out.println("⚠ 서버 연결 끊김");
        }
    }

    /**
     * 📌 문자열 프로토콜 기반 메시지 처리
     */
    private void processMessage(String msg) {
        String[] parts = msg.split("\\|");

        String type = parts[0];
        String user = parts.length > 1 ? parts[1] : "";
        // 💡 ADD 메시지(6개 인자)와 RECEIVE_TASKS 응답 처리에 맞게 인덱스 파싱
        String taskId = parts.length > 2 ? parts[2] : "";
        String text = parts.length > 3 ? parts[3] : "";
        String state = parts.length > 4 ? parts[4] : ""; 
        String date = parts.length > 5 ? parts[5] : "";

        switch (type) {

	        case "USERLIST": {
	            String[] users = parts[1].split(",");
	            SwingUtilities.invokeLater(() -> mainFrame.updateUserList(users));
	            System.out.println("✅ 서버 접속 성공! 현재 접속자 목록을 받았습니다.");
	            System.out.println("👥 현재 접속자: " + String.join(", ", users));
	            break;
	        }


	        case "ADD" : 
                // ADD|user|ID|text|state|date 형식 (6 parts)
                if (parts.length >= 6) {
                    String taskOwner = user; 
                    String id = taskId; 
                    String taskText = text;
                    boolean completed = Boolean.parseBoolean(state);
                    String taskDate = date; 
                    
                    // 💡 UI 갱신 호출 (MainFrame에서 날짜 필터링 수행)
                    SwingUtilities.invokeLater(() -> mainFrame.addTaskItemFromServer(id, taskText, completed, taskOwner, taskDate));
                }
                System.out.println("➕ [" + user + "] 할 일을 추가했습니다 : " + text + " (" + date + ")"); 
                break;


            case "EDIT" : 
                // 💡 UI 갱신 호출 추가
                System.out.println("✏ [" + user + "] 할 일을 수정했습니다 : " + text);
                SwingUtilities.invokeLater(() -> mainFrame.editTaskItem(taskId, text));
                break;

            case "DELETE" : 
                // 💡 UI 갱신 호출 추가
                System.out.println("🗑 [" + user + "] 할 일을 삭제했습니다 : " + taskId);
                SwingUtilities.invokeLater(() -> mainFrame.removeTaskItem(taskId));
                break;

            case "TOGGLE" : {
                // 💡 UI 갱신 호출 추가
                boolean isCompleted = "true".equalsIgnoreCase(state);
                
                if (isCompleted) {
                    System.out.println("✔ [" + user + "] 완료 처리했습니다 : " + taskId);
                } else {
                    System.out.println("↩ [" + user + "] 완료를 취소했습니다 : " + taskId);
                }
                SwingUtilities.invokeLater(() -> mainFrame.toggleTaskItem(taskId, isCompleted));
                break;
            }
            case "RECEIVE_TASKS" : {
                // RECEIVE_TASKS|ID,text,state,date|ID,text,state,date|...
                SwingUtilities.invokeLater(() -> {
                    // 💡 날짜가 변경되었으므로 목록을 비워야 합니다.
                    mainFrame.clearTaskList(); 
                    
                    for (int i = 1; i < parts.length; i++) {
                        String taskString = parts[i]; 
                        if (taskString == null || taskString.isEmpty()) continue; 
                        
                        String[] taskFields = taskString.split(",", 4); 
                        
                        // 💡 4개 필드(ID, TEXT, STATE, DATE)를 모두 받았는지 확인
                        if (taskFields.length == 4) { 
                            String id = taskFields[0];
                            String taskText = taskFields[1];
                            boolean completed = Boolean.parseBoolean(taskFields[2]);
                            String taskDate = taskFields[3]; 
                            
                            String taskOwner = mainFrame.getCurrentViewedUser(); 
                            
                            // 💡 MainFrame에 날짜 정보를 전달
                            mainFrame.addTaskItemFromServer(id, taskText, completed, taskOwner, taskDate);
                        } else {
                            System.out.println("❌ Task 파싱 오류: " + taskString);
                        }
                    }
                    System.out.println("✅ 할 일 목록을 서버로부터 수신했습니다.");
                });
                break;
            
            }
        }

            
    }


    /**
     * 📤 서버로 메시지 전송
     */
    public void sendMessage(String msg) {
        out.println(msg);
    }

    public String getNickname() {
        return nickname;
    }
}