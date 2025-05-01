package gui;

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
import utils.NotificationService;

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
    void handlePasswordFieldKeyPressed(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            handleLoginButtonAction(new ActionEvent());
        }
    }


    @FXML
    void handleLoginButtonAction(ActionEvent event) {
        //Mensagens em inglês, não pode haver conexão com o GlobalGUIController
        /*
        String emailInput = usernameField.getText();
        String passwordInput = passwordField.getText();

        errorLabel.setText("");

        try {
            if (emailInput.isEmpty() || passwordInput.isEmpty()) {
                errorLabel.setText("Email e senha são obrigatórios.");
                return;
            }

            Email email = new Email(emailInput);
            Password password = new Password(passwordInput);

            boolean success = GlobalGUIController.getAuthController().login(email, password);

            if (success) {
                redirectToRoleMenu();
            } else {
                errorLabel.setText("Credenciais inválidas.");
            }

        } catch (IllegalArgumentException e) {
            errorLabel.setText("Erro: " + e.getMessage());
        } catch (Exception e) {
            errorLabel.setText("Erro inesperado.");
            e.printStackTrace();
        }

         */
        NotificationService.info("Login Button pressed");
        NotificationService.warning("Login Button pressed");
        NotificationService.error("Login Button pressed");
    }
    /*
    private void redirectToRoleMenu() throws IOException {
        var user = GlobalGUIController.getAuthController().getCurrentUser();

        if (user == null) {
            errorLabel.setText("Usuário não autenticado.");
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
     */

}
