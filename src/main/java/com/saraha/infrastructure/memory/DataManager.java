package com.saraha.infrastructure.memory;

import com.saraha.auth.model.User;
import com.saraha.contacts.model.Contact;
import com.saraha.messaging.model.Message;

import java.util.*;
// import java.util.*;

public class DataManager {

    private final Map<String, User> usersById = new HashMap<>();
    private final Map<String, User> usersByUserName = new HashMap<>();
    private final Map<String, Message> messageById = new HashMap<>();
    private final List<Message> allMessages = new ArrayList<>();
    private final Map<String, List<Contact>> userContacts = new HashMap<>();
    private final Map<String, Queue<Message>> userFavorites = new HashMap<>();
    private final Map<String, HashSet<String>> blockedUsersByUserId = new HashMap<>();

    /**
     * Section Login and register and represent with user objects
     */

    public void addUser(User user) {
        if (user == null) return;
        usersById.put(user.getUserId(), user);
        usersByUserName.put(user.getUserName().toLowerCase(), user);
    }

    public User getUserById(String userId) {
        return usersById.get(userId);
    }

    public User getUserByUserName(String userName) {
        if (userName == null)
            return null;
        return usersByUserName.get(userName.toLowerCase());
    }

    public boolean isUserNameTaken(String userName) {
        return userName != null && usersByUserName.containsKey(userName.toLowerCase());
    }

    public Collection<User> getAllUsers() {
        return Collections.unmodifiableCollection(usersById.values());
    }

    public boolean removeUser(String userId) {
        if (userId == null) {
            return false;
        }
        User user = usersById.get(userId);
        if (user == null) {
            return false;
        }
        userContacts.remove(userId);
        for (List<Contact> contacts : userContacts.values()) {
            contacts.removeIf(contact ->
                    userId.equals(contact.getContactUserId()));
        }
        List<Message> messagesToRemove = new ArrayList<>();
        for (Message message : allMessages) {
            if (userId.equals(message.getSenderId())
                    || userId.equals(message.getReceiverId())) {
                messagesToRemove.add(message);
            }
        }
        for (Message message : messagesToRemove) {
            removeMessage(message);
        }
        blockedUsersByUserId.remove(userId);
        for (HashSet<String> blockedSet : blockedUsersByUserId.values()) {
            blockedSet.remove(userId);
        }
        userFavorites.remove(userId);
        usersById.remove(userId);
        usersByUserName.remove(user.getUserName().toLowerCase());
        return true;
    }

    /**
     * Section Message and represent with message objects.
     */
    public void addMessage(Message message) {
        if (message == null) return;
        allMessages.add(message);
        messageById.put(message.getMessageId(), message);
    }

    public boolean removeMessage(Message message) {
        if (message == null) return false;
        for (Queue<Message> favQueue : userFavorites.values()) {
            favQueue.remove(message);
        }
        messageById.remove(message.getMessageId());
        return allMessages.remove(message);
    }

    public Message getMessageById(String messageId) {
        return messageById.get(messageId);
    }

    public List<Message> getAllMessages() {
        return Collections.unmodifiableList(allMessages);
    }

    /// Section Contact and represent with favorite messages of user objects.

    public List<Contact> getContactsForUser(String userId) {
        if (userId == null) return new ArrayList<>();
        List<Contact> contacts = userContacts.get(userId);
        if (contacts == null) {
            contacts = new ArrayList<>();
            userContacts.put(userId, contacts);
        }
        return contacts;
    }

    public Map<String, List<Contact>> getAllUserContactsMap() {
        return Collections.unmodifiableMap(userContacts);
    }

    /// Section Favorite and represent with favorite messages of user objects.

    public Queue<Message> getFavoritesForUser(String userId) {
        if (userId == null) return new ArrayDeque<Message>();
        Queue<Message> favorites = userFavorites.get(userId);
        if (favorites == null) {
            favorites = new ArrayDeque<>();
            userFavorites.put(userId, favorites);
        }
        return favorites;
    }

    public Map<String, Queue<Message>> getAllUserFavoritesMap() {
        return Collections.unmodifiableMap(userFavorites);
    }

    public HashSet<String> getBlockedIds(String blockerId) {
        HashSet<String> blockedSet = blockedUsersByUserId.get(blockerId);
        if (blockedSet == null) {
            return new HashSet<>();
        }
        return new HashSet<>(blockedSet);
    }

    public void addBlock(String blockerId, String blockedId) {
        if (blockerId == null || blockedId == null) {
            return;
        }
        HashSet<String> blockedSet = blockedUsersByUserId.get(blockerId);
        if (blockedSet == null) {
            blockedSet = new HashSet<>();
            blockedUsersByUserId.put(blockerId, blockedSet);
        }
        blockedSet.add(blockedId);
    }

    public boolean isBlocked(String blockerId, String blockedId) {
        if (blockerId == null || blockedId == null) {
            return false;
        }
        HashSet<String> blockedSet = blockedUsersByUserId.get(blockerId);
        if (blockedSet == null) {
            return false;
        }
        return blockedSet.contains(blockedId);
    }

    public boolean removeBlock(String blockerId, String blockedId) {
        if (blockerId == null || blockedId == null) {
            return false;
        }
        HashSet<String> blockedSet = blockedUsersByUserId.get(blockerId);
        if (blockedSet == null) {
            return false;
        }
        return blockedSet.remove(blockedId);
    }
    public Map<String, HashSet<String>> getAllBlocks() {
        return Collections.unmodifiableMap(blockedUsersByUserId);
    }
}
