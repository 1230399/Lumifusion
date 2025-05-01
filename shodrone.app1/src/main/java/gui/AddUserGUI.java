package gui;

import controller.UserManagementController;
import domain.users.Role;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;
import utils.NotificationService;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class AddUserGUI implements Initializable {

    @FXML
    private TextField nameField;

    @FXML
    private TextField surnameField;

    @FXML
    private TextField emailField;

    @FXML
    private TextField phoneField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private ComboBox<Role> roleComboBox;

    @FXML
    private CheckBox enabledCheckBox;

    @FXML
    private Label errorLabel;

    private UserManagementController userController;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        userController = new UserManagementController();

        // Populate role ComboBox with all available roles
        roleComboBox.setItems(FXCollections.observableArrayList(Role.values()));

        // Set the checkbox as selected by default
        enabledCheckBox.setSelected(true);

        // Clear error message
        errorLabel.setVisible(false);
    }

    @FXML
    private void handleCancelAction() {
        // Close the current window
        Stage stage = (Stage) nameField.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void handleSaveUserAction() {
        try {
            // Validate mandatory fields
            if (nameField.getText().trim().isEmpty() ||
                emailField.getText().trim().isEmpty() ||
                passwordField.getText().isEmpty() ||
                roleComboBox.getValue() == null) {

                errorLabel.setText("Please fill all required fields");
                errorLabel.setVisible(true);
                return;
            }

            String name = nameField.getText().trim();
            String surname = surnameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String password = passwordField.getText();

            // Create a list with the selected role
            List<Role> roles = new ArrayList<>();
            roles.add(roleComboBox.getValue());

            // Create the user
            boolean success = userController.createUser(password, email, name, surname, phone, roles);

            if (success) {
                NotificationService.info("User created successfully");
                closeWindow();
            } else {
                errorLabel.setText("Failed to create user");
                errorLabel.setVisible(true);
            }

        } catch (Exception e) {
            errorLabel.setText("Error: " + e.getMessage());
            errorLabel.setVisible(true);
        }
    }

    private void closeWindow() {
        Stage stage = (Stage) nameField.getScene().getWindow();
        stage.close();
    }
}