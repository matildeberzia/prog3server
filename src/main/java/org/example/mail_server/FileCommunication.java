package org.example.mail_server;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.concurrent.locks.ReentrantReadWriteLock;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.example.mail_server.model.Mail;
import org.example.mail_server.model.User;

public class FileCommunication {
    private static final String DATA_DIR = "src/main/java/org/example/mail_server/storage/";

    public static String getUserFilePath(String userAddress) {
        return DATA_DIR + addressToFileName(userAddress);
    }

    static String addressToFileName(String address) {
        String encoded = URLEncoder.encode(address, StandardCharsets.UTF_8);
        encoded = encoded.replace(".", "_DOT_");
        return encoded + ".txt";
    }

    private static String fileNameToAddress(String fileName) {
        String encoded = fileName.replace(".txt", "");
        encoded = encoded.replace("_DOT_", ".");
        return URLDecoder.decode(encoded, StandardCharsets.UTF_8);
    }

    public static String mailToJson(Mail mail) {
        StringBuilder json = new StringBuilder();
        json.append("{");

        json.append("\"id\": ").append(mail.getId()).append(", ");

        // writerAddress
        json.append("\"writerAddress\": \"").append(escapeJson(mail.getWriterAddress())).append("\", ");

        // addressee (lista)
        json.append("\"addressee\": [");
        for (int i = 0; i < mail.getAddressee().size(); i++) {
            if (i > 0) json.append(", ");
            json.append("\"").append(escapeJson(mail.getAddressee().get(i))).append("\"");
        }
        json.append("], ");

        // title
        json.append("\"title\": \"").append(escapeJson(mail.getTitle())).append("\", ");

        // description
        json.append("\"description\": \"").append(escapeJson(mail.getDescription())).append("\", ");

        // dateTime
        json.append("\"dateTime\": \"").append(mail.getDateTime()).append("\", ");

        // viewed
        json.append("\"viewed\": ").append(mail.isViewed());

        json.append("}");
        return json.toString();
    }

    public static String userToJson(User user) {
        StringBuilder json = new StringBuilder();
        json.append("{");

        // address
        json.append("\"address\": \"").append(escapeJson(user.getAddress())).append("\", ");

        // inbox (array di mail)
        json.append("\"inbox\": [");
        for (int i = 0; i < user.getInbox().size(); i++) {
            if (i > 0) json.append(", ");
            json.append(mailToJson(user.getInbox().get(i)));
        }
        json.append("]");

        json.append("}");
        return json.toString();
    }

    private static String escapeJson(String str) {
        if (str == null) return "";
        return str
                .replace("\\", "\\\\")  // backslash (DEVE essere il primo!)
                .replace("\"", "\\\"")  // virgolette doppie
                .replace("\n", "\\n")   // newline
                .replace("\r", "\\r")   // carriage return
                .replace("\t", "\\t")   // tab
                .replace("\b", "\\b")   // backspace
                .replace("\f", "\\f");  // form feed
    }

    public static void updateInboxFile(User user) throws IOException {
        String filePath = getUserFilePath(user.getAddress());

        String jsonContent = userToJson(user);

        ReentrantReadWriteLock lock = UserFileLockManager.getLockForUser(user.getAddress());
        lock.writeLock().lock();
        try {
            FileWriter writer = new FileWriter(filePath);
            writer.write(jsonContent);
            writer.close();
        } finally {
            lock.writeLock().unlock();
        }
    }

    public static void updateInboxFile(String userJson) throws IOException {
        String userAddress = extractJsonString(userJson, "address");
        String filePath = getUserFilePath(userAddress);

        ReentrantReadWriteLock lock = UserFileLockManager.getLockForUser(userAddress);
        lock.writeLock().lock();
        try {
            FileWriter writer = new FileWriter(filePath);
            writer.write(userJson);
            writer.close();
        } finally {
            lock.writeLock().unlock();
        }
    }


