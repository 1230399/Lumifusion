package graphical;

import controller.CustomerController;
import domain.costumer.Country;
import domain.costumer.StatusCostumer;
import domain.costumer.TypeCostumer;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import utils.NotificationService;

import java.util.Arrays;

public class AddCostumerGUI {

    @FXML
    private TextField vatField;
    @FXML
    private TextField streetField;
    @FXML
    private TextField cityField;
    @FXML
    private ComboBox<String> countryField;
    @FXML
    private TextField zipCodeField;
    @FXML
    private TextField phoneField;
    @FXML
    private TextField costFirstNameField;
    @FXML
    private TextField costLastNameField;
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
    private ComboBox<String> typeComboBox;
    @FXML
    private CheckBox activeCheckBox;

    private final CustomerController controller = new CustomerController();

    @FXML
    public void initialize() {
        typeComboBox.getItems().addAll("VIP", "REGULAR");
        countryField.getItems().addAll(Arrays.stream(Country.CountryEnum.values())
                .map(Enum::toString)
                .toList());
    }

    @FXML
    private void handleSaveAction(ActionEvent event) {
        try {
            TypeCostumer type = TypeCostumer.valueOf(typeComboBox.getValue());
            StatusCostumer status = activeCheckBox.isSelected() ? StatusCostumer.CREATED : StatusCostumer.INFRINGEMENT;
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
                            repPhoneField.getText()
                    );
                }
                clearFields();
            }

        } catch (Exception e) {
            NotificationService.error("Error creating customer: " + e.getMessage());
        }

    }

    @FXML
    private void handleCancelAction(ActionEvent event) {
        Stage stage = (Stage) costFirstNameField.getScene().getWindow();
        clearFields();
        stage.close();
    }

    private void clearFields() {
        vatField.clear();
        streetField.clear();
        cityField.clear();
        countryField.getSelectionModel().clearSelection();
        zipCodeField.clear();
        phoneField.clear();
        costFirstNameField.clear();
        costLastNameField.clear();
        repFirstNameField.clear();
        repLastNameField.clear();
        repEmailField.clear();
        repPhoneField.clear();
        repPositionField.clear();
        typeComboBox.getSelectionModel().clearSelection();
        activeCheckBox.setSelected(false);
    }
}