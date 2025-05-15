package graphical;

import controller.CustomerController;
import controller.ShowRequestController;
import domain.showRequest.Status;
import domainDTO.CustomerDTO;
import domainDTO.ShowRequestDTO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import repository.CustomerRepository;
import repository.ShowRequestRepository;
import utils.NotificationService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class CreateShowRequestGUI {

    @FXML
    private TextField numberOfDronesLabel;
    @FXML
    private DatePicker dateField;
    @FXML
    private TextField timeField;
    @FXML
    private TextArea descriptionText;
    @FXML
    private TextField durationLabel;
    @FXML
    private TextField latitudeLabel;
    @FXML
    private TextField longitudeLabel;
    @FXML
    private CheckBox hasNewFigureCheckBox;
    @FXML
    private CheckBox figureExclusiveCheckBox;
    @FXML
    private TextField exclusivityDurationField;
    @FXML
    private TextArea newFigureDescriptionField;
    @FXML
    private ComboBox<CustomerDTO> comboCustomer;

    private ShowRequestController showRequestController;

    private CustomerController customerController;

    public void initialize() {
        showRequestController = new ShowRequestController();
        customerController = new CustomerController();
        List<CustomerDTO> list = customerController.getAllCostumers();

        ObservableList<CustomerDTO> customersObservable = FXCollections.observableArrayList(list);
        comboCustomer.setItems(customersObservable);

        // Define como exibir os clientes (ex: nome) na ComboBox
        comboCustomer.setConverter(new StringConverter<CustomerDTO>() {
            @Override
            public String toString(CustomerDTO customer) {
                return customer == null ? "" : customer.name;  // ou qualquer outro campo para mostrar
            }

            @Override
            public CustomerDTO fromString(String string) {
                return null; // Não usado nesse contexto
            }
        });

        updateNewFigureFields();
        updateExclusivityField();

        // Listener para hasNewFigureCheckBox
        hasNewFigureCheckBox.selectedProperty().addListener((obs, wasSelected, isNowSelected) -> {
            updateNewFigureFields();
        });

        // Listener para figureExclusiveCheckBox
        figureExclusiveCheckBox.selectedProperty().addListener((obs, wasSelected, isNowSelected) -> {
            updateExclusivityField();
        });
    }

    private void updateNewFigureFields() {
        boolean enabled = hasNewFigureCheckBox.isSelected();
        figureExclusiveCheckBox.setDisable(!enabled);
        exclusivityDurationField.setDisable(!enabled || !figureExclusiveCheckBox.isSelected());
        newFigureDescriptionField.setDisable(!enabled);
    }

    private void updateExclusivityField() {
        boolean exclusiveChecked = figureExclusiveCheckBox.isSelected();
        exclusivityDurationField.setDisable(!exclusiveChecked || !hasNewFigureCheckBox.isSelected());
    }

    @FXML
    void handleCancelAction(ActionEvent event) {
        ((Stage) numberOfDronesLabel.getScene().getWindow()).close();
    }

    @FXML
    void continueAction(ActionEvent event) {
        if (!validateInputs()) return;

        CustomerDTO selectedCustomer = comboCustomer.getSelectionModel().getSelectedItem();
        if (selectedCustomer == null) {
            NotificationService.error("Please Select the Client.");
            return;
        }

        // Pega data e hora separados
        LocalDate date = dateField.getValue();
        LocalTime time = LocalTime.parse(timeField.getText());

        Long cId = selectedCustomer.internID;
        Integer numberOfDrones = Integer.parseInt(numberOfDronesLabel.getText());
        Integer duration = Integer.parseInt(durationLabel.getText());

        // Extrai latitude e longitude separadamente
        String[] latLong = (latitudeLabel.getText() + "," + longitudeLabel.getText()).split(",");
        if (latLong.length != 2) {
            NotificationService.error("Latitude and longitude are invalid.");
            return;
        }
        double latitude;
        double longitude;
        try {
            latitude = Double.parseDouble(latLong[0].trim());
            longitude = Double.parseDouble(latLong[1].trim());
        } catch (NumberFormatException e) {
            NotificationService.error("Latitude and longitude are invalid.");
            return;
        }

        String description = descriptionText.getText();
        boolean hasNewFigure = hasNewFigureCheckBox.isSelected();
        boolean figureExclusive = figureExclusiveCheckBox.isSelected();
        Integer exclusivityDuration = exclusivityDurationField.getText().isEmpty() ? null : Integer.parseInt(exclusivityDurationField.getText());
        String newFigureDescription = newFigureDescriptionField.getText().isEmpty() ? null : newFigureDescriptionField.getText();

        boolean success = showRequestController.registerShowRequest(
                cId,
                numberOfDrones,
                duration,
                date,
                time,
                latitude,
                longitude,
                description,
                hasNewFigure,
                figureExclusive,
                exclusivityDuration,
                newFigureDescription
        );

        if (success) {
            ((Stage) numberOfDronesLabel.getScene().getWindow()).close(); // fecha a janela
        }
    }

    private boolean validateInputs() {
        if (numberOfDronesLabel.getText().isEmpty() ||
                durationLabel.getText().isEmpty() || dateField.getValue() == null ||
                timeField.getText().isEmpty() || latitudeLabel.getText().isEmpty() ||
                longitudeLabel.getText().isEmpty()) {
            NotificationService.error("Please fill in all the required fields.");
            return false;
        }
        return true;
    }
}