    public static void addMailToFile(String userAddress, Mail mail) throws IOException {
        String filePath = getUserFilePath(userAddress);
        File file = new File(filePath);

        // Leggi il contenuto esistente
        String content = new String(Files.readAllBytes(Paths.get(filePath)), StandardCharsets.UTF_8);

        // Trova il punto dove inizia l'array inbox: "inbox": [
        int inboxStart = content.indexOf("\"inbox\": [");
        if (inboxStart == -1) {
            throw new IOException("Formato file non valido: manca 'inbox'");
        }

        // Posizionati dopo la parentesi quadra aperta
        int insertPosition = inboxStart + "\"inbox\": [".length();

        // Costruisci la nuova mail JSON
        String newMailJson = mailToJson(mail);

        // Controlla se l'inbox è vuota o ha già mail
        // Se è vuota: {"address": "...", "inbox": []}
        // Se ha mail: {"address": "...", "inbox": [{"writerAddress": ...

        String beforeInbox = content.substring(0, insertPosition);
        String afterInboxStart = content.substring(insertPosition);

        String newContent;
        if (afterInboxStart.trim().startsWith("]")) {
            // Inbox vuota: aggiungi la mail senza virgola
            newContent = beforeInbox + newMailJson + afterInboxStart;
        } else {
            // Inbox non vuota: aggiungi la mail con virgola dopo
            newContent = beforeInbox + newMailJson + ", " + afterInboxStart;
        }

        ReentrantReadWriteLock lock = UserFileLockManager.getLockForUser(userAddress);
        lock.writeLock().lock();
        try {
            FileWriter writer = new FileWriter(filePath);
            writer.write(newContent);
            writer.close();
        } finally {
            lock.writeLock().unlock();
        }
    }

//    public static void addMailToFile(String userAddress, String mail) throws IOException {
//        String filePath = getUserFilePath(userAddress);
//        File file = new File(filePath);
//
//        // Leggi il contenuto esistente
//        String content = new String(Files.readAllBytes(Paths.get(filePath)), StandardCharsets.UTF_8);
//
//        // Trova il punto dove inizia l'array inbox: "inbox": [
//        int inboxStart = content.indexOf("\"inbox\": [");
//        if (inboxStart == -1) {
//            throw new IOException("Formato file non valido: manca 'inbox'");
//        }
//
//        // Posizionati dopo la parentesi quadra aperta
//        int insertPosition = inboxStart + "\"inbox\": [".length();
//
//        // Costruisci la nuova mail JSON
//
//        // Controlla se l'inbox è vuota o ha già mail
//        // Se è vuota: {"address": "...", "inbox": []}
//        // Se ha mail: {"address": "...", "inbox": [{"writerAddress": ...
//
//        String beforeInbox = content.substring(0, insertPosition);
//        String afterInboxStart = content.substring(insertPosition);
//
//        String newContent;
//        if (afterInboxStart.trim().startsWith("]")) {
//            // Inbox vuota: aggiungi la mail senza virgola
//            newContent = beforeInbox + mail + afterInboxStart;
//        } else {
//            // Inbox non vuota: aggiungi la mail con virgola dopo
//            newContent = beforeInbox + mail + ", " + afterInboxStart;
//        }
//
//        // Riscrivi il file con il nuovo contenuto
//        ;
//ReentrantReadWriteLock lock = UserFileLockManager.getLockForUser(userAddress);
//lock.writeLock().lock();
//      try {
//        FileWriter writer = new FileWriter(filePath);
//        writer.write(newContent);
//        writer.close()//
//      } finally {
//        lock.writeLock().unlock();
//      }
//    }
//


    public static void addMailToFile(String userAddress, String mailJson) throws IOException {
        User user = jsonToUser(userAddress);
        Mail mail = jsonToMail(mailJson);

        int nextAvaiableId = 0;
        if(!user.getInbox().isEmpty()){
            nextAvaiableId = user.getInbox().get(0).getId() + 1;
            System.out.println("prima mail" +  FileCommunication.mailToJson(user.getInbox().get(0)));
        }
        System.out.println("next avaiable id:" +  nextAvaiableId);
        mail.setId(nextAvaiableId);
        user.getInbox().add(0, mail);

        updateInboxFile(user);
    }

    public static User jsonToUser(String userAddress) throws IOException {
        String filePath = getUserFilePath(userAddress);

        ReentrantReadWriteLock lock = UserFileLockManager.getLockForUser(userAddress);
        lock.readLock().lock();
        try {
            String jsonContent = new String(Files.readAllBytes(Paths.get(filePath)), StandardCharsets.UTF_8);

            // Parsing manuale del JSON
            User user = new User(userAddress);

            // Estrai l'array inbox dal JSON
            int inboxStart = jsonContent.indexOf("\"inbox\": [") + 10;
            int inboxEnd = jsonContent.lastIndexOf("]");
            String inboxJson = jsonContent.substring(inboxStart, inboxEnd);

            // Se l'inbox è vuota, ritorna lo user senza mail
            if (inboxJson.trim().isEmpty()) {
                return user;
            }

            // Splitta le mail (ogni mail è un oggetto {...})
            ObservableList<Mail> mails = parseMailArray(inboxJson);

            // Aggiungi tutte le mail allo user
//        for (Mail mail : mails) {
//            user.addMail(mail);
//        }
//            for (int i = mails.size() - 1; i >= 0; i--) {
//                user.addEndMail(mails.get(i));
//            }
            for (Mail mail : mails) {
                user.addEndMail(mail);
            }

            return user;
        } finally {
            lock.readLock().unlock();
        }
    }

