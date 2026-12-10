package com.saraha.messaging.model;

import java.util.regex.Pattern;

public class Message {
    private String messageId;
    private String senderId;
    private String receiverId;
    private String content;
    private String timestamp;

    public Message(String messageId, String senderId, String receiverId, String content, String timestamp) {
        this.messageId = messageId;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.content = content;
        this.timestamp = timestamp;
    }

    public String getMessageId() {
        return messageId;
    }

    public String getSenderId() {
        return senderId;
    }

    public String getContent() {
        return content;
    }

    public String getReceiverId() {
        return receiverId;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String toFileLine() {
        String safeContent = content.replace("\n", "\\n");
        
        return messageId + "|~|" + senderId + "|~|" + receiverId + "|~|" + safeContent + "|~|" + timestamp;
    }

    public static Message fromFileLine(String line) {
        String[] parts = line.split(Pattern.quote("|~|"));
        String originalContent = parts[3].replace("\\n", "\n");
        return new Message(parts[0], parts[1], parts[2], originalContent, parts[4]);
    }
}
