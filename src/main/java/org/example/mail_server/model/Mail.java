package org.example.mail_server.model;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.Serializable;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.time.LocalDateTime;


public class Mail implements Serializable {
    private final StringProperty writerAddress = new SimpleStringProperty();
    private final ListProperty<String> addressee = new SimpleListProperty<>(FXCollections.observableArrayList());
    private final StringProperty title= new SimpleStringProperty();
    private final StringProperty description= new SimpleStringProperty();
    private LocalDateTime dateTime;
    private final BooleanProperty viewed = new SimpleBooleanProperty(false);
    private int id;

    public Mail(String writerAddress, ObservableList<String> addressee, String title, String description) {
        setWriterAddress(writerAddress);
        setAddressee(addressee);
        setTitle(title);
        setDescription(description);
        setViewed(false);
        this.dateTime = LocalDateTime.now();
        id = 0;
    }

    public Mail(String writerAddress, ObservableList<String> addressee, String title, String description, LocalDateTime dateTime) {
        setWriterAddress(writerAddress);
        setAddressee(addressee);
        setTitle(title);
        setDescription(description);
        setViewed(false);
        setDateTime(dateTime);
        id = 0;
    }

    public StringProperty writerAddressProperty() {
        return writerAddress;
    }

    public String getWriterAddress() {
        return writerAddress.get();
    }

    public void setWriterAddress(String writerAddress) {
        this.writerAddress.set(writerAddress);
    }

    public ObservableList<String> getAddressee() {
        return addressee.get();
    }

    public void setAddressee(ObservableList<String> addressee) {
        this.addressee.set(addressee);
    }

    public ListProperty<String> addresseeProperty() {
        return addressee;
    }

    public StringProperty titleProperty() {
        return title;
    }

    public String getTitle() {
        return title.get();
    }

    public void setTitle(String title) {
        this.title.set(title);
    }

    public StringProperty descriptionProperty() {
        return description;
    }

    public String getDescription() {
        return description.get();
    }

    public void setDescription(String description) {
        this.description.set(description);
    }

    public BooleanProperty viewedProperty() {
        return viewed;
    }

    public boolean isViewed() {
        return viewed.get();
    }

    public void setViewed(boolean value) {
        viewed.set(value);
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public int getId(){
        return id;
    }

    public void setId(int id){
        this.id = id;
    }

    public static boolean correctAddress(String addressee) {
        Pattern pattern = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(addressee);
        return matcher.find();
    }


}
