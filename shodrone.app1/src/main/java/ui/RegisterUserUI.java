package ui;



import controllers.RegisterUserController;
import domain.Email;
import domain.Name;
import domain.Password;
import domain.PhoneNumber;
import domain._Users_.Role;
import dto.UserDTO;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Scanner;

public class RegisterUserUI {
    private final RegisterUserController controller;
    private final PasswordEncoder passwordEncoder;
    private final Scanner scanner;

    public RegisterUserUI(RegisterUserController controller, PasswordEncoder passwordEncoder) {
        this.controller = controller;
        this.passwordEncoder = passwordEncoder;
        this.scanner = new Scanner(System.in);
    }

    public void show() {
        System.out.println("\n=== Register New User ===");

        if (controller.isAuthorizedToRegisterUsers()) {
            System.out.println("You don't have permission to register new users.");
            return;
        }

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
        System.out.print("Email: ");
        String email = scanner.nextLine();
        Email emailValidator = new Email(email);

        System.out.print("Password: ");
        String passwordNotEncoded = scanner.nextLine();
        String password = passwordEncoder.encode(passwordNotEncoded);
        Password passwordValidator = new Password(password,true);

        System.out.print("First Name: ");
        String firstName = scanner.nextLine();

        System.out.print("Last Name: ");
        String lastName = scanner.nextLine();

        Name name = new Name(firstName, lastName);

        System.out.print("Phone Number: ");
        String phoneNumber = scanner.nextLine();
        PhoneNumber phoneNumberValidator = new PhoneNumber(phoneNumber);



        return controller.createDto(emailValidator, passwordValidator,name, phoneNumberValidator, true);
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
