package gui;

import controller.AuthController;
import domain.users.Role;
import domain.valueObjects.Email;
import domain.valueObjects.Password;
import repository.UserRepository;
import utils.UnauthorizedException;
import java.util.Scanner;

/**
 * Main menu UI that performs login and shows role-specific menus
 */
public class MenuUI {

    private final AuthController authController;
    private final Scanner reader;
    private boolean exit = false;

    public MenuUI(UserRepository userRepository) {
        this.authController = new AuthController(userRepository);
        this.reader = new Scanner(System.in);
    }

    /**
     * Run the application
     */
    public void run() {
        while (!exit) {
            if (!authController.isAuthenticated()) {
                if (!doLogin()) {
                    exit = confirmExit();
                    if (exit) break;
                }
            } else {
                showMenuBasedOnRole();
            }
        }

        System.out.println("\nApplication terminated. Goodbye!");
    }

    /**
     * Show login UI and process authentication
     * @return true if login was successful
     */
    private boolean doLogin() {
        System.out.println("\n=== Login ===");

        try {
            // Get user email
            String emailStr = readInput("Email: ", false);
            if (emailStr == null || emailStr.trim().isEmpty()) {
                System.out.println("Email cannot be empty. Login cancelled.");
                return false;
            }

            // Get user password
            String passwordStr = readInput("Password: ", true);
            if (passwordStr == null || passwordStr.trim().isEmpty()) {
                System.out.println("Password cannot be empty. Login cancelled.");
                return false;
            }

            // Create Email and Password value objects
            Email email = new Email(emailStr);
            Password password = new Password(passwordStr);


            // Attempt login
            boolean success = authController.login(email, password);

            if (success) {
                System.out.println("Login successful!");
                showCurrentUser();
                return true;
            } else {
                System.out.println("Invalid credentials. Please try again.");
                return false;
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Display the current user information
     */
    private void showCurrentUser() {
        if (authController.isAuthenticated()) {
            try {
                System.out.println("Currently logged in as: " +
                    authController.getCurrentUser().getEmail());
                System.out.println("Roles: " + authController.getCurrentUser().getRoles());
            } catch (Exception e) {
                System.out.println("Error retrieving user information.");
            }
        } else {
            System.out.println("No user is currently logged in.");
        }
    }

    /**
     * Logout the current user
     */
    private void logout() {
        if (authController.isAuthenticated()) {
            authController.logout();
            System.out.println("Logout successful.");
        } else {
            System.out.println("No user is currently logged in.");
        }
    }

    /**
     * Display and handle main menu options based on user roles
     */
    private void showMenuBasedOnRole() {
        try {
            System.out.println("\n=== Main Menu ===");

            // Always show these options
            System.out.println("1. View Profile");
            System.out.println("2. Logout");

            // Role-specific options
            int optionCount = 2;

            // Admin can access user management
            if (authController.hasRole(Role.ADMIN)) {
                optionCount++;
                System.out.println(optionCount + ". User Management");
            }

            // CRM roles can access customer management
            if (authController.hasRole(Role.CRM_MANAGER) ||
                authController.hasRole(Role.CRM_COLLABORATOR)) {
                optionCount++;
                System.out.println(optionCount + ". Customer Management");
            }

            // Add more role-specific menu options here
            // e.g., for SHOW_DESIGNER, DRONE_TECH, etc.

            // Exit option
            System.out.println("0. Exit Application");

            // Get user choice
            int choice = readIntegerInput("Select an option: ");
            handleMenuOption(choice, optionCount);

        } catch (UnauthorizedException e) {
            System.out.println("Authorization error: " + e.getMessage());
            logout(); // Force logout on authorization issues
        }
    }

    /**
     * Handle the selected menu option
     *
     * @param choice The selected option
     * @param optionCount Total number of dynamic options
     */
    private void handleMenuOption(int choice, int optionCount) throws UnauthorizedException {
        switch (choice) {
            case 0:
                exit = confirmExit();
                break;
            case 1:
                showUserProfile();
                break;
            case 2:
                logout();
                break;
            default:
                // Handle role-specific options
                handleRoleSpecificOptions(choice, optionCount);
                break;
        }
    }

    /**
     * Handle role-specific menu options
     *
     * @param choice The selected option
     * @param optionCount Total number of options
     */
    private void handleRoleSpecificOptions(int choice, int optionCount) throws UnauthorizedException {
        int baseOption = 2; // Starting from option 3 (after View Profile and Logout)

        // Admin - User Management
        if (authController.hasRole(Role.ADMIN)) {
            baseOption++;
            if (choice == baseOption) {
                openUserManagement();
                return;
            }
        }

        // CRM roles - Customer Management
        if (authController.hasRole(Role.CRM_MANAGER) ||
            authController.hasRole(Role.CRM_COLLABORATOR)) {
            baseOption++;
            if (choice == baseOption) {
                openCustomerManagement();
                return;
            }
        }

        // Add more role-specific handlers here

        // If we get here, it's an invalid option
        if (choice > optionCount || choice < 0) {
            System.out.println("Invalid option. Please try again.");
        }
    }

    /**
     * Show user profile information
     */
    private void showUserProfile() throws UnauthorizedException {
        System.out.println("\n=== User Profile ===");
        if (authController.isAuthenticated()) {
            System.out.println("User Information:");
            System.out.println("Email: " + authController.getCurrentUser().getEmail());
            System.out.println("Roles: " + authController.getCurrentUser().getRoles());
            // Add more user information if needed

            waitForKey();
        } else {
            System.out.println("No user is currently logged in.");
        }
    }

    /**
     * Open the user management UI
     */
    private void openUserManagement() throws UnauthorizedException {
        authController.ensurePermission(Role.ADMIN);
        UserManagementUI userManagementUI = new UserManagementUI();
        userManagementUI.show();
    }

    /**
     * Open the customer management UI
     */
    private void openCustomerManagement() throws UnauthorizedException {
        authController.ensurePermission(Role.CRM_MANAGER, Role.CRM_COLLABORATOR);
        CustomersUI customersUI = new CustomersUI();
        customersUI.run();
    }

    /**
     * Confirm if the user wants to exit the application
     *
     * @return true if the user confirms exit
     */
    private boolean confirmExit() {
        String response = readInput("Are you sure you want to exit? (y/n): ", false);
        return response != null && response.toLowerCase().startsWith("y");
    }

    /**
     * Generic method to read input from console
     *
     * @param prompt The message to display to the user
     * @param isPassword Whether the input is a password
     * @return The entered string or null if an error occurs
     */
    private String readInput(String prompt, boolean isPassword) {
        System.out.print(prompt);
        return reader.nextLine();
    }

    /**
     * Read an integer from console
     *
     * @param prompt The message to display to the user
     * @return The entered integer
     */
    private int readIntegerInput(String prompt) {
        while (true) {
            try {
                String input = readInput(prompt, false);
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }

    /**
     * Wait for user to press Enter key
     */
    private void waitForKey() {
        System.out.println("\nPress enter to continue...");
        reader.nextLine();
    }
}