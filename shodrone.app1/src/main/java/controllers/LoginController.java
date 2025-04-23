package controllers;

import domain._Users_.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import services.AuthenticationService;
import ui.MainMenuUI;

@Controller
public class LoginController {

    private final AuthenticationService authenticationService;
    private final MainMenuUI mainMenuUI;


    @Autowired
    public LoginController(AuthenticationService authenticationService, MainMenuUI menu) {
        this.authenticationService = authenticationService;
        this.mainMenuUI = menu;
    }

    public void authenticateLogin(String email, String password) {
        try {
            User user = authenticationService.authenticate(email, password);
            System.out.println("\n✅ Login successful!");
            System.out.println("User: " + user.getName().getFullName());
            System.out.println("Role: " + user.getRoles());
        } catch (BadCredentialsException | UsernameNotFoundException e) {
            System.out.println("\n❌ Login failed: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("\n❌ Login failed:: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void checkCurrentUser() {
        User currentUser = authenticationService.getCurrentUser();

        if (currentUser != null) {
            System.out.println("\n--- Current User ---");
            System.out.println("Name: " + currentUser.getName().getFullName());
            System.out.println("Email: " + currentUser.getEmail().getValue());
            System.out.println("Role: " + currentUser.getRoles());
            System.out.println("Status: " + (currentUser.isEnabled() ? "Active" : "Inactive"));
        } else {
            System.out.println("\n❌ None user is currently logged in");
        }
    }

    public void handleLogout() {
        User currentUser = authenticationService.getCurrentUser();

        if (currentUser != null) {
            authenticationService.logout();
            System.out.println("\n✅ Logout successful!");
        } else {
            System.out.println("\n❌ None user is currently logged in");
        }
    }

    public void showMainMenu() {
        mainMenuUI.show();
    }
}
