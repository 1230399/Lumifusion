package gui;

import gui.master.FileLocs;
import gui.master.GlobalGUIController;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;

public class LoginGUI {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    @FXML
    void handleUsernameFieldKeyPressed(ActionEvent event) {

    }

    @FXML
    void handlePasswordFieldKeyPressed(ActionEvent event) {

    }

    @FXML
    void handleLoginButtonAction(ActionEvent event) {
        try {
            GlobalGUIController.changeScene(FileLocs.MAIN);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
