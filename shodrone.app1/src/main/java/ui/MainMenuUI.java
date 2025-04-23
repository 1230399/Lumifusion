package ui;



import domain._Users_.Role;
import domain._Users_.User;
import services.AuthenticationService;

import java.util.Scanner;

public class MainMenuUI {
    private final AuthenticationService authenticationService;
    private final UserManagementUI userManagementUI;

    private final Scanner scanner = new Scanner(System.in);

    public MainMenuUI(AuthenticationService authenticationService,
                      UserManagementUI userManagementUI) {
        this.authenticationService = authenticationService;
        this.userManagementUI = userManagementUI;
    }

    public void show() {
        if (!authenticationService.isAuthenticated()) {
            System.out.println("You must be logged in to access the main menu.");
            return;
        }

        User currentUser = authenticationService.getCurrentUser();
        System.out.println("\nWelcome, " + currentUser.getName().getFullName() + "!");

        int choice;
        do {
            displayMenuForUser(currentUser);
            choice = Integer.parseInt(scanner.nextLine());

            if (currentUser.hasRole(Role.ADMIN)) {
                switch (choice) {
                    case 1:
                        userManagementUI.show();
                        break;
                    case 2:
                        System.out.println("System Configuration - Not implemented yet.");
                        break;
                    case 0:
                        logout();
                        break;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            } else if (currentUser.hasRole(Role.CRM_MANAGER)) {
                switch (choice) {
                    case 1:
                        System.out.println("Customer Relationship Management - Not implemented yet.");
                        break;
                    case 0:
                        logout();
                        break;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            } else if (currentUser.hasRole(Role.SHOW_DESIGNER)) {
                switch (choice) {
                    case 1:
                        System.out.println("Show Design Tools - Not implemented yet.");
                        break;
                    case 0:
                        logout();
                        break;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            } else if (currentUser.hasRole(Role.DRONE_TECH)) {
                switch (choice) {
                    case 1:
                        System.out.println("Drone Management - Not implemented yet.");
                        break;
                    case 0:
                        logout();
                        break;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            } else if (currentUser.hasRole(Role.CUSTOMER)) {
                switch (choice) {
                    case 1:
                        System.out.println("My Shows - Not implemented yet.");
                        break;
                    case 2:
                        System.out.println("My Profile - Not implemented yet.");
                        break;
                    case 0:
                        logout();
                        break;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            }
        } while (choice != 0);
    }

    private void displayMenuForUser(User user) {
        System.out.println("\n=== Main Menu ===");

        if (user.hasRole(Role.ADMIN)) {
            System.out.println("1. User Management");
            System.out.println("2. System Configuration");
        }

        if (user.hasRole(Role.CRM_MANAGER)) {
            System.out.println("1. Customer Relationship Management");
        }

        if (user.hasRole(Role.SHOW_DESIGNER)) {
            System.out.println("1. Show Design Tools");
        }

        if (user.hasRole(Role.DRONE_TECH)) {
            System.out.println("1. Drone Management");
        }

        if (user.hasRole(Role.CUSTOMER)) {
            System.out.println("1. My Shows");
            System.out.println("2. My Profile");
        }

        System.out.println("0. Logout");
        System.out.print("Choose an option: ");
    }

    private void logout() {
        authenticationService.logout();
        System.out.println("You have been logged out successfully.");
    }
}