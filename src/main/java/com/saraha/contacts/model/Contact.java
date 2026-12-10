package com.saraha.contacts.model;

import java.util.regex.Pattern;

public class Contact {
    private String ownerUserId;
    private String contactUserId;

    public Contact(String ownerUserId, String contactUserId) {
        this.ownerUserId = ownerUserId;
        this.contactUserId = contactUserId;
    }

    public String getOwnerUserId() {
        return ownerUserId;
    }

    public String getContactUserId() {
        return contactUserId;
    }
    public String toFileLine() {
        return ownerUserId + "|~|" + contactUserId;
    }
    public static Contact fromFileLine(String line) {
        String[] parts = line.split(Pattern.quote("|~|"));
        return new Contact(parts[0], parts[1]);
    }
}
