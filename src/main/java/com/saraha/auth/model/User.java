package com.saraha.auth.model;

import java.util.regex.Pattern;

public class User {
    private String userId;
    private String userName;
    private String pass;

    public User(String userId, String userName, String pass) {
        this.userId = userId;
        this.userName = userName;
        this.pass = pass;
    }

    public String getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public String getPass() {
        return pass;
    }
    public String toFileLine() {
        return userId + "|~|" + userName + "|~|" + pass;
    }
    public static User fromFileLine(String line) {
        String[] parts = line.split(Pattern.quote("|~|"));
        if (parts.length != 3) {
            return null;
        }
        return new User(parts[0], parts[1], parts[2]);
    }
}
