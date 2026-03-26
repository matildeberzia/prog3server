package org.example.mail_server;

public class portMemory {
    private String address;
    private int port;

    public portMemory(String address, int port) {
        this.address = address;
        this.port = port;
    }

    public boolean correctPort(String address){
        return this.address.equals(address);
    }

    public int getPort(){
        return port;
    }
}
