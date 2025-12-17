package com.example.ignite.model;

import javafx.beans.property.*;

public class MessageModel {
    private final IntegerProperty id;
    private final StringProperty serverIp;
    private final IntegerProperty port;
    private final StringProperty message;
    private final StringProperty clientIp;
    private final StringProperty createdAt;

    public MessageModel(int id, String serverIp, int port, String message, String clientIp, String createdAt) {
        this.id = new SimpleIntegerProperty(id);
        this.serverIp = new SimpleStringProperty(serverIp);
        this.port = new SimpleIntegerProperty(port);
        this.message = new SimpleStringProperty(message);
        this.clientIp = new SimpleStringProperty(clientIp);
        this.createdAt = new SimpleStringProperty(createdAt);
    }

    public IntegerProperty idProperty() { return id; }
    public StringProperty serverIpProperty() { return serverIp; }
    public IntegerProperty portProperty() { return port; }
    public StringProperty messageProperty() { return message; }
    public StringProperty clientIpProperty() { return clientIp; }
    public StringProperty createdAtProperty() { return createdAt; }
}