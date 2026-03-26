package org.example.mail_server;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.mail_server.controller.LogController;
import org.example.mail_server.model.UserAddressList;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


import org.example.mail_server.model.Mail;
import org.example.mail_server.model.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.time.LocalDateTime;

public class HelloApplication extends Application {
    private static final int NUM_THREAD = 5;
    private static UserAddressList userAddressList;
    private static LogController logController;

    @Override
    public void start(Stage stage) throws IOException {

        initFxml(stage);

        operUserListFile();

        Thread serverThread = new Thread(this::handleNewClients);
        serverThread.start();

        Thread connectionChecker = new Thread(this::checkServerConnection);
        connectionChecker.start();
    }

    private void initFxml(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("log_view.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Server Log");
        stage.setScene(scene);
        stage.show();
        logController = fxmlLoader.getController();
    }

    private void operUserListFile(){
        try {
            FileReader inFile = new FileReader("src/main/java/org/example/mail_server/storage/userAddressList");
            BufferedReader reader = new BufferedReader(inFile);
            userAddressList = new UserAddressList();

            String line;
            while ((line = reader.readLine()) != null) {
                userAddressList.addUserAddress(line);
            }

            reader.close();
        } catch (FileNotFoundException e) {
            System.err.println("File not found: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Error during file lecture: " + e.getMessage());
        }
    }

    private void handleNewClients() {
        ExecutorService exec = Executors.newFixedThreadPool(NUM_THREAD);

        try {
            ServerSocket serverSocket = new ServerSocket(8189);
            List<portMemory> portMemoryList = new ArrayList<>();
            Object portListLock = new Object();

            while (true) {
                Socket clientSocket = serverSocket.accept();
                exec.execute(new ClientRunnable(clientSocket, userAddressList, logController, portMemoryList,  portListLock));
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    private void checkServerConnection() {
        try (ServerSocket serverSocket = new ServerSocket(1234)) {
            while (true) {
                try {
                    Socket client = serverSocket.accept();
                    client.close();
                } catch (IOException e) {
                    System.err.println("Errore gestione ping: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


}
