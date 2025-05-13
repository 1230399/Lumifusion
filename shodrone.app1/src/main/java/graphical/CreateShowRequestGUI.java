package graphical;

import controller.ShowRequestController;
import domain.showRequest.Status;
import domainDTO.ShowRequestDTO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import repository.CustomerRepository;
import repository.ShowRequestRepository;
import utils.NotificationService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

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

    private ShowRequestController showRequestController;

    public void initialize() {
        CustomerRepository customerRepository = new CustomerRepository();
        ShowRequestRepository showRequestRepository = new ShowRequestRepository();
        showRequestController = new ShowRequestController(customerRepository, showRequestRepository);

        dateField.setValue(LocalDate.now());
        setupValidationListeners();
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
        // Fecha a janela atual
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
            errorMessages.append("- Número de drones é obrigatório\n");
        }

        if (durationLabel.getText().isEmpty()) {
            errorMessages.append("- Duração é obrigatória\n");
        }

        if (latitudeLabel.getText().isEmpty()) {
            errorMessages.append("- Latitude é obrigatória\n");
        } else {
            try {
                double lat = Double.parseDouble(latitudeLabel.getText());
                if (lat < -90 || lat > 90) {
                    errorMessages.append("- Latitude deve estar entre -90 e 90\n");
                }
            } catch (NumberFormatException e) {
                errorMessages.append("- Latitude deve ser um número válido\n");
            }
        }

        if (longitudeLabel.getText().isEmpty()) {
            errorMessages.append("- Longitude é obrigatória\n");
        } else {
            try {
                double lon = Double.parseDouble(longitudeLabel.getText());
                if (lon < -180 || lon > 180) {
                    errorMessages.append("- Longitude deve estar entre -180 e 180\n");
                }
            } catch (NumberFormatException e) {
                errorMessages.append("- Longitude deve ser um número válido\n");
            }
        }

        if (dateField.getValue() == null) {
            errorMessages.append("- Data é obrigatória\n");
        } else if (dateField.getValue().isBefore(LocalDate.now())) {
            errorMessages.append("- A data não pode ser anterior à data atual\n");
        }

        if (descriptionText.getText().isEmpty()) {
            errorMessages.append("- Descrição é obrigatória\n");
        }


        if (errorMessages.length() > 0) {
            showAlert("Erros de Validação", "Corrija os seguintes erros:", errorMessages.toString());
            return false;
        }

        return true;
    }

    private void createShowRequest() {
        try {
            ShowRequestDTO dto = new ShowRequestDTO();

            dto.setCustomerId(1L); // Valor temporário
            dto.setCustomerName("Cliente Exemplo"); // Valor temporário

            dto.setNumberOfDrones(Integer.parseInt(numberOfDronesLabel.getText()));
            dto.setDurationSeconds(Integer.parseInt(durationLabel.getText()) * 60);
            dto.setDescription(descriptionText.getText());
            dto.setLatitude(Double.parseDouble(latitudeLabel.getText()));
            dto.setLongitude(Double.parseDouble(longitudeLabel.getText()));
            dto.setScheduleDate(dateField.getValue());
            dto.setScheduleTime(LocalTime.now());
            dto.setStatus(Status.NOT_SIMULATED);

            showRequestController.registerShowRequest(dto);

            showAlert("Sucesso", "Show Request Criado",
                    "O show request foi criado com sucesso!");

            handleCancelAction(null);

        } catch (Exception e) {
            showAlert("Erro", "Erro ao criar Show Request",
                    "Ocorreu um erro ao criar o show request: " + e.getMessage());
        }
    }

    private void showAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public void showNotification(String message, String type) {
        Alert.AlertType alertType;

        switch (type.toLowerCase()) {
            case "error":
                alertType = Alert.AlertType.ERROR;
                break;
            case "warning":
                alertType = Alert.AlertType.WARNING;
                break;
            default:
                alertType = Alert.AlertType.INFORMATION;
        }

        Alert alert = new Alert(alertType);
        alert.setTitle(type.substring(0, 1).toUpperCase() + type.substring(1));
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}