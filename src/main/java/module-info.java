module org.example.mail_server {
    requires javafx.controls;
    requires javafx.fxml;
    //requires org.example.mail_server;
    requires com.google.gson;
    requires javafx.graphics;

    opens org.example.mail_server.controller to javafx.fxml;
    opens org.example.mail_server.model to javafx.fxml, javafx.base, com.google.gson;

    opens org.example.mail_server to javafx.fxml;
    exports org.example.mail_server;
}