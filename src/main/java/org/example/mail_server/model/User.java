package org.example.mail_server.model;

import javafx.beans.Observable;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.ArrayList;

public class User {
    private final StringProperty address = new SimpleStringProperty();
    private  ObservableList<Mail> inbox;

    public User(String address) {
        setAddress(address);
        this.inbox = FXCollections.observableArrayList(
                mail -> new Observable[]{
                        mail.viewedProperty()
                }
        );
    }

    public StringProperty addressProperty() {
        return address;
    }

    public String getAddress() {
        return address.get();
    }

    public void setAddress(String address) {
        this.address.set(address);
    }

    public ObservableList<Mail> getInbox() {
        return inbox;
    }

    public void addMail(Mail mail) {
        inbox.add(0, mail);   // ← AGGIUNTA IN TESTA
    }

    public void addEndMail(Mail mail){
        inbox.add(mail);
    }


    public void readMailArrived(Mail mail) {
        mail.setViewed(true);
    }

    public int getNextAvaiableId() {
        if(getInbox().isEmpty())
            return 0;
        return getInbox().get(0).getId() + 1;
    }

    public void setId(Mail mail){
        mail.setId(getNextAvaiableId());
    }

    public void removeMail(Mail mail) {
        inbox.remove(mail);
        //qua devo notificare un cambiamento
    }

}
