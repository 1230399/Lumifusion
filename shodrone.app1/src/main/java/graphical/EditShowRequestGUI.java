package graphical;

import controller.CustomerController;
import controller.FigureCatalogueController;
import controller.ShowRequestController;
import domain.catalogue.Figure;
import domain.showRequest.Status;
import domainDTO.CustomerDTO;
import domainDTO.FigureDTO;
import domainDTO.ShowRequestDTO;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import repository.FigureRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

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

    // Table for available figures
    @FXML
    private TableView<FigureDTO> availableFiguresTable;
    @FXML
    private TableColumn<FigureDTO, String> codeAvailableColumn;
    @FXML
    private TableColumn<FigureDTO, String> descAvailableColumn;

    // Table for selected figures
    @FXML
    private TableView<FigureDTO> selectedFiguresTable;
    @FXML
    private TableColumn<FigureDTO, String> codeSelectedColumn;
    @FXML
    private TableColumn<FigureDTO, String> descSelectedColumn;

    // Buttons for managing figures
    @FXML
    private Button addFigureButton;
    @FXML
    private Button removeFigureButton;

    private ObservableList<FigureDTO> availableFigures = FXCollections.observableArrayList();
    private ObservableList<FigureDTO> selectedFigures = FXCollections.observableArrayList();

    private static ShowRequestDTO currentShowRequest = null;
    private final FigureCatalogueController figureCatalogueController = new FigureCatalogueController();
    private final FigureRepository figureRepository = new FigureRepository();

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

        // Initialize figure tables
        initializeFigureTables();

        // Controla visibilidade dos campos de exclusividade
        hasNewFigureCheckBox.selectedProperty().addListener((obs, o, n) -> updateExclusivityFieldsVisibility());
        figureExclusiveCheckBox.selectedProperty().addListener((obs, o, n) -> updateExclusivityFieldsVisibility());
        lifetimeExclusivityCheckBox.selectedProperty().addListener((obs, o, n) -> updateExclusivityFieldsVisibility());
        updateExclusivityFieldsVisibility();

        // Load the show request data
        loadShowRequest();
    }

    private void initializeFigureTables() {
        // Configure columns for available figures table
        codeAvailableColumn.setCellValueFactory(cd ->
                new ReadOnlyStringWrapper(cd.getValue().catalogCode));
        descAvailableColumn.setCellValueFactory(cd ->
                new ReadOnlyStringWrapper(cd.getValue().description));

        // Configure columns for selected figures table
        codeSelectedColumn.setCellValueFactory(cd ->
                new ReadOnlyStringWrapper(cd.getValue().catalogCode));
        descSelectedColumn.setCellValueFactory(cd ->
                new ReadOnlyStringWrapper(cd.getValue().description));

        // Configure selection mode for tables
        availableFiguresTable.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        selectedFiguresTable.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        // Set items for tables
        availableFiguresTable.setItems(availableFigures);
        selectedFiguresTable.setItems(selectedFigures);

        // Configure button actions
        addFigureButton.setOnAction(e -> addSelectedFigures());
        removeFigureButton.setOnAction(e -> removeSelectedFigures());
    }

    private void loadAvailableFigures() {
        // Clear existing lists
        availableFigures.clear();

        // Load all active public figures
        List<FigureDTO> allPublicFigures = figureCatalogueController.activePublicFigures();

        // If we have a current show request with figures, exclude them from available figures
        if (currentShowRequest != null && currentShowRequest.figures != null && !currentShowRequest.figures.isEmpty()) {
            // Filter out figures that are already selected
            List<String> selectedCodes = selectedFigures.stream()
                    .map(fig -> fig.catalogCode)
                    .collect(Collectors.toList());

            // Add only figures that are not already selected
            for (FigureDTO figure : allPublicFigures) {
                if (!selectedCodes.contains(figure.catalogCode)) {
                    availableFigures.add(figure);
                }
            }
        } else {
            // If no figures are selected, add all public figures as available
            availableFigures.addAll(allPublicFigures);
        }
    }

    private void addSelectedFigures() {
        var sel = availableFiguresTable.getSelectionModel().getSelectedItems();
        for (FigureDTO f : sel) {
            if (!selectedFigures.contains(f)) {
                selectedFigures.add(f);
            }
        }
        availableFigures.removeAll(sel);
    }

    private void removeSelectedFigures() {
        var sel = selectedFiguresTable.getSelectionModel().getSelectedItems();
        for (FigureDTO f : sel) {
            if (!availableFigures.contains(f)) {
                availableFigures.add(f);
            }
        }
        selectedFigures.removeAll(sel);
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

        // Update selected figures
        currentShowRequest.figures = selectedFigures.stream()
                .map(fig -> fig.catalogCode)
                .collect(Collectors.toList());
    }

    public void loadShowRequest() {
        if (currentShowRequest == null) return;

        loadSelectedFigures();

        loadAvailableFigures();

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

    private void loadSelectedFigures() {
        selectedFigures.clear();

        if (currentShowRequest != null && currentShowRequest.figures != null && !currentShowRequest.figures.isEmpty()) {
            List<FigureDTO> allFigures = figureCatalogueController.getFigureCatalogue();

            for (String figureCode : currentShowRequest.figures) {
                for (FigureDTO figure : allFigures) {
                    if (figure.catalogCode.equals(figureCode)) {
                        selectedFigures.add(figure);
                        break;
                    }
                }
            }
        }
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

        // Check required fields
        if (numberOfDronesField.getText().trim().isEmpty()) {
            errors.append("- Number of drones cannot be empty\n");
        } else {
            try {
                int drones = Integer.parseInt(numberOfDronesField.getText().trim());
                if (drones <= 0) {
                    errors.append("- Number of drones must be greater than zero\n");
                }
            } catch (NumberFormatException e) {
                errors.append("- Number of drones must be a valid number\n");
            }
        }

        if (durationField.getText().trim().isEmpty()) {
            errors.append("- Duration cannot be empty\n");
        } else {
            try {
                double duration = Double.parseDouble(durationField.getText().trim());
                if (duration <= 0) {
                    errors.append("- Duration must be greater than zero\n");
                }
            } catch (NumberFormatException e) {
                errors.append("- Duration must be a valid number\n");
            }
        }

        if (dateField.getValue() == null) {
            errors.append("- Date cannot be empty\n");
        }

        if (timeField.getText().trim().isEmpty()) {
            errors.append("- Time cannot be empty\n");
        } else {
            try {
                LocalTime.parse(timeField.getText().trim());
            } catch (DateTimeParseException e) {
                errors.append("- Time must be in valid format (HH:MM)\n");
            }
        }

        if (latitudeField.getText().trim().isEmpty() || longitudeField.getText().trim().isEmpty()) {
            errors.append("- Location coordinates cannot be empty\n");
        } else {
            try {
                double lat = Double.parseDouble(latitudeField.getText().trim());
                if (lat < -90 || lat > 90) {
                    errors.append("- Latitude must be between -90 and 90\n");
                }
            } catch (NumberFormatException e) {
                errors.append("- Latitude must be a valid number\n");
            }

            try {
                double lon = Double.parseDouble(longitudeField.getText().trim());
                if (lon < -180 || lon > 180) {
                    errors.append("- Longitude must be between -180 and 180\n");
                }
            } catch (NumberFormatException e) {
                errors.append("- Longitude must be a valid number\n");
            }
        }

        if (descriptionText.getText().trim().isEmpty()) {
            errors.append("- Description cannot be empty\n");
        }

        if (hasNewFigureCheckBox.isSelected() && newFigureDescriptionField.getText().trim().isEmpty()) {
            errors.append("- New figure description cannot be empty when new figure is selected\n");
        }

        if (hasNewFigureCheckBox.isSelected() && figureExclusiveCheckBox.isSelected()
                && !lifetimeExclusivityCheckBox.isSelected() && exclusivityEndDateField.getValue() == null) {
            errors.append("- Exclusivity end date is required when exclusivity is enabled but not lifetime\n");
        }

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
        availableFigures.clear();
        selectedFigures.clear();
        currentShowRequest = null;
        updateExclusivityFieldsVisibility();
    }
}