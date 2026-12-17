package com.saraha;
import com.saraha.auth.model.User;
import com.saraha.auth.service.AuthService;
import com.saraha.blocks.service.BlocksService;
import com.saraha.infrastructure.memory.DataManager;
import com.saraha.infrastructure.storage.FileManager;
import com.saraha.messaging.model.Message;
import com.saraha.messaging.service.MessageService;
import java.util.Scanner;
public class Main {
    public static void main(String[] args) {
        DataManager dataManager = new DataManager();
        FileManager fileManager = new FileManager(dataManager);
        fileManager.loadAllData(dataManager);
        AuthService authService = new AuthService(dataManager);
        BlocksService blocksService = new BlocksService(dataManager);
        MessageService messageService = new MessageService(dataManager);
        Scanner input = new Scanner(System.in);
        System.out.println("================================");
        System.out.println("       WELCOME TO SARAHA");
        System.out.println("================================");
        boolean running = true;
        while (running) {
            System.out.println("\n1. Register");
            System.out.println("2. Login");
            System.out.println("0. Exit");
            System.out.print("\nChoose an option: ");
            String choice = input.nextLine();
            switch (choice) {
                case "1":
                    System.out.println("\n--- REGISTER ---");
                    System.out.print("Enter username: ");
                    String newUserName = input.nextLine();
                    System.out.print("Enter password: ");
                    String newPass = input.nextLine();
                    User newUser = authService.register(newUserName, newPass);
                    if (newUser != null) {
                        System.out.println("\nAccount created successfully!");
                        fileManager.saveAllData();
                        System.out.println("User ID: " + newUser.getUserId());
                        System.out.println("Username: " + newUser.getUserName());
                    } else {
                        System.out.println("\nRegistration failed!");
                        System.out.println("Username may already exist or input is invalid.");
                    }
                    break;
                case "2":
                    System.out.println("\n--- LOGIN ---");
                    System.out.print("Enter username: ");
                    String userName = input.nextLine();
                    System.out.print("Enter password: ");
                    String pass = input.nextLine();
                    User loggedUser = authService.login(userName, pass);
                    if (loggedUser != null) {
                        System.out.println("\nLogin successful!");
                        System.out.println("Welcome, " + loggedUser.getUserName());
                        System.out.println("Your ID: " + loggedUser.getUserId());
                        boolean loggedIn = true;
                        while (loggedIn) {
                            System.out.println("\n--- USER MENU ---");
                            System.out.println("1. Send Message");
                            System.out.println("2. Block User");
                            System.out.println("3. Unblock User");
                            System.out.println("4. View Blocked Users");
                            System.out.println("5. Delete Account");
                            System.out.println("0. Logout");
                            System.out.print("\nChoose an option: ");
                            String userChoice = input.nextLine();
                            switch (userChoice) {
                                case "1":
                                    System.out.println("\n--- SEND MESSAGE ---");
                                    System.out.print("Enter receiver ID: ");
                                    String receiverId = input.nextLine().trim();
                                    System.out.print("Enter message: ");
                                    String content = input.nextLine();
                                    Message sentMessage = messageService.sendMessage(
                                            loggedUser.getUserId(),
                                            receiverId,
                                            content
                                    );
                                    if (sentMessage != null) {
                                        System.out.println("\nMessage sent successfully!");
                                        System.out.println("Message ID: " + sentMessage.getMessageId());
                                        fileManager.saveAllData();
                                    } else {
                                        System.out.println("\nMessage sending failed!");
                                        System.out.println("Please check receiver ID and message content.");
                                    }
                                    break;
                                case "2":
                                    System.out.print("Enter user ID to block: ");
                                    String blockedId = input.nextLine().trim();
                                    boolean blocked = blocksService.blockUser(
                                            loggedUser.getUserId(), blockedId);
                                    if (blocked) {
                                        System.out.println("User blocked successfully!");
                                        fileManager.saveAllData();
                                    } else {
                                        System.out.println("Could not block this user.");
                                    }
                                    break;
                                case "3":
                                    System.out.print("Enter user ID to unblock: ");
                                    String unblockId = input.nextLine().trim();
                                    boolean unblocked = blocksService.unBlockUser(
                                            loggedUser.getUserId(), unblockId);
                                    if (unblocked) {
                                        System.out.println("User unblocked successfully!");
                                        fileManager.saveAllData();
                                    } else {
                                        System.out.println("User is not blocked.");
                                    }
                                    break;
                                case "4":
                                    System.out.println("\n--- BLOCKED USERS ---");
                                    for (String id : blocksService.getBlockedUsers(
                                            loggedUser.getUserId())) {
                                        User blockedUser = authService.getUser(id);
                                        if (blockedUser != null) {
                                            System.out.println(
                                                    blockedUser.getUserName() + " - " + id);
                                        }
                                    }
                                    break;
                                case "5":
                                    System.out.print(
                                            "Are you sure you want to delete your account? (yes/no): ");
                                    String confirm = input.nextLine();
                                    if (confirm.equalsIgnoreCase("yes")) {
                                        boolean deleted = authService.deleteAccount(
                                                loggedUser.getUserId());
                                        if (deleted) {
                                            fileManager.saveAllData();
                                            System.out.println("Account deleted successfully!");
                                            loggedIn = false;
                                        } else {
                                            System.out.println("Account deletion failed.");
                                        }
                                    }
                                    break;
                                case "0":
                                    loggedIn = false;
                                    System.out.println("Logged out successfully!");
                                    break;
                                default:
                                    System.out.println("Invalid option. Try again.");
                            }
                        }
                    } else {
                        System.out.println("\nInvalid username or password.");
                    }
                    break;
                case "0":
                    running = false;
                    System.out.println("\nThank you for using Saraha!");
                    break;
                default:
                    System.out.println("\nInvalid option. Try again.");
            }
        }
        fileManager.saveAllData();
        input.close();
    }
}
