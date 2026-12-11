package com.saraha;
import com.saraha.auth.model.User;
import com.saraha.auth.service.AuthService;
import com.saraha.infrastructure.memory.DataManager;
import com.saraha.infrastructure.storage.FileManager;
import java.util.Scanner;
public class Main {
    public static void main(String[] args) {
        DataManager dataManager = new DataManager();
        FileManager fileManager = new FileManager(dataManager);
        fileManager.loadAllData();
        AuthService authService = new AuthService(dataManager, fileManager);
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
// fuck you abdooooooooooooooooooooooooooooooooooooooooo
