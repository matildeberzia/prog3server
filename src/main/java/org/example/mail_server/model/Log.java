package org.example.mail_server.model;

public class Log{
        private final String timestamp;
        private final String type;
        private final String message;

        public Log(String timestamp, String type, String message) {
            this.timestamp = timestamp;
            this.type = type;
            this.message = message;
        }

        public String getTimestamp() { return timestamp; }
        public String getType() { return type; }
        public String getMessage() { return message; }
}
