package ui;



import controllers.RegisterUserController;
import controllers.UserManagementController;
import dto.UserDTO;
import mapper.UserMapper;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Scanner;

public class UserManagementUI {
    private final UserManagementController userManagementController;
    private final RegisterUserUI registerUserUI;
    private final Scanner scanner;

    public UserManagementUI(UserManagementController userManagementController,
                            RegisterUserController registerUserController, PasswordEncoder passwordEncoder) {
        this.userManagementController = userManagementController;
        this.registerUserUI = new RegisterUserUI(registerUserController, passwordEncoder);
        this.scanner = new Scanner(System.in);
    }

    public void show() {
        // Verificar se o utilizador atual tem permissão para gerir utilizadores
        if (userManagementController.isAuthorizedForUserManagement()) {
            System.out.println("You don't have permission to access user management.");
            return;
        }

        int choice;
        do {
            displayMenu();
            choice = Integer.parseInt(scanner.nextLine());

            switch (choice) {
                case 1:
                    listAllUsers();
                    break;
                case 2:
                    registerUserUI.show();
                    break;
                case 3:
                    enableDisableUser();
                    break;
                case 0:
                    System.out.println("Returning to main menu...");
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        } while (choice != 0);
    }

    private void displayMenu() {
        System.out.println("\n=== User Management ===");
        System.out.println("1. List All Users");
        System.out.println("2. Register New User");
        System.out.println("3. Enable/Disable User");
        System.out.println("0. Back to Main Menu");
        System.out.print("Choose an option: ");
    }

    private void listAllUsers() {
        List<UserDTO> users = userManagementController.getAllUsers();

        if (users.isEmpty()) {
            System.out.println("No users found.");
            return;
        }

        System.out.println("\n=== Users List ===");
        System.out.printf("%-5s %-30s %-25s %-15s %-10s\n", "ID", "Email", "Name", "Roles", "Status");
        System.out.println("--------------------------------------------------------------------------");

        for (UserDTO user : users) {
            System.out.printf("%-5s %-30s %-25s %-15s %-10s\n",
                    user.id,
                    user.email,
                    user.name.getFullName(),
                    user.roles.toString(),
                    user.isActive ? "Enabled" : "Disabled");
        }
    }

    private void enableDisableUser() {
        listAllUsers();
        System.out.print("Enter user ID: ");
        Long userId = Long.parseLong(scanner.nextLine());

        UserDTO user = UserMapper.toDTO(userManagementController.getUserById(userId));

        System.out.println("User: " + user.name.getFullName());
        System.out.println("Current status: " + (user.isActive ? "Enabled" : "Disabled"));
        System.out.print("Do you want to " + (user.isActive ? "disable" : "enable") + " this user? (y/n): ");

        String confirm = scanner.nextLine();
        if (confirm.equalsIgnoreCase("y")) {
            boolean success = user.isActive ?
                    userManagementController.disableUser(userId) :
                    userManagementController.enableUser(userId);

            if (success) {
                System.out.println("User status updated successfully.");
            } else {
                System.out.println("Failed to update user status.");
            }
        }
    }
}