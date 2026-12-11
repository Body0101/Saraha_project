package com.saraha.auth.service;
import com.saraha.auth.model.User;
import com.saraha.infrastructure.memory.DataManager;
import com.saraha.infrastructure.storage.FileManager;
public class AuthService {
    private DataManager dataManager;
    private FileManager fileManager;
    public AuthService(DataManager dataManager, FileManager fileManager) {
        this.dataManager = dataManager;
        this.fileManager = fileManager;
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
                || userName.contains("\r") || pass.contains("\r")) {
            return null;
        }
        if (dataManager.isUserNameTaken(userName)) {
            return null;
        }
        String userId = generateUserId();
        User user = new User(userId, userName, pass);
        dataManager.addUser(user);
        fileManager.saveAllData();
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
    private String generateUserId() {
        int id = 1001;
        while (dataManager.getUserById("U" + id) != null) {
            id++;
        }
        return "U" + id;
    }
    public User getUser(String userId) {
        return dataManager.getUserById(userId);
    }
}
