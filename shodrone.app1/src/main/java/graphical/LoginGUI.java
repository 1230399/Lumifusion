package graphical;

import domain.users.Role;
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
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import utils.NotificationService;
import utils.UnauthorizedException;

import java.io.IOException;

public class LoginGUI {

    private static final Border ERROR_BORDER = new Border(
            new BorderStroke(Color.RED, BorderStrokeStyle.SOLID, new CornerRadii(3), new BorderWidths(2)));
    private static final Border DEFAULT_BORDER = null;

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
        resetErrorIndicators();

        String emailInput = usernameField.getText().trim();
        String passwordInput = passwordField.getText();

        try {
            if (emailInput.isEmpty() || passwordInput.isEmpty()) {
                showError("Email and Password are required");
                return;
            }

            Email email;
            try {
                email = new Email(emailInput, false);
            } catch (IllegalArgumentException e) {
                usernameField.setBorder(ERROR_BORDER);
                showError("Invalid email format");
                return;
            }

            boolean success = GlobalGUIController.getAuthController().login(email, passwordInput);

            if (success) {
                redirectToRoleMenu();
            } else {
                // Check if email exists
                if (GlobalGUIController.getAuthController().emailExists(email)) {
                    usernameField.setBorder(ERROR_BORDER);
                    showError("Email not found");
                } else if ((!GlobalGUIController.getAuthController().isActive(email))) {
                    usernameField.setBorder(ERROR_BORDER);
                    passwordField.setBorder(ERROR_BORDER);
                    showError("User is not active");
                } else {
                    passwordField.setBorder(ERROR_BORDER);
                    showError("Incorrect password");
                }
            }

        } catch (Exception e) {
            showError("Unexpected error occurred.");
            e.printStackTrace();
        }
    }

    private void resetErrorIndicators() {
        usernameField.setBorder(DEFAULT_BORDER);
        passwordField.setBorder(DEFAULT_BORDER);
    }

    private void showError(String message) {
        NotificationService.error(message);
    }

    private void redirectToRoleMenu() throws IOException, UnauthorizedException {
        var user = GlobalGUIController.getAuthController().getCurrentUser();

        if (user == null) {
            showError("User not authenticated.");
            return;
        }

        if (user.hasRole(Role.ADMIN)) {
            GlobalGUIController.changeScene(FileLocs.MAIN);
        } else if (user.hasRole(Role.CRM_MANAGER) || user.hasRole(Role.CRM_COLLABORATOR)) {
            GlobalGUIController.changeScene(FileLocs.CUSTOMERS);
        } else {
            GlobalGUIController.changeScene(FileLocs.MAIN);
        }
    }
}
