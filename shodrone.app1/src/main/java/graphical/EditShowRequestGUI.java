package graphical;

import controller.ShowRequestController;
import domain.showRequest.Status;
import domainDTO.ShowRequestDTO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class EditShowRequestGUI {

    @FXML
    private TextField numberOfDronesField;
    @FXML
    private TextField durationField;
    @FXML
    private TextField latitudeField;
    @FXML
    private TextField longitudeField;
    @FXML
    private ComboBox<Status> statusComboBox;
    @FXML
    private DatePicker dateField;
    @FXML
    private TextField timeField;
    @FXML
    private TextArea descriptionText;
    @FXML
    private CheckBox hasNewFigureCheckBox;
    @FXML
    private CheckBox figureExclusiveCheckBox;
    @FXML
    private CheckBox lifetimeExclusivityCheckBox;
    @FXML
    private DatePicker exclusivityEndDateField;
    @FXML
    private TextArea newFigureDescriptionField;

    private static ShowRequestDTO currentShowRequest = null;


    @FXML
    private void initialize() {
        // Popula statusComboBox a partir do enum Status
        statusComboBox.getItems().setAll(Status.values());
        statusComboBox.setCellFactory(cb -> new ListCell<>() {
            @Override
            protected void updateItem(Status item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.name().replace('_', ' '));
            }
        });
        statusComboBox.setButtonCell(statusComboBox.getCellFactory().call(null));

        // Controla visibilidade dos campos de exclusividade
        hasNewFigureCheckBox.selectedProperty().addListener((obs, o, n) -> updateExclusivityFieldsVisibility());
        figureExclusiveCheckBox.selectedProperty().addListener((obs, o, n) -> updateExclusivityFieldsVisibility());
        lifetimeExclusivityCheckBox.selectedProperty().addListener((obs, o, n) -> updateExclusivityFieldsVisibility());
        updateExclusivityFieldsVisibility();
        loadShowRequest();
    }

    @FXML
    private void handleCancelAction(ActionEvent event) {
        ((Stage) numberOfDronesField.getScene().getWindow()).close();
    }

    public static void setShowRequestDTO(ShowRequestDTO showRequestDTO) {
        EditShowRequestGUI.currentShowRequest = showRequestDTO;
    }

    @FXML
    private void handleSaveAction(ActionEvent event) {
        if (validateForm()) {
            updateShowRequestFromForm();
            boolean success = new ShowRequestController().updateShowRequest(currentShowRequest);
            if (success) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Success");
                alert.setHeaderText(null);
                alert.setContentText("Show Request saved successfully!");
                alert.showAndWait();
            }
            clearForm();

            ((Stage) numberOfDronesField.getScene().getWindow()).close();
        }
    }


    private void updateShowRequestFromForm() {
        if (currentShowRequest == null) currentShowRequest = new ShowRequestDTO();

        currentShowRequest.numberOfDrones = Integer.parseInt(numberOfDronesField.getText().trim());
        currentShowRequest.duration = Double.parseDouble(durationField.getText().trim());
        currentShowRequest.location = "lat:" + latitudeField.getText().trim() + ", lon:" + longitudeField.getText().trim();
        currentShowRequest.status = statusComboBox.getValue().name();

        LocalDate date = dateField.getValue();
        LocalTime time = LocalTime.parse(timeField.getText().trim());
        currentShowRequest.schedule = LocalDateTime.of(date, time)
                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        currentShowRequest.description = descriptionText.getText();
        currentShowRequest.hasNewFigure = hasNewFigureCheckBox.isSelected();
        currentShowRequest.figureExclusive = figureExclusiveCheckBox.isSelected();
        currentShowRequest.lifetimeExclusivity = lifetimeExclusivityCheckBox.isSelected();
        currentShowRequest.exclusivityEndDate = exclusivityEndDateField.getValue();
        currentShowRequest.newFigureDescription = newFigureDescriptionField.getText();
    }

    public void loadShowRequest() {
        if (currentShowRequest == null) return;

        // Preenche número de drones e duração (primitivos)
        numberOfDronesField.setText(String.valueOf(currentShowRequest.numberOfDrones));
        durationField.setText(String.valueOf(currentShowRequest.duration));

        // Localização
        if (currentShowRequest.location != null && !currentShowRequest.location.isBlank()) {
            String loc = currentShowRequest.location.trim();
            String latitude = "";
            String longitude = "";

            try {
                // Usa expressão regular para extrair os valores
                String[] tokens = loc.split(",");
                for (String token : tokens) {
                    token = token.trim();
                    if (token.startsWith("lat:")) {
                        latitude = token.substring(4).trim();
                    } else if (token.startsWith("lon:")) {
                        longitude = token.substring(4).trim();
                    }
                }

                // Se não encontrou pelos prefixos, tenta dividir diretamente
                if (latitude.isEmpty() || longitude.isEmpty()) {
                    tokens = loc.split(",");
                    if (tokens.length == 2) {
                        latitude = tokens[0].trim();
                        longitude = tokens[1].trim();
                    }
                }
            } catch (Exception e) {
                System.out.println("Erro ao processar localização: " + loc);
            }

            latitudeField.setText(latitude);
            longitudeField.setText(longitude);
        }


        // Status
        if (currentShowRequest.status != null) {
            try {
                statusComboBox.setValue(Status.valueOf(currentShowRequest.status));
            } catch (IllegalArgumentException ignored) {
            }
        }

        // Data e hora do agendamento
        if (currentShowRequest.schedule != null && !currentShowRequest.schedule.isBlank()) {
            String sched = currentShowRequest.schedule.trim();
            // Tenta ISO completo
            try {
                LocalDateTime dt = LocalDateTime.parse(sched, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                dateField.setValue(dt.toLocalDate());
                timeField.setText(dt.toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm")));
            } catch (DateTimeParseException ex) {
                // Tenta formatos "yyyy-MM-dd'T'HH:mm" ou "yyyy-MM-dd HH:mm"
                String delimiter = sched.contains("T") ? "T" : " ";
                String[] parts = sched.split(delimiter);
                if (parts.length >= 2) {
                    try {
                        dateField.setValue(LocalDate.parse(parts[0]));
                        timeField.setText(parts[1]);
                    } catch (Exception ignore) {
                    }
                }
            }
        }

        // Demais campos
        descriptionText.setText(currentShowRequest.description != null ? currentShowRequest.description : "");
        hasNewFigureCheckBox.setSelected(currentShowRequest.hasNewFigure);
        figureExclusiveCheckBox.setSelected(currentShowRequest.figureExclusive);
        lifetimeExclusivityCheckBox.setSelected(currentShowRequest.lifetimeExclusivity);
        exclusivityEndDateField.setValue(currentShowRequest.exclusivityEndDate);
        newFigureDescriptionField.setText(currentShowRequest.newFigureDescription != null ? currentShowRequest.newFigureDescription : "");

        updateExclusivityFieldsVisibility();
    }

    private void updateExclusivityFieldsVisibility() {
        boolean hasNew = hasNewFigureCheckBox.isSelected();
        figureExclusiveCheckBox.setVisible(hasNew);
        boolean figExcl = figureExclusiveCheckBox.isSelected();
        lifetimeExclusivityCheckBox.setVisible(hasNew && figExcl);
        exclusivityEndDateField.setVisible(hasNew && figExcl && !lifetimeExclusivityCheckBox.isSelected());
        newFigureDescriptionField.setVisible(hasNew);
    }

    private boolean validateForm() {
        StringBuilder errors = new StringBuilder();
        // ... validações originais
        if (errors.length() > 0) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Validation Error");
            alert.setHeaderText("Please correct the following errors:");
            alert.setContentText(errors.toString());
            alert.showAndWait();
            return false;
        }
        return true;
    }

    private void clearForm() {
        numberOfDronesField.clear();
        durationField.clear();
        latitudeField.clear();
        longitudeField.clear();
        statusComboBox.getSelectionModel().clearSelection();
        dateField.setValue(null);
        timeField.clear();
        descriptionText.clear();
        hasNewFigureCheckBox.setSelected(false);
        figureExclusiveCheckBox.setSelected(false);
        lifetimeExclusivityCheckBox.setSelected(false);
        exclusivityEndDateField.setValue(null);
        newFigureDescriptionField.clear();
        currentShowRequest = null;
        updateExclusivityFieldsVisibility();
    }
}
