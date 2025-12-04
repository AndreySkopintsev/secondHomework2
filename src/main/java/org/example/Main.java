package org.example;

import org.example.entity.User;
import org.example.service.UserService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Logger logger = LogManager.getLogger(Main.class);
    private static final UserService userService = new UserService();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        logger.info("User Service Application Started");

        try {
            boolean running = true;

            while (running) {
                printMenu();
                String choice = scanner.nextLine();

                switch (choice) {
                    case "1":
                        createUser();
                        break;
                    case "2":
                        getUserById();
                        break;
                    case "3":
                        getUserByEmail();
                        break;
                    case "4":
                        getAllUsers();
                        break;
                    case "5":
                        updateUser();
                        break;
                    case "6":
                        deleteUser();
                        break;
                    case "7":
                        running = false;
                        logger.info("Application shutting down");
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            }
        } catch (Exception e) {
            logger.error("Application error", e);
            System.err.println("An error occurred: " + e.getMessage());
        } finally {
            scanner.close();
            org.example.hibernate.HibernateUtil.shutdown();
            logger.info("Application terminated");
        }
    }

    private static void printMenu() {
        System.out.println("\n=== User Management System ===");
        System.out.println("1. Create User");
        System.out.println("2. Get User by ID");
        System.out.println("3. Get User by Email");
        System.out.println("4. Get All Users");
        System.out.println("5. Update User");
        System.out.println("6. Delete User");
        System.out.println("7. Exit");
        System.out.print("Enter your choice: ");
    }

    private static void createUser() {
        try {
            System.out.print("Enter name: ");
            String name = scanner.nextLine();

            System.out.print("Enter email: ");
            String email = scanner.nextLine();

            System.out.print("Enter age: ");
            String ageStr = scanner.nextLine();
            Integer age = ageStr.isEmpty() ? null : Integer.parseInt(ageStr);

            User user = userService.createUser(name, email, age);
            System.out.println("User created successfully: " + user);

        } catch (NumberFormatException e) {
            System.out.println("Invalid age format. Please enter a number.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Failed to create user: " + e.getMessage());
        }
    }

    private static void getUserById() {
        try {
            System.out.print("Enter user ID: ");
            Long id = Long.parseLong(scanner.nextLine());

            userService.getUserById(id)
                    .ifPresentOrElse(
                            user -> System.out.println("User found: " + user),
                            () -> System.out.println("User not found with ID: " + id)
                    );
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID format. Please enter a number.");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void getUserByEmail() {
        try {
            System.out.print("Enter email: ");
            String email = scanner.nextLine();

            userService.getUserByEmail(email)
                    .ifPresentOrElse(
                            user -> System.out.println("User found: " + user),
                            () -> System.out.println("User not found with email: " + email)
                    );
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void getAllUsers() {
        try {
            List<User> users = userService.getAllUsers();
            if (users.isEmpty()) {
                System.out.println("No users found.");
            } else {
                System.out.println("Users (" + users.size() + "):");
                users.forEach(user -> System.out.println("  " + user));
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void updateUser() {
        try {
            System.out.print("Enter user ID to update: ");
            Long id = Long.parseLong(scanner.nextLine());

            System.out.print("Enter new name (press enter to skip): ");
            String name = scanner.nextLine();
            name = name.isEmpty() ? null : name;

            System.out.print("Enter new email (press enter to skip): ");
            String email = scanner.nextLine();
            email = email.isEmpty() ? null : email;

            System.out.print("Enter new age (press enter to skip): ");
            String ageStr = scanner.nextLine();
            Integer age = ageStr.isEmpty() ? null : Integer.parseInt(ageStr);

            User updatedUser = userService.updateUser(id, name, email, age);
            System.out.println("User updated successfully: " + updatedUser);

        } catch (NumberFormatException e) {
            System.out.println("Invalid number format.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Failed to update user: " + e.getMessage());
        }
    }

    private static void deleteUser() {
        try {
            System.out.print("Enter user ID to delete: ");
            Long id = Long.parseLong(scanner.nextLine());

            userService.deleteUser(id);
            System.out.println("User deleted successfully.");

        } catch (NumberFormatException e) {
            System.out.println("Invalid ID format. Please enter a number.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Failed to delete user: " + e.getMessage());
        }
    }
}