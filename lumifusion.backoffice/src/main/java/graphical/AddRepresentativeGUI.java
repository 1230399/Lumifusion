package graphical;

import controller.CustomerController;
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

    @FXML
    private void handleCancelAction() {
        ((Stage) repFirstNameField.getScene().getWindow()).close();
    }

    @FXML
    private void handleSaveAction() {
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
                closeWindow();
            } else {
                // Fornecer uma mensagem mais detalhada
                NotificationService.error("Failed to create representative. Please check customer information and try again.");
            }
        } catch (Exception e) {
            // Melhorar o feedback de erro mostrando a mensagem exata
            NotificationService.error("Error: " + e.getMessage());
            closeWindow();
            // Adicionar log para debug
            //e.printStackTrace();
        }
    }

    private void closeWindow() {
        ((Stage) repFirstNameField.getScene().getWindow()).close();
    }
}