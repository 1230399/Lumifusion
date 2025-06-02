package graphical;

import controller.UserManagementController;
import domain.users.Role;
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


        // Configure tooltips for fields
        setupTooltips();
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

    @FXML
    private void handleCancelAction() {
        Stage stage = (Stage) nameField.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void handleSaveUserAction() {
        try {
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
            }

        } catch (Exception e) {
            NotificationService.info("Error: " + e.getMessage());
        }
    }

    private void closeWindow() {
        Stage stage = (Stage) nameField.getScene().getWindow();
        stage.close();
    }
}