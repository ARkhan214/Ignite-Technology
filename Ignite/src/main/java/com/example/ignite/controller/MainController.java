package com.example.ignite.controller;

import com.example.ignite.model.MessageModel;
import com.example.ignite.service.DatabaseService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.*;

public class MainController {

    @FXML private VBox viewServerControl, viewDatabase;
    @FXML private TextField dbHost, dbPort, dbName, dbUser, dbPass;
    @FXML private Label lblDbStatus;
    @FXML private TextField etServerIp, etServerPort;
    @FXML private TextArea serverLogs;
    @FXML private Button btnToggleServer;

    @FXML private TableView<MessageModel> tableView;
    @FXML private TableColumn<MessageModel, Number> colId, colPort;
    @FXML private TableColumn<MessageModel, String> colServerIp, colClientIp, colMessage, colTime;

    private boolean isServerRunning = false;
    private ServerSocket serverSocket;
    private Thread serverThread;
    private final ObservableList<MessageModel> messageList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(d -> d.getValue().idProperty());
        colServerIp.setCellValueFactory(d -> d.getValue().serverIpProperty());
        colPort.setCellValueFactory(d -> d.getValue().portProperty());
        colClientIp.setCellValueFactory(d -> d.getValue().clientIpProperty());
        colMessage.setCellValueFactory(d -> d.getValue().messageProperty());
        colTime.setCellValueFactory(d -> d.getValue().createdAtProperty());

        showServerView();
    }

    @FXML private void showServerView() {
        viewServerControl.setVisible(true);
        viewServerControl.setManaged(true);
        viewDatabase.setVisible(false);
        viewDatabase.setManaged(false);
    }

    @FXML private void showDatabaseView() {
        viewDatabase.setVisible(true);
        viewDatabase.setManaged(true);
        viewServerControl.setVisible(false);
        viewServerControl.setManaged(false);
    }

    @FXML
    private void handleDbConnect() {
        DatabaseService.setCredentials(dbHost.getText(), dbPort.getText(), dbName.getText(), dbUser.getText(), dbPass.getText());
        if (DatabaseService.testConnection()) {
            lblDbStatus.setText("Status: Database Connected!");
            lblDbStatus.setStyle("-fx-text-fill: #2E7D32; -fx-font-weight: bold;");
            loadDataFromDatabase();
        } else {
            lblDbStatus.setText("Status: Connection Failed!");
            lblDbStatus.setStyle("-fx-text-fill: #F44336; -fx-font-weight: bold;");
        }
    }

    @FXML
    private void handleDbDisconnect() {
        DatabaseService.disconnect();
        messageList.clear();
        lblDbStatus.setText("Status: Database Disconnected");
        lblDbStatus.setStyle("-fx-text-fill: #757575; -fx-font-weight: bold;");
        serverLogs.appendText("[SYSTEM] Database disconnected manually.\n");
    }

    @FXML
    private void handleServerToggle() {
        if (!isServerRunning) startServer();
        else stopServer();
    }

    private void startServer() {
        try {
            int port = Integer.parseInt(etServerPort.getText());
            serverSocket = new ServerSocket(port);
            isServerRunning = true;
            btnToggleServer.setText("STOP SERVER");
            btnToggleServer.setStyle("-fx-background-color: #F44336; -fx-text-fill: white; -fx-font-weight: bold;");
            serverLogs.appendText("[INFO] Server is LIVE on port " + port + "\n");

            serverThread = new Thread(() -> {
                while (isServerRunning) {
                    try {
                        Socket clientSocket = serverSocket.accept();
                        handleClient(clientSocket);
                    } catch (IOException e) {
                        if (isServerRunning) Platform.runLater(() -> serverLogs.appendText("[SERVER ERROR] " + e.getMessage() + "\n"));
                    }
                }
            });
            serverThread.setDaemon(true);
            serverThread.start();
        } catch (Exception e) {
            serverLogs.appendText("[ERROR] Invalid Port or Server Error: " + e.getMessage() + "\n");
        }
    }

    private void handleClient(Socket socket) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            String receivedData = in.readLine();
            String clientIp = socket.getInetAddress().getHostAddress();
            if (receivedData != null) {
                Platform.runLater(() -> {
                    serverLogs.appendText("[RECEIVED] From " + clientIp + ": " + receivedData + "\n");
                    saveMessageToDb(clientIp, receivedData);
                });
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void saveMessageToDb(String clientIp, String msg) {
        String sql = "INSERT INTO messages (server_ip, port, message, client_ip) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, etServerIp.getText());
            pstmt.setInt(2, Integer.parseInt(etServerPort.getText()));
            pstmt.setString(3, msg);
            pstmt.setString(4, clientIp);
            pstmt.executeUpdate();
            loadDataFromDatabase();
        } catch (SQLException e) {
            Platform.runLater(() -> serverLogs.appendText("[DB ERROR] Could not save data. Is DB connected?\n"));
        }
    }

    private void stopServer() {
        isServerRunning = false;
        try {
            if (serverSocket != null) serverSocket.close();
            btnToggleServer.setText("START SERVER");
            btnToggleServer.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;");
            serverLogs.appendText("[INFO] Server stopped.\n");
        } catch (IOException e) { e.printStackTrace(); }
    }

    @FXML
    private void loadDataFromDatabase() {
        messageList.clear();
        String query = "SELECT * FROM messages ORDER BY id DESC";
        try (Connection conn = DatabaseService.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                messageList.add(new MessageModel(rs.getInt("id"), rs.getString("server_ip"),
                        rs.getInt("port"), rs.getString("message"), rs.getString("client_ip"), rs.getString("created_at")));
            }
            tableView.setItems(messageList);
        } catch (SQLException e) {
            Platform.runLater(() -> serverLogs.appendText("[DB LOAD ERROR] Check connection settings.\n"));
        }
    }
}