    private static ObservableList<Mail> parseMailArray(String inboxJson) {
        ObservableList<Mail> mails = FXCollections.observableArrayList();

        int depth = 0;
        int mailStart = -1;

        for (int i = 0; i < inboxJson.length(); i++) {
            char c = inboxJson.charAt(i);

            if (c == '{') {
                if (depth == 0) {
                    mailStart = i;
                }
                depth++;
            } else if (c == '}') {
                depth--;
                if (depth == 0 && mailStart != -1) {
                    String mailJson = inboxJson.substring(mailStart, i + 1);
                    Mail mail = jsonToMail(mailJson);
                    mails.add(mail);
                    mailStart = -1;
                }
            }
        }

        return mails;
    }

    public static Mail jsonToMail(String mailJson) {
        // Estrai i campi
        int id = extractJsonInt(mailJson, "id");
        String writerAddress = extractJsonString(mailJson, "writerAddress");
        ObservableList<String> addressee = extractJsonStringArray(mailJson, "addressee");
        String title = extractJsonString(mailJson, "title");
        String description = extractJsonString(mailJson, "description");
        String dateTimeStr = extractJsonString(mailJson, "dateTime");
        boolean viewed = extractJsonBoolean(mailJson, "viewed");

        // Ricostruisci la data
        LocalDateTime dateTime = LocalDateTime.parse(dateTimeStr);

        // Crea la mail
        Mail mail = new Mail(writerAddress, addressee, title, description, dateTime);
        mail.setViewed(viewed);
        mail.setId(id);

        return mail;
    }

    public static String extractJsonString(String json, String fieldName) {
        String searchKey = "\"" + fieldName + "\": \"";
        int start = json.indexOf(searchKey);
        if (start == -1) return "";

        start += searchKey.length();
        int end = start;

        // Trova la virgoletta di chiusura (gestendo escape)
        while (end < json.length()) {
            if (json.charAt(end) == '\"' && (end == 0 || json.charAt(end - 1) != '\\')) {
                break;
            }
            end++;
        }

        String value = json.substring(start, end);
        return unescapeJson(value);
    }

    private static ObservableList<String> extractJsonStringArray(String json, String fieldName) {
        ObservableList<String> result = FXCollections.observableArrayList();

        String searchKey = "\"" + fieldName + "\": [";
        int start = json.indexOf(searchKey);
        if (start == -1) return result;

        start += searchKey.length();
        int end = json.indexOf("]", start);
        String arrayContent = json.substring(start, end);

        // Splitta per virgole (gestendo virgolette)
        boolean inQuotes = false;
        int itemStart = 0;

        for (int i = 0; i < arrayContent.length(); i++) {
            char c = arrayContent.charAt(i);

            if (c == '\"' && (i == 0 || arrayContent.charAt(i - 1) != '\\')) {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                String item = arrayContent.substring(itemStart, i).trim();
                if (item.startsWith("\"") && item.endsWith("\"")) {
                    item = item.substring(1, item.length() - 1);
                }
                result.add(unescapeJson(item));
                itemStart = i + 1;
            }
        }

        // Aggiungi l'ultimo elemento
        String lastItem = arrayContent.substring(itemStart).trim();
        if (!lastItem.isEmpty()) {
            if (lastItem.startsWith("\"") && lastItem.endsWith("\"")) {
                lastItem = lastItem.substring(1, lastItem.length() - 1);
            }
            result.add(unescapeJson(lastItem));
        }

        return result;
    }

    private static boolean extractJsonBoolean(String json, String fieldName) {
        String searchKey = "\"" + fieldName + "\": ";
        int start = json.indexOf(searchKey);
        if (start == -1) return false;

        start += searchKey.length();
        int end = json.indexOf(",", start);
        if (end == -1) {
            end = json.indexOf("}", start);
        }

        String value = json.substring(start, end).trim();
        return Boolean.parseBoolean(value);
    }

    private static int extractJsonInt(String json, String fieldName) {
        String searchKey = "\"" + fieldName + "\": ";
        int start = json.indexOf(searchKey);
        if (start == -1) return 0;

        start += searchKey.length();
        int end = json.indexOf(",", start);
        if (end == -1) {
            end = json.indexOf("}", start);
        }

        String value = json.substring(start, end).trim();

        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 0; // fallback
        }
    }

    private static String unescapeJson(String str) {
        if (str == null) return "";
        return str
                .replace("\\\"", "\"")
                .replace("\\\\", "\\")
                .replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t")
                .replace("\\b", "\b")
                .replace("\\f", "\f");
    }
}