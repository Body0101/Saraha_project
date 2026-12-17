package com.saraha.infrastructure.storage;

import com.saraha.auth.model.User;
import com.saraha.contacts.model.Contact;
import com.saraha.infrastructure.memory.DataManager;
import com.saraha.messaging.model.Message;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.regex.Pattern;

public class FileManager {
    private static final String DATA_DIR = "data";
    private static final String USERS_FILE = "data/users.txt";
    private static final String MESSAGES_FILE = "data/messages.txt";
    private static final String CONTACTS_FILE = "data/contacts.txt";
    private static final String FAVORITES_FILE = "data/favorites.txt";
    private static final String BLOCKS_FILE = "data/blocks.txt";
    private static final String DELIMITER = "|~|";
    private DataManager dataManager;

    public FileManager(DataManager dataManager) {
        this.dataManager = dataManager;
    }

    /// Main and Visible Methods
    //*  Loading
    public void saveAllData() {
        isDataDirectoryExists();
        saveUsers();
        saveMessages();
        saveContacts();
        saveFavorites();
        saveBlocks();
    }


    //* Saving

    public void loadAllData(DataManager dataManager) {
        isDataDirectoryExists();
        loadUsers();
        loadMessages();
        loadContacts();
        loadFavorites();
        loadBlocks();
    }



    /// Helper Methods to ensure Exiting files and folders

    private void isDataDirectoryExists() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    private File getFileIfExists(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            return null;
        }
        return file;
    }

    /// Divide and Conquer (load Methods)

    private void loadUsers() {
        File file = getFileIfExists(USERS_FILE);
        if (file == null) return;
        try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                User user = User.fromFileLine(line);
                if (user != null) dataManager.addUser(user);
            }
        } catch (IOException e) {
            System.out.println("Error loading users: " + e.getMessage());
        }
    }

    private void loadMessages() {
        File file = getFileIfExists(MESSAGES_FILE);
        if (file == null) return;
        try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                Message message = Message.fromFileLine(line);
                if (message != null) dataManager.addMessage(message);
            }
        } catch (IOException e) {
            System.out.println("Error loading messages: " + e.getMessage());
        }
    }

    private void loadContacts() {
        File file = getFileIfExists(CONTACTS_FILE);
        if (file == null) return;
        try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                Contact contact = Contact.fromFileLine(line);
                if (contact != null
                        && dataManager.getUserById(contact.getContactUserId()) != null
                        && dataManager.getUserById(contact.getOwnerUserId()) != null) {
                    String ownerId = contact.getOwnerUserId();
                    List<Contact> ownerContacts = dataManager.getContactsForUser(ownerId);
                    ownerContacts.add(contact);
                }
            }
        } catch (
                IOException e) {
            System.out.println("Error loading contacts: " + e.getMessage());
        }
    }

    private void loadFavorites() {
        File file = getFileIfExists(FAVORITES_FILE);
        if (file == null) return;
        try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(Pattern.quote(DELIMITER));
                if (parts.length == 2) {
                    String userId = parts[0];
                    String messageId = parts[1];
                    User user = dataManager.getUserById(userId);
                    Message message = dataManager.getMessageById(messageId);
                    if (user != null && message != null) dataManager.getFavoritesForUser(userId).offer(message);
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading   favorites: " + e.getMessage());

        }

    }

    private void loadBlocks() {
        File file = getFileIfExists(BLOCKS_FILE);
        if (file == null) return;
        try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(Pattern.quote(DELIMITER));
                if (parts.length == 2) {
                    String blockerId = parts[0].trim();
                    String blockedId = parts[1].trim();
                    if (dataManager.getUserById(blockerId) != null
                            && dataManager.getUserById(blockedId) != null) {
                        dataManager.addBlock(blockerId, blockedId);
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading blocks: " + e.getMessage());
        }
    }

    /// Divide and Conquer (Saving Methods)


    private void saveUsers() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(USERS_FILE, StandardCharsets.UTF_8))) {
            for (User user : dataManager.getAllUsers()) {
                writer.write(user.toFileLine());
                writer.newLine();
            }

        } catch (IOException e) {
            System.out.println("Error saving users: " + e.getMessage());
        }
    }

    private void saveMessages() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(MESSAGES_FILE, StandardCharsets.UTF_8))) {
            for (Message message : dataManager.getAllMessages()) {
                writer.write(message.toFileLine());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving messages: " + e.getMessage());
        }
    }

    private void saveContacts() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CONTACTS_FILE, StandardCharsets.UTF_8))) {
            Map<String, List<Contact>> allContacts = dataManager.getAllUserContactsMap();
            for (List<Contact> contacts : allContacts.values()) {
                for (Contact contact : contacts) {
                    writer.write(contact.toFileLine());
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.out.println("Error saving contacts: " + e.getMessage());
        }
    }

    private void saveFavorites() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FAVORITES_FILE, StandardCharsets.UTF_8))) {
            Map<String, Queue<Message>> allFavorites = dataManager.getAllUserFavoritesMap();
            for (Map.Entry<String, Queue<Message>> entry : allFavorites.entrySet()) {
                String userId = entry.getKey();
                for (Message message : entry.getValue()) {
                    writer.write(userId + DELIMITER + message.getMessageId());
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.out.println("Error saving favorites: " + e.getMessage());
        }
    }

    private void saveBlocks() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(BLOCKS_FILE, StandardCharsets.UTF_8))) {
            Map<String, HashSet<String>> allBlocks = dataManager.getAllBlocks();
            for (String blockerId : allBlocks.keySet()) {
                HashSet<String> blockedSet = allBlocks.get(blockerId);
                if (blockedSet == null) continue;
                for (String blockedId : blockedSet) {
                    writer.write(blockerId + DELIMITER + blockedId);
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.out.println("Error saving blocks: " + e.getMessage());
        }
    }

}
