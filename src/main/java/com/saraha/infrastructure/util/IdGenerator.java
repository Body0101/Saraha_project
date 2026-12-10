package com.saraha.infrastructure.util;
import java.util.UUID;

public class IdGenerator {
    public static String generateUserId(){
        String randomPart = UUID.randomUUID().toString().substring(0, 6);
        return "U-" + randomPart;
    }
    public static String generateMessageId(){
        String randomPart = UUID.randomUUID().toString().substring(0, 6);
        return "M-" + randomPart;
    }
}
