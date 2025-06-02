package graphical;

import controller.CustomerController;
import domain.costumer.Country;
import domain.costumer.StatusCostumer;
import domain.costumer.TypeCostumer;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;
import utils.NotificationService;

import java.net.URL;
import java.util.Arrays;
import java.util.ResourceBundle;

public class AddCostumerGUI implements Initializable {

    private final CustomerController controller = new CustomerController();

    @FXML
    private TextField vatField, streetField, cityField, zipCodeField, phoneField;
    @FXML
    private TextField costFirstNameField, costLastNameField;
    @FXML
    private TextField repFirstNameField, repLastNameField, repEmailField, repPhoneField, repPositionField;
    @FXML
    private PasswordField passwordFieldRep;
    @FXML
    private ComboBox<String> countryField, typeComboBox;
    @FXML
    private Label firstNameLabel, lastNameLabel, repFirstNameLabel, repLastNameLabel, repPhoneLabel, emailLabel, phoneLabel,
            zipLabel, passwordLabel, vatLabel;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        typeComboBox.setItems(FXCollections.observableArrayList("VIP", "REGULAR"));
        countryField.setItems(FXCollections.observableArrayList(
                Arrays.stream(Country.CountryEnum.values()).map(Enum::name).toList()));

        setupTooltips();
    }

    private void setupTooltips() {
        installTooltip(firstNameLabel, costFirstNameField, new Tooltip("Customer First Name must:\n- Have at least 2 letters\n- Not contain digits\n- Not contain symbols"));
        installTooltip(lastNameLabel, costLastNameField, new Tooltip("Customer Last Name must:\n- Have at least 2 letters\n- Not contain digits\n- Not contain symbols"));
        installTooltip(repFirstNameLabel, repFirstNameField, new Tooltip("Representative First Name must:\n- Have at least 2 letters\n- Not contain digits\n- Not contain symbols"));
        installTooltip(repLastNameLabel, repLastNameField, new Tooltip("Representative Last Name must:\n- Have at least 2 letters\n- Not contain digits\n- Not contain symbols"));
        installTooltip(emailLabel, repEmailField, new Tooltip("Email must:\n- Follow format: example@domain.com\n- Have valid domain\n- Not contain spaces\n- Contain @ symbol and dot"));
        installTooltip(repPhoneLabel, repPhoneField, new Tooltip("Phone number must:\n- Start with country code (+351)\n- Have between 6 and 15 digits\n- Only contain numbers"));
        installTooltip(phoneLabel, phoneField, new Tooltip("Phone number must:\n- Start with country code (+351)\n- Have between 6 and 15 digits\n- Only contain numbers"));
        installTooltip(zipLabel, zipCodeField, new Tooltip("ZIP code must:\n- Follow format: 12345 or 12345-6789\n- Only contain numbers\n- Have valid length"));
        installTooltip(passwordLabel, passwordFieldRep, new Tooltip("Password must:\n- Be at least 8 characters long\n- Contain 1 uppercase letter\n- Contain 1 number\n- Contain 1 special character"));
        installTooltip(vatLabel, vatField, new Tooltip("VAT number must:\n- Contain only digits\n- Be between 2 and 12 digits\n- May start with country code"));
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
    private void handleSaveAction() {
        try {
            TypeCostumer type = TypeCostumer.valueOf(typeComboBox.getValue());
            StatusCostumer status = StatusCostumer.CREATED;
            String country = countryField.getValue();

            boolean created = controller.createCostumer(
                    type,
                    status,
                    vatField.getText(),
                    streetField.getText(),
                    cityField.getText(),
                    country,
                    zipCodeField.getText(),
                    phoneField.getText(),
                    costFirstNameField.getText(),
                    costLastNameField.getText()
            );

            if (created) {
                Long id = controller.findCustomerByVat(vatField.getText());
                if (id != null) {
                    controller.addCostumerRepresentative(
                            id,
                            repFirstNameField.getText(),
                            repLastNameField.getText(),
                            repPositionField.getText(),
                            repEmailField.getText(),
                            repPhoneField.getText(),
                            passwordFieldRep.getText()
                    );
                }
                NotificationService.info("Customer and Representative created successfully.");
                clearFields();
                closeWindow();
            } else {
                NotificationService.info("Failed to create customer.");
            }

        } catch (Exception e) {
            NotificationService.info("Error creating customer: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancelAction() {
        clearFields();
        closeWindow();
    }

    private void clearFields() {
        vatField.clear();
        streetField.clear();
        cityField.clear();
        zipCodeField.clear();
        phoneField.clear();
        costFirstNameField.clear();
        costLastNameField.clear();
        repFirstNameField.clear();
        repLastNameField.clear();
        repEmailField.clear();
        repPhoneField.clear();
        repPositionField.clear();
        passwordFieldRep.clear();
        typeComboBox.getSelectionModel().clearSelection();
        countryField.getSelectionModel().clearSelection();
    }

    private void closeWindow() {
        ((Stage) vatField.getScene().getWindow()).close();
    }
}
