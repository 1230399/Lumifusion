package graphical;

import controller.CustomerController;
import domain.valueObjects.Email;
import domain.valueObjects.Name;
import domain.valueObjects.Password;
import domain.valueObjects.PhoneNumber;
import domainDTO.CustomerDTO;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import utils.NotificationService;

import java.net.URL;
import java.util.ResourceBundle;

public class AddRepresentativeGUI implements Initializable {

    private final CustomerController controller = new CustomerController();
    private static CustomerDTO customer;

    public static void setCustomer(CustomerDTO customer) {
        AddRepresentativeGUI.customer = customer;
        //System.out.println("Customer set: " + (customer != null ? customer.getInternID() : "null"));
    }


    private static final Border ERROR_BORDER = new Border(
            new BorderStroke(Color.RED, BorderStrokeStyle.SOLID, new CornerRadii(3), new BorderWidths(2)));
    private static final Border DEFAULT_BORDER = null;

    @FXML
    private TextField repFirstNameField;

    @FXML
    private TextField repLastNameField;

    @FXML
    private TextField repEmailField;

    @FXML
    private TextField repPhoneField;

    @FXML
    private TextField repPositionField;

    @FXML
    private PasswordField passwordFieldRep;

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


    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTooltips();
        setupValidationListeners();
    }

    private void setupTooltips() {
        Tooltip nameTooltip = new Tooltip("Name must:\n- Have at least 2 characters\n- Contain only letters, apostrophes, hyphens or spaces\n- Not exceed 50 characters");
        Tooltip surnameTooltip = new Tooltip("Surname must:\n- Have at least 2 characters\n- Contain only letters, apostrophes, hyphens or spaces\n- Not exceed 50 characters");
        Tooltip emailTooltip = new Tooltip("Email must:\n- Follow the format example@domain.com\n- Contain the @ symbol\n- Corporate emails must use: shodrone.com");
        Tooltip phoneTooltip = new Tooltip("Phone must:\n- Start with country code (+351)\n- Number must have 6 to 15 digits\n- Can include spaces, hyphens, or parentheses");
        Tooltip passwordTooltip = new Tooltip("Password must contain:\n- At least 8 characters\n- One uppercase, one lowercase\n- One number\n- One special character");

        installTooltip(nameInfoLabel, repFirstNameField, nameTooltip);
        installTooltip(surnameInfoLabel, repLastNameField, surnameTooltip);
        installTooltip(emailInfoLabel, repEmailField, emailTooltip);
        installTooltip(phoneInfoLabel, repPhoneField, phoneTooltip);
        installTooltip(passwordInfoLabel, passwordFieldRep, passwordTooltip);
    }

    private void installTooltip(Label label, Control fallback, Tooltip tooltip) {
        tooltip.setStyle("-fx-font-size: 12px;");
        tooltip.setShowDelay(javafx.util.Duration.millis(300));
        if (label != null) {
            Tooltip.install(label, tooltip);
        } else {
            Tooltip.install(fallback, tooltip);
        }
    }

    private void setupValidationListeners() {
        repFirstNameField.textProperty().addListener((obs, oldVal, newVal) -> validateNameField());
        repLastNameField.textProperty().addListener((obs, oldVal, newVal) -> validateSurnameField());
        repEmailField.textProperty().addListener((obs, oldVal, newVal) -> validateEmailField());
        repPhoneField.textProperty().addListener((obs, oldVal, newVal) -> validatePhoneField());
        passwordFieldRep.textProperty().addListener((obs, oldVal, newVal) -> validatePasswordField());
    }

    private boolean validateNameField() {
        try {
            String name = repFirstNameField.getText().trim();
            if (name.isEmpty()) throw new IllegalArgumentException();
            new Name(name, "Placeholder");
            repFirstNameField.setBorder(DEFAULT_BORDER);
            return true;
        } catch (Exception e) {
            repFirstNameField.setBorder(ERROR_BORDER);
            return false;
        }
    }

    private boolean validateSurnameField() {
        try {
            String surname = repLastNameField.getText().trim();
            if (surname.isEmpty()) throw new IllegalArgumentException();
            new Name("Placeholder", surname);
            repLastNameField.setBorder(DEFAULT_BORDER);
            return true;
        } catch (Exception e) {
            repLastNameField.setBorder(ERROR_BORDER);
            return false;
        }
    }

    private boolean validateEmailField() {
        try {
            String email = repEmailField.getText().trim();
            if (email.isEmpty()) throw new IllegalArgumentException();
            new Email(email, false);
            repEmailField.setBorder(DEFAULT_BORDER);
            return true;
        } catch (Exception e) {
            repEmailField.setBorder(ERROR_BORDER);
            return false;
        }
    }

    private boolean validatePhoneField() {
        try {
            String phone = repPhoneField.getText().trim();
            if (phone.isEmpty()) {
                repPhoneField.setBorder(DEFAULT_BORDER);
                return true;
            }
            new PhoneNumber(phone);
            repPhoneField.setBorder(DEFAULT_BORDER);
            return true;
        } catch (Exception e) {
            repPhoneField.setBorder(ERROR_BORDER);
            return false;
        }
    }

    private boolean validatePasswordField() {
        try {
            String password = passwordFieldRep.getText();
            boolean valid = Password.isValid(password);
            passwordFieldRep.setBorder(valid ? DEFAULT_BORDER : ERROR_BORDER);
            return valid;
        } catch (Exception e) {
            passwordFieldRep.setBorder(ERROR_BORDER);
            return false;
        }
    }

    @FXML
    private void handleCancelAction() {
        ((Stage) repFirstNameField.getScene().getWindow()).close();
    }

    @FXML
    private void handleSaveAction() {
        StringBuilder errors = new StringBuilder();

        if (!validateNameField()) errors.append("- Invalid name\n");
        if (!validateSurnameField()) errors.append("- Invalid surname\n");
        if (!validateEmailField()) errors.append("- Invalid email\n");
        if (!validatePhoneField()) errors.append("- Invalid phone\n");
        if (!validatePasswordField()) errors.append("- Invalid password\n");

        if (!errors.isEmpty()) {
            NotificationService.info("Fix the following:\n" + errors);
            return;
        }

        try {
            // Verificar se customer foi definido e mostrar mensagem de erro se não foi
            if (customer == null) {
                NotificationService.error("No customer selected. Cannot add representative.");
                return;
            }

            if (controller.verifyEmail(repEmailField.getText())) {
                emailInfoLabel.setBorder(ERROR_BORDER);
                NotificationService.error("Email already in use.");
                return;
            }

            // Adicionar logging para debug
            //System.out.println("Attempting to add representative for customer ID: " + customer.getInternID());

            boolean success = controller.addCostumerRepresentative(
                    customer.internID,
                    repFirstNameField.getText(),
                    repLastNameField.getText(),
                    repPositionField.getText(),
                    repEmailField.getText(),
                    repPhoneField.getText(),
                    passwordFieldRep.getText()
            );

            if (success) {
                NotificationService.info("Representative created successfully.");
            } else {
                // Fornecer uma mensagem mais detalhada
                NotificationService.error("Failed to create representative. Please check customer information and try again.");
            }
        } catch (Exception e) {
            // Melhorar o feedback de erro mostrando a mensagem exata
            NotificationService.error("Error: " + e.getMessage());
            // Adicionar log para debug
            //e.printStackTrace();
        } finally {
            closeWindow();
        }
    }

    private void closeWindow() {
        ((Stage) repFirstNameField.getScene().getWindow()).close();
    }
}