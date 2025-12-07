package server;

import java.io.*;
import java.net.*;
import java.util.*;

public class ClientHandler extends Thread {

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private String nickname;

    public ClientHandler(Socket socket) {
        this.socket = socket;

        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);
        } catch (IOException e) {
            System.out.println("❌ 클라이언트 스트림 생성 오류");
        }
    }

    @Override
    public void run() {
        try {
            nickname = in.readLine();  // 최초 닉네임 받기
            System.out.println("👤 [" + nickname + "] 님이 접속했습니다.");
            Server.updateUserList();

            String msg;
            while ((msg = in.readLine()) != null) {
                
                // 🟢 1️⃣ REQUEST_TASKS 메시지는 날짜 필터를 포함하여 별도로 처리하고 응답
                if (msg.startsWith("REQUEST_TASKS|")) {
                    String[] parts = msg.split("\\|");
                    
                    // 요청 메시지 형식: REQUEST_TASKS|요청받은_사용자|날짜
                    String requestedUser = parts.length > 1 ? parts[1] : "";
                    String dateFilter = parts.length > 2 ? parts[2] : ""; // 💡 날짜 필터 파싱 추가

                    // 💡 Server.java의 handleTaskRequest(requestedUser, dateFilter, out) 호출
                    Server.handleTaskRequest(requestedUser, dateFilter, this.out);
                    
                    continue; // REQUEST_TASKS는 브로드캐스트하지 않고 다음 메시지를 기다림
                }

                // 🟣 2️⃣ 나머지 메시지(ADD, EDIT, DELETE, TOGGLE 등)는 기존처럼 broadcast 처리
                Server.broadcast(msg);
            }

        } catch (IOException e) {
            System.out.println("❌ 연결 끊김: " + nickname);
        } finally {
            System.out.println("👋 [" + nickname + "] 님이 퇴장했습니다.");
            Server.removeClient(this);
            try { socket.close(); } catch (IOException e) {}
        }
    }

    /** 클라이언트에 메시지 보내기 */
    public void sendMessage(String msg) {
        out.println(msg);
    }

    public String getNickname() {
        return nickname;
    }
}