package com.example.ignite.service;

import javafx.application.Platform;
import java.io.*;
import java.net.*;
import java.sql.*;
import java.util.function.Consumer;

public class SocketServerService extends Thread {
    private int port;
    private ServerSocket serverSocket;
    private volatile boolean running = true;
    private Consumer<String> onMessageReceived; //For UI update callback

    public SocketServerService(int port, Consumer<String> callback) {
        this.port = port;
        this.onMessageReceived = callback;
    }

    @Override
    public void run() {
        try {
            serverSocket = new ServerSocket(port);
            System.out.println("Server started on port: " + port);

            while (running) {
                try (Socket clientSocket = serverSocket.accept();
                     BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()))) {

                    String message = in.readLine();
                    String clientIp = clientSocket.getInetAddress().getHostAddress();

                    if (message != null) {
                        // Save in database
                        saveToDatabase(message, clientIp);

                        // 2. Callback for sending to UI (will send on Main Thread)"
                        Platform.runLater(() -> onMessageReceived.accept("From: " + clientIp + " -> " + message));
                    }
                } catch (IOException e) {
                    if (running) System.out.println("Connection closed.");
                }
            }
        } catch (IOException e) {
            if (running) e.printStackTrace();
        }
    }

    private void saveToDatabase(String msg, String cIp) {
        String sql = "INSERT INTO messages (server_ip, port, message, client_ip) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "Local Server");
            pstmt.setInt(2, this.port);
            pstmt.setString(3, msg);
            pstmt.setString(4, cIp);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void stopServer() {
        running = false;
        try {
            if (serverSocket != null) serverSocket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}