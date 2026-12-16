package com.saraha.auth.service;
import com.saraha.auth.model.User;
import com.saraha.infrastructure.memory.DataManager;
import com.saraha.infrastructure.util.IdGenerator;
public class AuthService {
    private DataManager dataManager;
    public AuthService(DataManager dataManager) {
        this.dataManager = dataManager;
    }

    public User register(String userName, String pass) {

        if (userName == null || pass == null) {
            return null;
        }
        userName = userName.trim();
        if (userName.isEmpty() || pass.isEmpty()) {
            return null;
        }

        if (userName.contains("|~|") || pass.contains("|~|")
                || userName.contains("\n") || pass.contains("\n")
                || userName.contains("\r") || pass.contains("\r")
                || userName.equals(userName.toLowerCase())) {
            return null;
        }
        if (dataManager.isUserNameTaken(userName)) {
            return null;
        }
        String userId = IdGenerator.generateUserId();
        User user = new User(userId, userName, pass);
        dataManager.addUser(user);
        return user;
    }
    public User login(String userName, String pass) {

        if (userName == null || pass == null) {
            return null;
        }
        User user = dataManager.getUserByUserName(userName.trim());
        if (user == null) {
            return null;
        }
        if (user.getPass().equals(pass)) {
            return user;
        }
        return null;
    }
    public User getUser(String userId) {
        return dataManager.getUserById(userId);
    }
    public boolean deleteAccount(String userId) {
    return dataManager.removeUser(userId);
}
}
