package org.example.mail_server.model;

import java.util.ArrayList;
import java.util.List;

public class UserAddressList {
    List<String> userAddressList;

    public UserAddressList() {
        userAddressList = new ArrayList<>();
    }

    public UserAddressList(List<String> userAddressList) {
        this.userAddressList = userAddressList;
    }

    public List<String> getUserAddressList() {
        return userAddressList;
    }

    public void setUserAddressList(List<String> userAddressList) {
        this.userAddressList = userAddressList;
    }

    public void addUserAddress(String userAddress) {
        this.userAddressList.add(userAddress);
    }

    public void removeUserAddress(String userAddress) {
        this.userAddressList.remove(userAddress);
    }

    public boolean containsUserAddress(String userAddress) {
        return this.userAddressList.contains(userAddress);
    }

    public List<String> notPresentUserAddress(List<String> userAddressToCompare){
        List<String> notPresent = new ArrayList<>();
        for(String userAddress : userAddressToCompare){
            if(!userAddressList.contains(userAddress)){
                notPresent.add(userAddress);
            }
        }
        return notPresent;
    }
}
