package gui;

import domain.users.Role;
import domain.valueObjects.Email;
import domain.valueObjects.Password;
import gui.master.FileLocs;
import gui.master.GlobalGUIController;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import utils.UnauthorizedException;

import java.io.IOException;

public class LoginGUI {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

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

        String emailInput = usernameField.getText();
        String passwordInput = passwordField.getText();

        errorLabel.setText("");

        try {
            if (emailInput.isEmpty() || passwordInput.isEmpty()) {
                errorLabel.setText("Email and Password are required");
                return;
            }

            Email email = new Email(emailInput);

            boolean success = GlobalGUIController.getAuthController().login(email, passwordInput);

            if (success) {
                redirectToRoleMenu();
            } else {
                errorLabel.setText("Invalid credentials.");
            }

        } catch (IllegalArgumentException e) {
            errorLabel.setText("Erro: " + e.getMessage());
        } catch (Exception e) {
            errorLabel.setText("Erro inesperado.");
            e.printStackTrace();
        }
    }

    private void redirectToRoleMenu() throws IOException, UnauthorizedException {
        var user = GlobalGUIController.getAuthController().getCurrentUser();

        if (user == null) {
            errorLabel.setText("User not authenticated.");
            return;
        }

        if (user.hasRole(Role.ADMIN)) {
            GlobalGUIController.changeScene(FileLocs.USERS);
        } else if (user.hasRole(Role.CRM_MANAGER) || user.hasRole(Role.CRM_COLLABORATOR)) {
            GlobalGUIController.changeScene(FileLocs.CUSTOMERS);
        } else {
            GlobalGUIController.changeScene(FileLocs.MAIN);
        }
    }

}
