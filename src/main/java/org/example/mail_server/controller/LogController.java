package org.example.mail_server.controller;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.mail_server.model.Log;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LogController {
    @FXML
    private TableView<Log> logTableView;

    @FXML
    private TableColumn<Log, String> timestampColumn;

    @FXML
    private TableColumn<Log, String> typeColumn;

    @FXML
    private TableColumn<Log, String> messageColumn;

    private ObservableList<Log> logData;
    private DateTimeFormatter timeFormatter;

    @FXML
    public void initialize() {
        timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

        timestampColumn.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        messageColumn.setCellValueFactory(new PropertyValueFactory<>("message"));

        logData = FXCollections.observableArrayList();
        logTableView.setItems(logData);
    }

    public void addLog(String type, String message) {
        String timestamp = LocalDateTime.now().format(timeFormatter);
        Log entry = new Log(timestamp, type, message);

        Platform.runLater(() -> {
            logData.add(entry);

            logTableView.scrollTo(entry);
        });
    }

    public void logConnection(String clientInfo) {
        addLog("CONNECTION", "New client: " + clientInfo);
    }

    public void logDisconnection(String clientInfo) {
        addLog("DISCONNECTION", "Client disconnected: " + clientInfo);
    }

    public void logMailSent(String from) {
        addLog("MAIL", "Mail sent from: " + from);
    }

    public void logError(String errorMessage) {
        addLog("ERROR", errorMessage);
    }
}


