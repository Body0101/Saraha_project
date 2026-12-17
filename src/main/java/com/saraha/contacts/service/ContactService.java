package com.saraha.contacts.service;

import com.saraha.contacts.model.Contact;
import com.saraha.infrastructure.memory.DataManager;
import com.saraha.messaging.model.Message;

import java.util.*;

public class ContactService {

    private final DataManager dataManager;

    public ContactService(DataManager dataManager) {
        this.dataManager = dataManager;
    }

    // Check if contactId sent at least one message to ownerId
    private boolean hasSentMessageTo(String contactId, String ownerId) {
        for (Message m : dataManager.getAllMessages()) {
            if (m.getSenderId().equals(contactId) && m.getReceiverId().equals(ownerId)) {
                return true;
            }
        }
        return false;
    }

    // Add contact (only if he sent me a message before)
    public boolean addContact(String ownerId, String contactId) {
        if (ownerId == null || contactId == null) return false;
        if (ownerId.equals(contactId)) return false;
        if (!hasSentMessageTo(contactId, ownerId)) return false;

        List<Contact> contacts = dataManager.getContactsForUser(ownerId);
        for (Contact c : contacts) {
            if (c.getContactUserId().equals(contactId)) return false;
        }
        contacts.add(new Contact(ownerId, contactId));
        return true;
    }

    // Remove contact (old messages stay)
    public boolean removeContact(String ownerId, String contactId) {
        if (ownerId == null || contactId == null) return false;

        List<Contact> contacts = dataManager.getContactsForUser(ownerId);
        for (int i = 0; i < contacts.size(); i++) {
            if (contacts.get(i).getContactUserId().equals(contactId)) {
                contacts.remove(i);
                return true;
            }
        }
        return false;
    }

    // Search contact by ID, returns null if not found
    public Contact searchContact(String ownerId, String contactId) {
        if (ownerId == null || contactId == null) return null;

        for (Contact c : dataManager.getContactsForUser(ownerId)) {
            if (c.getContactUserId().equals(contactId)) {
                return c;
            }
        }
        return null;
    }

    // Count messages between two users (both directions)
    public int countMessagesBetween(String user1, String user2) {
        int count = 0;
        for (Message m : dataManager.getAllMessages()) {
            boolean user1_to_user2 = m.getSenderId().equals(user1) && m.getReceiverId().equals(user2);
            boolean user2_to_user1 = m.getSenderId().equals(user2) && m.getReceiverId().equals(user1);
            if (user1_to_user2 || user2_to_user1) count++;
        }
        return count;
    }

    // Sort contacts by message count (highest first)
    public List<Contact> getContactsSortedByMessageCount(String ownerId) {
        List<Contact> sorted = new ArrayList<>(dataManager.getContactsForUser(ownerId));

        for (int i = 0; i < sorted.size() - 1; i++) {
            int maxIndex = i;
            for (int j = i + 1; j < sorted.size(); j++) {
                int countJ = countMessagesBetween(ownerId, sorted.get(j).getContactUserId());
                int countMax = countMessagesBetween(ownerId, sorted.get(maxIndex).getContactUserId());
                if (countJ > countMax) maxIndex = j;
            }
            Contact temp = sorted.get(i);
            sorted.set(i, sorted.get(maxIndex));
            sorted.set(maxIndex, temp);
        }
        return sorted;
    }
}
