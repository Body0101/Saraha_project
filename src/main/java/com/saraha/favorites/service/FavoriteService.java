package com.saraha.favorites.service;

import com.saraha.auth.model.User;
import com.saraha.infrastructure.memory.DataManager;
import com.saraha.messaging.model.Message;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public class FavoriteService {
    private DataManager dataManager;

    public FavoriteService(DataManager dataManager) {
        this.dataManager = dataManager;
    }

    public boolean addToFavorites(String userId, String messageId) {
        // Check input parameters
        if (userId == null || messageId == null) return false;
        // Get User and messag object
        User user = dataManager.getUserById(userId);
        Message message = dataManager.getMessageById(messageId);
        // verify from value
        if (user == null || message == null) return false;
        // Check from sender or receiver part from the message
        boolean isSender = userId.equals(message.getSenderId());
        boolean isReceiver = userId.equals(message.getReceiverId());
        if (!isSender && !isReceiver) return false;

        Queue<Message> favorites = dataManager.getFavoritesForUser(userId);
        // Protect from duplicated Storage
        if (favorites.contains(message)) return false;
        return favorites.offer(message);
    }
    public Message removeOldestFavorite(String userId){
        if (userId == null) return null;
        Queue<Message> favorites = dataManager.getFavoritesForUser(userId);
        return favorites.poll();
    }
    public List<Message> getFavoriteMessages(String userId){
        if (userId == null) return new ArrayList<>();
        Queue<Message> favorites = dataManager.getFavoritesForUser(userId);
        return new ArrayList<>(favorites);
    }
}
