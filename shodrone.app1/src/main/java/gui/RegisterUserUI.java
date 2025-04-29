package gui;


import controller.RegisterUserController;
import domain.users.Role;
import domain.valueObjects.Email;
import domain.valueObjects.Name;
import domain.valueObjects.Password;
import domain.valueObjects.PhoneNumber;
import domainDTO.UserDTO;

import java.util.Scanner;

public class RegisterUserUI {
    private final RegisterUserController controller;
    private final Scanner scanner;

    public RegisterUserUI(RegisterUserController controller) {
        this.controller = controller;
        this.scanner = new Scanner(System.in);
    }

    public void show() {
        System.out.println("\n=== Register New User ===");


        try {
            UserDTO userDTO = collectUserData();

            selectUserRoles(userDTO);

            boolean success = controller.registerUser(userDTO);

            if (success) {
                System.out.println("User registered successfully!");
            } else {
                System.out.println("Failed to register user. Please try again.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("An unexpected error occurred: " + e.getMessage());
        }
    }

    private UserDTO collectUserData() {
        Email emailValidator = null;
        Password passwordValidator = null;
        Name name = null;
        PhoneNumber phoneNumberValidator = null;

        while (emailValidator == null) {
            try {
                System.out.print("Email: ");
                String email = scanner.nextLine();
                emailValidator = new Email(email);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid email address: " + e.getMessage());
                System.out.println("Please try again.");
            }
        }

        while (passwordValidator == null) {
            try {
                System.out.print("Password: ");
                String password = scanner.nextLine();
                passwordValidator = new Password(password);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid password: " + e.getMessage());
                System.out.println("Please try again.");
            }
        }

        while (name == null) {
            try {
                System.out.print("First Name: ");
                String firstName = scanner.nextLine();

                System.out.print("Last Name: ");
                String lastName = scanner.nextLine();

                name = new Name(firstName, lastName);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid name: " + e.getMessage());
                System.out.println("Please try again.");
            }
        }

        while (phoneNumberValidator == null) {
            try {
                System.out.print("Phone Number: ");
                String phoneNumber = scanner.nextLine();
                phoneNumberValidator = new PhoneNumber(phoneNumber);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid phone number: " + e.getMessage());
                System.out.println("Please try again.");
            }
        }

        return controller.createDto(emailValidator, passwordValidator, name, phoneNumberValidator, true);
    }

    private void selectUserRoles(UserDTO userDTO) {
        System.out.println("\nSelect user roles:");
        System.out.println("1. Admin");
        System.out.println("2. CRM Manager");
        System.out.println("3. CRM Collaborator");
        System.out.println("4. Show Designer");
        System.out.println("5. Drone Tech");
        System.out.println("6. Customer");
        System.out.println("0. Finish selecting roles");

        int choice;
        do {
            System.out.print("\nSelect a role (0 to finish): ");
            choice = Integer.parseInt(scanner.nextLine());

            switch (choice) {
                case 1:
                    userDTO.addRole(Role.ADMIN);
                    System.out.println("Admin role added.");
                    break;
                case 2:
                    userDTO.addRole(Role.CRM_MANAGER);
                    System.out.println("CRM Manager role added.");
                    break;
                case 3:
                    userDTO.addRole(Role.CRM_COLLABORATOR);
                    System.out.println("CRM Collaborator role added.");
                    break;
                case 4:
                    userDTO.addRole(Role.SHOW_DESIGNER);
                    System.out.println("Show Designer role added.");
                    break;
                case 5:
                    userDTO.addRole(Role.DRONE_TECH);
                    System.out.println("Drone Tech role added.");
                    break;
                case 6:
                    userDTO.addRole(Role.CUSTOMER);
                    System.out.println("Customer role added.");
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        } while (choice != 0);

        if (userDTO.roles.isEmpty()) {
            System.out.println("Warning: No roles selected. Adding default Customer role.");
            userDTO.addRole(Role.CUSTOMER);
        }
    }
}
