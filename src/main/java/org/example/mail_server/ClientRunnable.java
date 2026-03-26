package org.example.mail_server;

import com.google.gson.Gson;
import org.example.mail_server.controller.LogController;
import org.example.mail_server.model.Mail;
import org.example.mail_server.model.User;
import org.example.mail_server.model.UserAddressList;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class ClientRunnable implements Runnable{
    private Socket clientSocket;
    private DataInputStream in;
    private DataOutputStream out;
    private UserAddressList userAddressList;
    private LogController logController;
    //aggiungo lista di login e porte rispettive
    private List<portMemory>  portMemoryList;
    private Object portListLock; // Lock condiviso


    public ClientRunnable(Socket clientSocket, UserAddressList userAddressList, LogController logController, List<portMemory> portMemoryList,Object portListLock) {
        this.clientSocket = clientSocket;
        this.userAddressList = userAddressList;
        this.logController = logController;
        this.portMemoryList = portMemoryList;
        this.portListLock = portListLock;
    }

    @Override
    public void run() {
        try {
            in = new DataInputStream(clientSocket.getInputStream());
            out = new DataOutputStream(clientSocket.getOutputStream());

            String request = in.readUTF();
            processRequest(request);

        }catch (UnknownHostException e) {
            System.err.println("Host not found: " + e.getMessage());
        } catch (ConnectException e) {
            System.err.println("Impossible connection to client");
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void processRequest(String request) throws IOException {
        String[] parts = request.split(":", 2);
        String command = parts[0];

        switch (command) {
            case "LOGIN":
                handleLogin(parts[1]);
                break;
            case "SEND":
                handleSendEmail(parts[1]);
                break;
            case "LOGOUT":
                handleLogOut(parts[1]);
                break;
            default:
                out.writeUTF("ERROR:Not existing command");
                logController.logError("Not existing command");
        }
    }

    public void handleLogin(String addressAndPort) throws IOException {
        String[] parts = addressAndPort.split(":", 2);
        String address = parts[0];
        String port = parts[1];

        synchronized (portListLock) {
            portMemoryList.add(new portMemory(address, Integer.parseInt(port)));
        }

        if(userAddressList.containsUserAddress(address)){
            String filePath = FileCommunication.getUserFilePath(address);

            String fileContent = new String(Files.readAllBytes(Paths.get(filePath)), StandardCharsets.UTF_8);

            out.writeUTF(fileContent);
            logController.logConnection(address);


        }else{
            out.writeUTF("ERROR:Email address doesn't exist!");
            logController.logError("Email address doesn't exist!");

        }
    }

    public void handleSendEmail(String mailJson) throws IOException {

        Mail mail = FileCommunication.jsonToMail(mailJson);
        List<String> notPresentAddresses = userAddressList.notPresentUserAddress(mail.getAddressee());

        if(!notPresentAddresses.isEmpty()){
            out.writeUTF(String.join(",", notPresentAddresses));
            logController.logError("Wrong email addresses");
        }else{
            //mando mail a destinatari
            successfulMail(mailJson, mail.getAddressee());
            out.writeUTF("");
            logController.logMailSent(mail.getWriterAddress());
        }

        //devo ricordarmi di aggiungere la mail nell'inbox del ricevitore a prescindere che sia connesso o meno
    }

    public void handleLogOut(String userString){

            String userAddress = FileCommunication.extractJsonString(userString, "address");

            logController.logDisconnection(userAddress);
            synchronized (portListLock) {
                portMemoryList.remove(getPortMemoryByAddress(portMemoryList, userAddress));
            }
            System.out.println(userAddress);
            System.out.println(userString);

            try {
                FileCommunication.updateInboxFile(userString);
            } catch (IOException e) {
                System.err.println("Errore salvataggio inbox per: " + userAddress );
                e.printStackTrace();
                logController.logError("Server problem: update Inbox didn't work! Mail inbox has not been saved in the file");
            }

    }

    private void successfulMail(String mailJson, List<String> addresses) throws IOException {

            for(String address : addresses){
                Integer port;
                synchronized (portListLock) {
                   port = getPortByAddress(portMemoryList, address);
                }


                try {
                    FileCommunication.addMailToFile(address, mailJson);

                    if(port == null) {
                        System.out.println("port is null");
                        return;
                    }
                    try{
                        String nomeHost = InetAddress.getLocalHost().getHostName();
                        Socket s = new Socket(nomeHost, port);

                        try {
                            DataOutputStream out = new DataOutputStream(s.getOutputStream());
                            //DataInputStream in = new DataInputStream(s.getInputStream());

                            User user = FileCommunication.jsonToUser(address);
                            Mail mailWithId = user.getInbox().get(0);
                            out.writeUTF(FileCommunication.mailToJson(mailWithId));
                            out.flush();

                        } finally {
                            s.close();
                        }
                    }catch (UnknownHostException e) {
                        System.err.println("Host not found: " + e.getMessage());
                    } catch (ConnectException e) {
                        System.err.println("Impossible connection to client");
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                } catch (IOException e) {
                    System.err.println("Error send mail!");
                    e.printStackTrace();
                    logController.logError("Server problem: new mail has not been saved in the file");
                }



            }


    }

    public static portMemory getPortMemoryByAddress(List<portMemory> list, String address) {
        for (portMemory pm : list) {
            if (pm.correctPort(address)) {
                return pm; // ritorna la porta trovata
            }
        }
        return null; // se non c'è nessun match
    }

    public static Integer getPortByAddress(List<portMemory> list, String address) {
        for (portMemory pm : list) {
            if (pm.correctPort(address)) {
                return pm.getPort(); // ritorna la porta trovata
            }
        }
        return null; // se non c'è nessun match
    }

}
