package graphical;

import controller.UserManagementController;
import domain.users.Role;
import domain.valueObjects.Email;
import domain.valueObjects.Name;
import domain.valueObjects.Password;
import domain.valueObjects.PhoneNumber;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import utils.NotificationService;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class AddUserGUI implements Initializable {

    private static final Border ERROR_BORDER = new Border(
            new BorderStroke(Color.RED, BorderStrokeStyle.SOLID, new CornerRadii(3), new BorderWidths(2)));
    private static final Border DEFAULT_BORDER = null;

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
    private Label errorLabel;

    @FXML
    private Label nameInfoLabel;

    @FXML
    private Label surnameInfoLabel;

    @FXML
    private Label emailInfoLabel;

    @FXML
    private Label phoneInfoLabel;

    @FXML
    private Label passwordInfoLabel;

    private UserManagementController userController;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        userController = new UserManagementController();

        // Populate role ComboBox with all available roles
        roleComboBox.setItems(FXCollections.observableArrayList(Role.values()));

        // Clear error message
        errorLabel.setVisible(false);

        // Configure tooltips for fields
        setupTooltips();

        // Add listeners for real-time validation
        setupValidationListeners();
    }

    private void setupTooltips() {
        // Configure tooltip for name field
        Tooltip nameTooltip = new Tooltip("Name must:\n" +
                "- Have at least 2 characters\n" +
                "- Contain only letters, apostrophes, hyphens or spaces\n" +
                "- Not exceed 50 characters");
        nameTooltip.setShowDelay(javafx.util.Duration.millis(300));
        nameTooltip.setStyle("-fx-font-size: 12px;");

        // Configure tooltip for surname field
        Tooltip surnameTooltip = new Tooltip("Surname must:\n" +
                "- Have at least 2 characters\n" +
                "- Contain only letters, apostrophes, hyphens or spaces\n" +
                "- Not exceed 50 characters");
        surnameTooltip.setShowDelay(javafx.util.Duration.millis(300));
        surnameTooltip.setStyle("-fx-font-size: 12px;");

        // Configure tooltip for email field
        Tooltip emailTooltip = new Tooltip("Email must:\n" +
                "- Follow the format example@domain.com\n" +
                "- Contain the @ symbol\n" +
                "- Corporate emails must use: shodrone.com");
        emailTooltip.setShowDelay(javafx.util.Duration.millis(300));
        emailTooltip.setStyle("-fx-font-size: 12px;");

        // Configure tooltip for phone field
        Tooltip phoneTooltip = new Tooltip("Phone must:\n" +
                "- Country code must start with + followed by 1-4 digits\n" +
                "- Number must have between 6 and 15 digits\n" +
                "- Can contain spaces, hyphens or parentheses\n" +
                "- Default code is +351 if not specified");
        phoneTooltip.setShowDelay(javafx.util.Duration.millis(300));
        phoneTooltip.setStyle("-fx-font-size: 12px;");

        // Configure tooltip for password field
        Tooltip passwordTooltip = new Tooltip("Password must contain:\n" +
                "- At least 8 characters\n" +
                "- At least one uppercase letter\n" +
                "- At least one lowercase letter\n" +
                "- At least one number\n" +
                "- At least one special character");
        passwordTooltip.setShowDelay(javafx.util.Duration.millis(300));
        passwordTooltip.setStyle("-fx-font-size: 12px;");

        // Apply tooltips to fields if info labels exist
        if (nameInfoLabel != null) {
            Tooltip.install(nameInfoLabel, nameTooltip);
        } else {
            Tooltip.install(nameField, nameTooltip);
        }

        if (surnameInfoLabel != null) {
            Tooltip.install(surnameInfoLabel, surnameTooltip);
        } else {
            Tooltip.install(surnameField, surnameTooltip);
        }

        if (emailInfoLabel != null) {
            Tooltip.install(emailInfoLabel, emailTooltip);
        } else {
            Tooltip.install(emailField, emailTooltip);
        }

        if (phoneInfoLabel != null) {
            Tooltip.install(phoneInfoLabel, phoneTooltip);
        } else {
            Tooltip.install(phoneField, phoneTooltip);
        }

        if (passwordInfoLabel != null) {
            Tooltip.install(passwordInfoLabel, passwordTooltip);
        } else {
            Tooltip.install(passwordField, passwordTooltip);
        }
    }

    private void setupValidationListeners() {
        // Validate name field
        nameField.textProperty().addListener((observable, oldValue, newValue) -> {
            validateNameField();
        });

        // Validate surname field
        surnameField.textProperty().addListener((observable, oldValue, newValue) -> {
            validateSurnameField();
        });

        // Validate email field
        emailField.textProperty().addListener((observable, oldValue, newValue) -> {
            validateEmailField();
        });

        // Validate phone field
        phoneField.textProperty().addListener((observable, oldValue, newValue) -> {
            validatePhoneField();
        });

        // Validate password field
        passwordField.textProperty().addListener((observable, oldValue, newValue) -> {
            validatePasswordField();
        });
    }

    private boolean validateNameField() {
        try {
            String firstName = nameField.getText().trim();
            if (firstName.isEmpty()) {
                nameField.setBorder(ERROR_BORDER);
                return false;
            }

            new Name(firstName, "Placeholder");
            nameField.setBorder(DEFAULT_BORDER);
            return true;
        } catch (IllegalArgumentException e) {
            nameField.setBorder(ERROR_BORDER);
            return false;
        }
    }

    private boolean validateSurnameField() {
        try {
            String lastName = surnameField.getText().trim();
            if (lastName.isEmpty()) {
                surnameField.setBorder(ERROR_BORDER);
                return false;
            }

            new Name("Placeholder", lastName);
            surnameField.setBorder(DEFAULT_BORDER);
            return true;
        } catch (IllegalArgumentException e) {
            surnameField.setBorder(ERROR_BORDER);
            return false;
        }
    }

    private boolean validateEmailField() {
        try {
            String email = emailField.getText().trim();
            if (email.isEmpty()) {
                emailField.setBorder(ERROR_BORDER);
                return false;
            }

            new Email(email);
            emailField.setBorder(DEFAULT_BORDER);
            return true;
        } catch (IllegalArgumentException e) {
            emailField.setBorder(ERROR_BORDER);
            return false;
        }
    }

    private boolean validatePhoneField() {
        try {
            String phone = phoneField.getText().trim();
            if (phone.isEmpty()) {
                phoneField.setBorder(DEFAULT_BORDER);
                return true;
            }

            new PhoneNumber(phone);
            phoneField.setBorder(DEFAULT_BORDER);
            return true;
        } catch (IllegalArgumentException e) {
            phoneField.setBorder(ERROR_BORDER);
            return false;
        }
    }

    private boolean validatePasswordField() {
        try {
            String password = passwordField.getText();
            if (password.isEmpty()) {
                passwordField.setBorder(ERROR_BORDER);
                return false;
            }

            boolean isValid = Password.isValid(password);
            passwordField.setBorder(isValid ? DEFAULT_BORDER : ERROR_BORDER);
            return isValid;
        } catch (Exception e) {
            passwordField.setBorder(ERROR_BORDER);
            return false;
        }
    }

    private boolean validateRole() {
        boolean isValid = roleComboBox.getValue() != null;
        roleComboBox.setBorder(isValid ? DEFAULT_BORDER : ERROR_BORDER);
        return isValid;
    }

    private boolean validateAllFields() {
        boolean nameValid = validateNameField();
        boolean surnameValid = validateSurnameField();
        boolean emailValid = validateEmailField();
        boolean phoneValid = validatePhoneField();
        boolean passwordValid = validatePasswordField();
        boolean roleValid = validateRole();

        return nameValid && surnameValid && emailValid && phoneValid && passwordValid && roleValid;
    }

    @FXML
    private void handleCancelAction() {
        Stage stage = (Stage) nameField.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void handleSaveUserAction() {
        try {
            boolean allValid = true;
            StringBuilder errorMessages = new StringBuilder();

            if (!validateNameField()) {
                allValid = false;
                errorMessages.append("- Invalid name\n");
            }

            if (!validateSurnameField()) {
                allValid = false;
                errorMessages.append("- Invalid surname\n");
            }

            if (!validateEmailField()) {
                allValid = false;
                errorMessages.append("- Invalid email\n");
            }

            if (!validatePhoneField()) {
                allValid = false;
                errorMessages.append("- Invalid phone\n");
            }

            if (!validatePasswordField()) {
                allValid = false;
                errorMessages.append("- Invalid password\n");
            }

            if (!validateRole()) {
                allValid = false;
                errorMessages.append("- Role not selected\n");
            }

            if (!allValid) {
                String message = "Please correct the following errors:\n" + errorMessages.toString();
                errorLabel.setText("Please correct the fields highlighted in red");
                errorLabel.setVisible(true);
                NotificationService.info(message);
                return;
            }

            String name = nameField.getText().trim();
            String surname = surnameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String password = passwordField.getText();

            List<Role> roles = new ArrayList<>();
            roles.add(roleComboBox.getValue());

            boolean success = userController.createUser(password, email, name, surname, phone, roles);

            if (success) {
                NotificationService.info("User created successfully");
                closeWindow();
            } else {
                errorLabel.setText("Failed to create user");
                errorLabel.setVisible(true);
                NotificationService.info("Failed to create user");
            }

        } catch (Exception e) {
            errorLabel.setText("Error: " + e.getMessage());
            errorLabel.setVisible(true);
            NotificationService.info("Error: " + e.getMessage());
        }
    }

    private void closeWindow() {
        Stage stage = (Stage) nameField.getScene().getWindow();
        stage.close();
    }
}