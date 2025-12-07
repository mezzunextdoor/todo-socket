package server;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.stream.Collectors;

public class Server {

    private static final int PORT = 9190;
    
    // 현재 접속한 클라이언트 리스트 (브로드캐스트용)
    static List<ClientHandler> clientList = Collections.synchronizedList(new ArrayList<>());
    
    // 🔹 사용자별 할 일 목록 저장 (taskId,text,completed,date 형태로 저장)
    static Map<String, List<String>> taskData =
            Collections.synchronizedMap(new HashMap<>());


    public static void main(String[] args) {
        System.out.println("🖥 ToDoList 서버 시작 (PORT: " + PORT + ")");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket socket = serverSocket.accept();

                System.out.println("✨ 새 클라이언트 접속: " + socket.getInetAddress());

                ClientHandler handler = new ClientHandler(socket);
                clientList.add(handler);
                handler.start(); // 클라이언트마다 Thread로 관리
            }
        } catch (IOException e) {
            System.out.println("💥 서버 오류: " + e.getMessage());
        }
    }
    
    public static void broadcast(String message) {
        String[] parts = message.split("\\|");
        String type = parts[0];
        String user = parts.length > 1 ? parts[1] : "";
        
        // ADD 메시지 전송 시에는 parts[2]=text, parts[3]=date로 사용됩니다.
        String taskId = parts.length > 2 ? parts[2] : "";
        String text = parts.length > 3 ? parts[3] : "";
        String state = parts.length > 4 ? parts[4] : "";
        String date = parts.length > 5 ? parts[5] : "";
        
        String broadcastMessage = message; 

        switch (type) {
            case "ADD" : 
                // 클라이언트로부터 ADD|user|text|date 형식으로 받음
                if (parts.length >= 4) {
                    String taskText = parts[2];
                    String taskDate = parts[3]; 
                    
                    String newTaskId = "T" + System.currentTimeMillis(); 
                    // 💡 taskData 저장 포맷: taskId,text,completed,date
                    String taskEntry = newTaskId + "," + taskText + "," + "false" + "," + taskDate; 
                    
                    taskData.computeIfAbsent(user, k -> Collections.synchronizedList(new ArrayList<>())).add(taskEntry);
                    
                    // 💡 브로드캐스트 메시지 포맷 통일: ADD|user|taskId|text|state|date (6개 인자)
                    broadcastMessage = "ADD|" + user + "|" + newTaskId + "|" + taskText + "|" + "false" + "|" + taskDate; 
                    System.out.println("➕ [" + user + "] 할 일을 추가했습니다 : " + taskText + " (" + taskDate + ")");
                }
                break;
                
            case "EDIT" : 
                // 💡 서버 측 검증: 요청 유저가 소유자인지 확인
                if (isTaskOwner(user, taskId)) {
                    System.out.println("✏ [" + user + "] 할 일을 수정했습니다 : " + text);
                    updateTaskData(user, taskId, text, null, null);
                } else {
                    System.out.println("🚨 [권한 오류] [" + user + "]가 타인의 할 일(ID:" + taskId + ") 수정을 시도했습니다.");
                    return; // 🚨 무시
                }
                break;

            case "DELETE" : 
                // 💡 서버 측 검증: 요청 유저가 소유자인지 확인
                if (isTaskOwner(user, taskId)) {
                    System.out.println("🗑 [" + user + "] 할 일을 삭제했습니다 : " + taskId);
                    List<String> tasksToDelete = taskData.get(user);
                    if (tasksToDelete != null) {
                        tasksToDelete.removeIf(taskEntry -> taskEntry.startsWith(taskId + ","));
                    }
                } else {
                    System.out.println("🚨 [권한 오류] [" + user + "]가 타인의 할 일(ID:" + taskId + ") 삭제를 시도했습니다.");
                    return; // 🚨 무시
                }
                break;

            case "TOGGLE" : {
            	String newState = parts[4];
                // 💡 TOGGLE도 소유자만 가능하도록 처리
                if (isTaskOwner(user, taskId)) { 
                    // ... (기존 TOGGLE 로직 유지)
                    updateTaskData(user, taskId, null, newState.toLowerCase(), null);
                } else {
                    System.out.println("🚨 [권한 오류] [" + user + "]가 타인의 할 일(ID:" + taskId + ") 상태 변경을 시도했습니다.");
                    return; // 🚨 무시
                }
                break;
            }
            
            case "USERLIST" : {
                String users = message.substring(9); 
                System.out.println("👥 현재 접속자: " + users);
                break;
            }
           
            default : 
                System.out.println("[📩 메시지] " + message);
        }

        // 🔄 ADD, EDIT, DELETE, TOGGLE, USERLIST 메시지만 클라이언트들에게 브로드캐스트
        if (type.equals("ADD") || type.equals("EDIT") || type.equals("DELETE") || type.equals("TOGGLE") || type.equals("USERLIST")) {
            synchronized (clientList) {
                for (ClientHandler client : clientList) {
                    client.sendMessage(broadcastMessage); 
                }
            }
        }
    }


    /**
     * 📌 taskData에서 특정 할 일 항목을 찾아 텍스트나 상태를 안전하게 갱신합니다.
     */
    private static void updateTaskData(String user, String taskId, String newText, String newState, String newDate) {
        List<String> tasks = taskData.get(user);
        if (tasks == null) return;

        synchronized (tasks) {
            for (int i = 0; i < tasks.size(); i++) {
                String taskEntry = tasks.get(i); 
                
                if (taskEntry.startsWith(taskId + ",")) {
                    
                    String[] parts = taskEntry.split(",", 4); // 4개 필드 (ID, TEXT, STATE, DATE)
                    if (parts.length < 4) continue; 

                    String currentText = parts[1];
                    String currentState = parts[2];
                    String currentDate = parts[3]; 
                    
                    // 갱신할 값 결정 (null이면 기존 값 유지)
                    String textToSave = newText != null ? newText : currentText;
                    String stateToSave = newState != null ? newState : currentState;
                    String dateToSave = newDate != null ? newDate : currentDate;
                    
                    // 새 항목으로 대체: ID, Text, State, Date
                    tasks.set(i, taskId + "," + textToSave + "," + stateToSave + "," + dateToSave);
                    return;
                }
            }
        }
    }

    /**
     * 🧹 클라이언트 연결 해제 시 리스트 제거
     */
    public static void removeClient(ClientHandler client) {
        clientList.remove(client);
        updateUserList();
    }

    /**
     * 👤 전체 사용자 목록을 모든 클라이언트에게 전송
     */
    public static void updateUserList() {
        StringBuilder sb = new StringBuilder("USERLIST|");

        synchronized (clientList) {
            for (ClientHandler client : clientList) {
                sb.append(client.getNickname()).append(",");
            }
        }

        if (sb.charAt(sb.length() - 1) == ',') {
            sb.deleteCharAt(sb.length() - 1); 
        }

        broadcast(sb.toString());
    }
    
    /**
     * 📖 특정 사용자의 할 일 목록을 요청한 클라이언트에게만 전송
     * @param requestedUser 요청받은 할 일 목록의 주인 닉네임
     * @param dateFilter 날짜 필터 (YYYYMMDD)
     * @param out 요청한 클라이언트의 PrintWriter
     */
    public static void handleTaskRequest(String requestedUser, String dateFilter, PrintWriter out) {
        List<String> tasks = taskData.getOrDefault(requestedUser, Collections.emptyList());

        // 💡 날짜 필터링 로직: 요청된 날짜와 일치하는 항목만 필터링
        List<String> filteredTasks = tasks.stream()
            .filter(taskEntry -> {
                String[] parts = taskEntry.split(",", 4);
                if (parts.length < 4) return false; 
                
                String taskDate = parts[3];
                // 날짜 필터가 없거나, 날짜가 일치하는 경우 포함
                return dateFilter.isEmpty() || taskDate.equals(dateFilter); 
            })
            .collect(Collectors.toList());

        // 응답 메시지 포맷: RECEIVE_TASKS|taskId,text,completed,date|...
        StringBuilder response = new StringBuilder("RECEIVE_TASKS");
        for (String taskEntry : filteredTasks) {
            response.append("|").append(taskEntry); 
        }
        
        out.println(response.toString()); 
       
    }
    /**
     * 📌 해당 사용자가 특정 Task ID를 소유하고 있는지 확인
     */
    private static boolean isTaskOwner(String user, String taskId) {
        List<String> tasks = taskData.get(user);
        if (tasks == null) return false;

        // 해당 사용자의 목록에서 taskId로 시작하는 항목이 있는지 확인
        return tasks.stream().anyMatch(taskEntry -> taskEntry.startsWith(taskId + ","));
    }
}