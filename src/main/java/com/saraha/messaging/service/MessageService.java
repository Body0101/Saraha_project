package com.saraha.messaging.service;

import com.saraha.infrastructure.memory.DataManager;
import com.saraha.infrastructure.util.DateTimeUtil;
import com.saraha.infrastructure.util.IdGenerator;
import com.saraha.messaging.model.Message;

import java.util.*;

public class MessageService {
    private DataManager dataManager;

    // each user has his own stack of sent messages (used for undo)
    private Map<String, Stack<Message>> undoStacks = new HashMap<>();

    public MessageService(DataManager dataManager) {
        this.dataManager = dataManager;
    }

    // send a message
    public Message sendMessage(String senderId, String receiverId, String content) {
        if (senderId == null || receiverId == null || content == null) return null;
        if (senderId.equals(receiverId)) return null;

        // check that both users exist
        if (dataManager.getUserById(senderId) == null) return null;
        if (dataManager.getUserById(receiverId) == null) return null;

        // the message must not be empty or have the file separator
        if (content.isEmpty() || content.contains("|~|")) return null;

        Message message = new Message(
                IdGenerator.generateMessageId(),
                senderId,
                receiverId,
                content,
                DateTimeUtil.getCurrentTimestamp());

        dataManager.addMessage(message);

        // put the message on top of the sender's stack
        getUndoStack(senderId).push(message);

        return message;
    }

    // undo the last sent message
    public Message undoLastMessage(String userId) {
        if (userId == null) return null;

        Stack<Message> stack = getUndoStack(userId);
        if (stack.isEmpty()) return null;

        // take the last message from the top of the stack
        Message last = stack.pop();
        dataManager.removeMessage(last);

        return last;
    }

    // get sent messages, newest first
    public List<Message> getSentMessages(String userId) {
        List<Message> result = new ArrayList<>();
        if (userId == null) return result;

        List<Message> all = dataManager.getAllMessages();

        for (int i = all.size() - 1; i >= 0; i--) {
            Message message = all.get(i);

            if (userId.equals(message.getSenderId())) {
                result.add(message);
            }
        }

        return result;
    }

    // get received messages from one contact, newest first
    public List<Message> getReceivedMessagesFromContact(String userId, String contactId) {
        List<Message> result = new ArrayList<>();
        if (userId == null || contactId == null) return result;

        List<Message> all = dataManager.getAllMessages();

        for (int i = all.size() - 1; i >= 0; i--) {
            Message message = all.get(i);

            if (userId.equals(message.getReceiverId()) &&
                contactId.equals(message.getSenderId())) {
                result.add(message);
            }
        }

        return result;
    }

    // get the user's stack, or make a new one
    private Stack<Message> getUndoStack(String userId) {
        Stack<Message> stack = undoStacks.get(userId);

        if (stack == null) {
            stack = new Stack<>();
            undoStacks.put(userId, stack);
        }

        return stack;
    }
}
