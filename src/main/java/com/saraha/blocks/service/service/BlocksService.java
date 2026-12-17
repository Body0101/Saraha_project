package com.saraha.blocks.service;

import com.saraha.contacts.model.Contact;
import com.saraha.infrastructure.memory.DataManager;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public class BlocksService {
    private final DataManager dataManager;

    public BlocksService(DataManager dataManager) {
        this.dataManager = dataManager;
    }

    public boolean blockUser(String blockerId, String blockedId) {
        if (blockerId == null || blockedId == null) {
            return false;
        }
        if (blockerId.equals(blockedId)) {
            return false;
        }
        if (dataManager.getUserById(blockerId) == null || dataManager.getUserById(blockedId) == null) {
            return false;
        }

        if (dataManager.isBlocked(blockerId, blockedId)) {
            return false;
        }

        dataManager.addBlock(blockerId, blockedId);

        List<Contact> contacts = dataManager.getContactsForUser(blockerId);
        for (int i = 0; i < contacts.size(); i++) {
            if (blockedId.equals(contacts.get(i).getContactUserId())) {
                contacts.remove(i);
                break;
            }
        }
        return true;
    }

    public boolean unBlockUser(String blockerId, String blockedId) {
        if (blockerId == null || blockedId == null) {
            return false;
        }
        return dataManager.removeBlock(blockerId, blockedId);
    }

    public boolean isBlockedBetween(String userId1, String userId2) {
        return dataManager.isBlocked(userId1, userId2) || dataManager.isBlocked(userId2, userId1);
    }

    public List<String> getBlockedUsers(String blockerId) {
        HashSet<String> blockedSet = dataManager.getBlockedIds(blockerId);
        return new ArrayList<>(blockedSet);
    }
}