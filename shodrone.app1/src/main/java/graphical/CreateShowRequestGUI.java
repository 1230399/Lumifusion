package graphical;

import controller.ShowRequestController;
import domain.showRequest.Status;
import domainDTO.ShowRequestDTO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import repository.CustomerRepository;
import repository.ShowRequestRepository;
import utils.NotificationService;

import java.time.LocalDate;
import java.time.LocalTime;

public class CreateShowRequestGUI {

    @FXML
    private TextField numberOfDronesLabel;

    @FXML
    private DatePicker dateField;

    @FXML
    private TextArea descriptionText;

    @FXML
    private TextField durationLabel;

    @FXML
    private Label vatLabel;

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

    private ShowRequestController showRequestController;

    public void initialize() {
        CustomerRepository customerRepository = new CustomerRepository();
        ShowRequestRepository showRequestRepository = new ShowRequestRepository();
        showRequestController = new ShowRequestController(customerRepository, showRequestRepository);

        dateField.setValue(LocalDate.now());
        setupValidationListeners();

        // Inicializa estados dos campos de nova figura
        hasNewFigureCheckBox.setSelected(false);
        figureExclusiveCheckBox.setDisable(true);
        exclusivityDurationField.setDisable(true);
        newFigureDescriptionField.setDisable(true);

        hasNewFigureCheckBox.selectedProperty().addListener((obs, oldVal, newVal) -> {
            figureExclusiveCheckBox.setDisable(!newVal);
            exclusivityDurationField.setDisable(!newVal);
            newFigureDescriptionField.setDisable(!newVal);
        });

        figureExclusiveCheckBox.selectedProperty().addListener((obs, oldVal, newVal) -> {
            exclusivityDurationField.setDisable(!newVal || !hasNewFigureCheckBox.isSelected());
        });
    }

    private void setupValidationListeners() {
        numberOfDronesLabel.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                numberOfDronesLabel.setText(newValue.replaceAll("[^\\d]", ""));
            }
        });

        durationLabel.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                durationLabel.setText(newValue.replaceAll("[^\\d]", ""));
            }
        });

        latitudeLabel.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("-?\\d*(\\.\\d*)?")) {
                latitudeLabel.setText(oldValue);
            }
        });

        longitudeLabel.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("-?\\d*(\\.\\d*)?")) {
                longitudeLabel.setText(oldValue);
            }
        });
    }

    @FXML
    void handleCancelAction(ActionEvent event) {
        Stage stage = (Stage) numberOfDronesLabel.getScene().getWindow();
        stage.close();
    }

    @FXML
    void continueAction(ActionEvent event) {
        if (validateInputs()) {
            createShowRequest();
        }
    }

    private boolean validateInputs() {
        StringBuilder errorMessages = new StringBuilder();

        if (numberOfDronesLabel.getText().isEmpty()) {
            errorMessages.append("- Number of drones is mandatory\n");
        }

        if (durationLabel.getText().isEmpty()) {
            errorMessages.append("- Duration is mandatory\n");
        }

        if (latitudeLabel.getText().isEmpty()) {
            errorMessages.append("- Latitude is mandatory\n");
        } else {
            try {
                double lat = Double.parseDouble(latitudeLabel.getText());
                if (lat < -90 || lat > 90) {
                    errorMessages.append("- Latitude must be between -90 and 90\n");
                }
            } catch (NumberFormatException e) {
                errorMessages.append("- Latitude must be a valid number\n");
            }
        }

        if (longitudeLabel.getText().isEmpty()) {
            errorMessages.append("- Longitude is mandatory\n");
        } else {
            try {
                double lon = Double.parseDouble(longitudeLabel.getText());
                if (lon < -180 || lon > 180) {
                    errorMessages.append("- Longitude must be between -180 and 180\n");
                }
            } catch (NumberFormatException e) {
                errorMessages.append("- Longitude must be a valid number\n");
            }
        }

        if (dateField.getValue() == null) {
            errorMessages.append("- Date is mandatory\n");
        } else if (dateField.getValue().isBefore(LocalDate.now())) {
            errorMessages.append("- The date can't be before the present day\n");
        }

        if (descriptionText.getText().isEmpty()) {
            errorMessages.append("- Description is mandatory\n");
        }

        if (hasNewFigureCheckBox.isSelected()) {
            if (newFigureDescriptionField.getText().isEmpty()) {
                errorMessages.append("- Description of the new figure is mandatory.\n");
            }

            if (figureExclusiveCheckBox.isSelected()) {
                String exclusivity = exclusivityDurationField.getText();
                if (exclusivity.isEmpty()) {
                    errorMessages.append("- Exclusivity duration is mandatory\n");
                } else {
                    try {
                        int minutes = Integer.parseInt(exclusivity);
                        if (minutes <= 0) {
                            errorMessages.append("- Exclusivity duration must be more than 0.\n");
                        }
                    } catch (NumberFormatException e) {
                        errorMessages.append("- Exclusivity duration must be a valid number.\n");
                    }
                }
            }
        }

        if (errorMessages.length() > 0) {
            NotificationService.warning("Validation errors:\n" + errorMessages);
            return false;
        }

        return true;
    }


    private void createShowRequest() {
        try {
            ShowRequestDTO dto = new ShowRequestDTO();

            dto.setCustomerId(1L); // Temporary
            dto.setCustomerName("Cliente Exemplo"); // Temporary

            dto.setNumberOfDrones(Integer.parseInt(numberOfDronesLabel.getText()));
            dto.setDurationSeconds(Integer.parseInt(durationLabel.getText()) * 60);
            dto.setDescription(descriptionText.getText());
            dto.setLatitude(Double.parseDouble(latitudeLabel.getText()));
            dto.setLongitude(Double.parseDouble(longitudeLabel.getText()));
            dto.setScheduleDate(dateField.getValue());
            dto.setScheduleTime(LocalTime.now());
            dto.setStatus(Status.NOT_SIMULATED);

            dto.setHasNewFigure(hasNewFigureCheckBox.isSelected());

            if (hasNewFigureCheckBox.isSelected()) {
                dto.setFigureExclusive(figureExclusiveCheckBox.isSelected());

                int exclusivityMonths = 0;
                if (figureExclusiveCheckBox.isSelected() && !exclusivityDurationField.getText().isEmpty()) {
                    exclusivityMonths = Integer.parseInt(exclusivityDurationField.getText()) * 60;
                }

                dto.setExclusivityDurationMonths(exclusivityMonths);
                dto.setNewFigureDescription(newFigureDescriptionField.getText());
            }

            showRequestController.registerShowRequest(dto);

            Stage stage = (Stage) numberOfDronesLabel.getScene().getWindow();
            stage.close();

        } catch (Exception e) {
            NotificationService.error("Error creating Show Request:\n" + e.getMessage());
        }
    }

}