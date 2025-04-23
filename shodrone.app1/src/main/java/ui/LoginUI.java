package ui;

import controllers.LoginController;
import org.springframework.context.annotation.Bean;
import services.AuthenticationService;

import java.util.Scanner;

public class LoginUI {

    private final LoginController controller;
    private final AuthenticationService authenticationService;
    private boolean exit = false;

    public LoginUI(LoginController controller, AuthenticationService authenticationService) {
        this.controller = controller;
        this.authenticationService = authenticationService;
    }

    @Bean
    public void showCommandMenu() {
        Scanner scanner = new Scanner(System.in);

        System.out.println("\n============================================");
        System.out.println("=== LumiFusion Authentication System ===");
        System.out.println("============================================\n");

        while (!exit) {
            if (authenticationService.getCurrentUser() == null) {
                showLoginMenu(scanner);
            } else {
                showLoggedInMenu(scanner);
            }
        }
    }

    private void showLoginMenu(Scanner scanner) {
        System.out.println("\nChoose an option:");
        System.out.println("1. Login");
        System.out.println("0. Exit");
        System.out.print("\nOption: ");

        String option = scanner.nextLine();
        switch (option) {
            case "1":
                handleLogin(scanner);
                break;
            case "0":
                exit = true;
                System.out.println("Leaving the system. Goodbye!");
                break;
            default:
                System.out.println("Wrong option. Please try again.");
        }
    }

    private void handleLogin(Scanner scanner) {
        System.out.println("\n--- Login ---");
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();
        controller.authenticateLogin(email, password);
    }

    private void showLoggedInMenu(Scanner scanner) {
        System.out.println("\nChoose an option:");
        System.out.println("1. Check Current User");
        System.out.println("2. Menu");
        System.out.println("3. Logout");
        System.out.println("0. Exit");
        System.out.print("\nOption: ");

        String option = scanner.nextLine();
        switch (option) {
            case "1":
                controller.checkCurrentUser();
                break;
            case "2":
                controller.showMainMenu();
                break;
            case "3":
                controller.handleLogout();
                break;
            case "0":
                exit = true;
                System.out.println("Leaving the system. Goodbye!");
                break;
            default:
                System.out.println("Wrong option. Please try again.");
        }
    }
}