package graphical;

import domain.users.Role;
import domain.users.User;
import domain.valueObjects.Email;
import graphical.master.FileLocs;
import graphical.master.GlobalGUIController;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import utils.NotificationService;
import utils.UnauthorizedException;

import java.io.IOException;

public class LoginGUI {
    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField visiblePasswordField;

    @FXML
    private CheckBox showPasswordCheckBox;

    @FXML
    public void initialize() {
        visiblePasswordField.setManaged(false);
        visiblePasswordField.setVisible(false);

        visiblePasswordField.textProperty().bindBidirectional(passwordField.textProperty());

        showPasswordCheckBox.selectedProperty().addListener((obs, wasSelected, isSelected) -> {
            if (isSelected) {
                visiblePasswordField.setManaged(true);
                visiblePasswordField.setVisible(true);
                passwordField.setManaged(false);
                passwordField.setVisible(false);
            } else {
                visiblePasswordField.setManaged(false);
                visiblePasswordField.setVisible(false);
                passwordField.setManaged(true);
                passwordField.setVisible(true);
            }
        });
    }


    @FXML
    void handleUsernameFieldKeyPressed(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            passwordField.requestFocus();
        }
    }

    @FXML
    void handlePasswordFieldKeyPressed(KeyEvent event) throws IOException {
        if (event.getCode() == KeyCode.ENTER) {
            handleLoginButtonAction(new ActionEvent());
        }
    }

    @FXML
    void handleLoginButtonAction(ActionEvent event) throws IOException {
        String emailInput = usernameField.getText().trim();
        String passwordInput = passwordField.getText();

        try {
            if (emailInput.isEmpty() || passwordInput.isEmpty()) {
                NotificationService.error("Email and Password are required.");
                return;
            }

            Email email;
            try {
                email = new Email(emailInput, false);
            } catch (IllegalArgumentException e) {
                NotificationService.error("Invalid email format.");
                return;
            }

            boolean success = GlobalGUIController.getAuthController().login(email, passwordInput);

            if (success) {
                redirectToRoleMenu();
            } else {
                // Check if email exists
                if (GlobalGUIController.getAuthController().emailExists(email)) {
                    NotificationService.error("Email not found.");
                } else if ((!GlobalGUIController.getAuthController().isActive(email))) {
                    NotificationService.error("User is not active. Please contact the administrator.");
                } else {
                    NotificationService.error("Incorrect password.");
                }
            }

        } catch (Exception e) {
            NotificationService.error("Unexpected error occurred.");
            e.printStackTrace();
        }
    }

    private void redirectToRoleMenu() throws IOException, UnauthorizedException {
        User user = GlobalGUIController.getAuthController().getCurrentUser();

        if (user == null) {
            NotificationService.error("User not authenticated.");
            return;
        }

        if (user.hasRole(Role.ADMIN)) {
            GlobalGUIController.changeScene(FileLocs.MAIN);
        } else {
            GlobalGUIController.changeScene(FileLocs.MAIN);
        }
    }
}
