package gui;


import controller.UserManagementController;
import domain.users.Role;
import domainDTO.UserDTO;
import domainDTO.mapper.UserMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class UserManagementUI {
    private final UserManagementController userManagementController;
    private final Scanner scanner;

    public UserManagementUI() {
        this.userManagementController = new UserManagementController();
        this.scanner = new Scanner(System.in);
    }

    public void show() {

        int choice;
        do {
            displayMenu();
            choice = Integer.parseInt(scanner.nextLine());

            switch (choice) {
                case 1:
                    listAllUsers();
                    break;
                case 2:
                    registerUser();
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

        System.out.println("\n=== Filter Options ===");
        System.out.println("1. Show All Users");
        System.out.println("2. Sort by Status (Enabled/Disabled)");
        System.out.println("3. Show Only Enabled Users");
        System.out.println("4. Show Only Disabled Users");
        System.out.println("5. Filter by Name");
        System.out.println("6. Filter by Email");
        System.out.println("7. Filter by Role");
        System.out.print("Choose an option: ");

        int choice = Integer.parseInt(scanner.nextLine());
        List<UserDTO> filteredUsers = new ArrayList<>();

        switch (choice) {
            case 1:
                showUsers(users);
                break;
            case 2:
                List<UserDTO> enabledFirst = new ArrayList<>();
                List<UserDTO> disabledFirst = new ArrayList<>();
                for (UserDTO user : users) {
                    if (user.isActive) {
                        enabledFirst.add(user);
                    } else {
                        disabledFirst.add(user);
                    }
                }
                enabledFirst.addAll(disabledFirst);
                showUsers(enabledFirst);
                break;
            case 3:
                filteredUsers = userManagementController.filterByStatus(true);
                showUsers(filteredUsers);
                break;
            case 4:
                filteredUsers = userManagementController.filterByStatus(false);

                showUsers(filteredUsers);
                break;
            case 5:
                System.out.print("Enter name to filter: ");
                String nameFilter = scanner.nextLine().toLowerCase();
                filteredUsers = userManagementController.filterByName(nameFilter);
                showUsers(filteredUsers);
                break;
            case 6:
                System.out.print("Enter email to filter: ");
                String emailFilter = scanner.nextLine().toLowerCase();
                filteredUsers = userManagementController.filterByEmail(emailFilter);
                showUsers(filteredUsers);
                break;
            case 7:
                System.out.println("\nAvailable Roles:");
                int count = 1;
                for (Role role : Role.values()) {
                    System.out.println("- "+count+ ": " + role);
                    count++;
                }
                int roleChoice = Integer.parseInt(scanner.nextLine());
                Role selectedRole = Role.values()[roleChoice - 1];
                filteredUsers = userManagementController.filterByRole(selectedRole);

                showUsers(filteredUsers);
                break;            default:
                System.out.println("Invalid option.");
                showUsers(users);
        }
    }

    private void showUsers(List<UserDTO> users) {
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
        showUsers(userManagementController.getAllUsers());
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

    private void registerUser() {
        System.out.println("\n=== Register New User ===");
        System.out.println("Enter user details:\n");

        System.out.print("Email: ");
        String email = scanner.nextLine();

        System.out.print("Password: ");
        String password = scanner.nextLine();

        System.out.print("First Name: ");
        String firstName = scanner.nextLine();

        System.out.print("Last Name: ");
        String lastName = scanner.nextLine();

        System.out.print("Phone Number: ");
        String phoneNumber = scanner.nextLine();

        List<Role> roles = selectUserRoles();

        System.out.println("\nPlease confirm the following details:");
        System.out.println("Email: " + email);
        System.out.println("First Name: " + firstName);
        System.out.println("Last Name: " + lastName);
        System.out.println("Phone Number: " + phoneNumber);
        System.out.println("Roles: " + roles);

        System.out.print("\nConfirm registration? (y/n): ");
        String confirm = scanner.nextLine();

        if (confirm.equalsIgnoreCase("y")) {
            boolean success = userManagementController.createUser(password, email, firstName, lastName, phoneNumber, roles);
            if (success) {
                System.out.println("User registered successfully.");
            } else {
                System.out.println("Failed to register user.");
            }
        } else {
            System.out.println("Registration cancelled. Returning to main menu.");
        }
    }

    private List<Role> selectUserRoles() {
        System.out.println("\nSelect user roles:");
        System.out.println("1. Admin");
        System.out.println("2. CRM Manager");
        System.out.println("3. CRM Collaborator");
        System.out.println("4. Show Designer");
        System.out.println("5. Drone Tech");
        System.out.println("6. Customer");
        System.out.println("0. Finish selecting roles");

        int choice;
        List<Role> roles = new ArrayList<>();
        do {
            System.out.print("\nSelect a role (0 to finish): ");
            choice = Integer.parseInt(scanner.nextLine());

            switch (choice) {
                case 1:
                    roles.add(Role.ADMIN);
                    break;
                case 2:
                    roles.add(Role.CRM_MANAGER);
                    break;
                case 3:
                    roles.add(Role.CRM_COLLABORATOR);
                    break;
                case 4:
                    roles.add(Role.SHOW_DESIGNER);
                    break;
                case 5:
                    roles.add(Role.DRONE_TECH);
                    break;
                case 6:
                    roles.add(Role.CUSTOMER);
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        } while (choice != 0);

        if (roles.isEmpty()) {
            System.out.println("Warning: No roles selected. Adding default Customer role.");
            roles.add(Role.CUSTOMER);
        }
        return roles;
    }
}