package graphical;

import controller.DroneController;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import repository.DroneTypeRepository;
import utils.NotificationService;

import java.net.URL;
import java.util.*;

public class AddDroneModelGUI implements Initializable {

    private static final Border ERROR_BORDER = new Border(
            new BorderStroke(Color.RED, BorderStrokeStyle.SOLID, new CornerRadii(3), new BorderWidths(2)));
    private static final Border DEFAULT_BORDER = null;

    private final DroneController controller = new DroneController();
    private final DroneTypeRepository droneTypeRepository = new DroneTypeRepository();
    private final List<ToleranceEntry> toleranceEntries = new ArrayList<>();

    @FXML
    private TextField modelNameField;
    @FXML
    private TextArea descriptionField;
    @FXML
    private ComboBox<String> droneTypeComboBox, languageComboBox;
    @FXML
    private GridPane windToleranceGrid;
    @FXML
    private Label modelNameLabel, windToleranceLabel, droneLanguageLabel;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Load drone types
        List<String> droneTypes = droneTypeRepository.findAllNames();
        droneTypeComboBox.setItems(FXCollections.observableArrayList(droneTypes));
        languageComboBox.setItems(FXCollections.observableArrayList(controller.getDroneLanguagesNames()));
        setupTooltips();
        setupValidationListeners();

        // Add initial tolerance row
        handleAddTolerance();
    }

    private void setupTooltips() {
        installTooltip(modelNameLabel, modelNameField, new Tooltip("Model name must:\n- Be unique\n- Have at least 3 characters\n- Not contain special characters"));
        installTooltip(windToleranceLabel, windToleranceGrid, new Tooltip("Wind tolerance must:\n- Have at least 3 levels\n-Have the wind velocity and the maximum Altitude"));
        installTooltip(droneLanguageLabel, languageComboBox, new Tooltip("Select a language"));
    }

    private void installTooltip(Label windToleranceLabel, GridPane windToleranceGrid, Tooltip tooltip) {
        tooltip.setStyle("-fx-font-size: 12px;");
        tooltip.setShowDelay(javafx.util.Duration.millis(300));
        if (windToleranceLabel != null) {
            Tooltip.install(windToleranceLabel, tooltip);
        } else {
            Tooltip.install(windToleranceGrid, tooltip);
        }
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
        modelNameField.textProperty().addListener((obs, oldVal, newVal) -> validateNameField());
        droneTypeComboBox.valueProperty().addListener((obs, oldVal, newVal) -> validateComboBox());
        languageComboBox.valueProperty().addListener((obs, oldVal, newVal) -> validateComboBox());
        for (ToleranceEntry entry : toleranceEntries) {
            entry.windSpeedField.textProperty().addListener((obs, oldVal, newVal) -> validateToleranceEntries());
            entry.maxAltitudeField.textProperty().addListener((obs, oldVal, newVal) -> validateToleranceEntries());
        }
    }

    private boolean validateNameField() {
        String text = modelNameField.getText().trim();
        if (text.length() < 3 || !text.matches("[a-zA-Z0-9\\s-]+")) {
            modelNameField.setBorder(ERROR_BORDER);
            return false;
        }
        modelNameField.setBorder(DEFAULT_BORDER);
        return true;
    }

    private boolean validateComboBox() {
        if (droneTypeComboBox.getValue() == null) {
            droneTypeComboBox.setBorder(ERROR_BORDER);
            return false;
        }
        if (languageComboBox.getValue() == null) {
            languageComboBox.setBorder(ERROR_BORDER);
            return false;
        }
        languageComboBox.setBorder(DEFAULT_BORDER);
        droneTypeComboBox.setBorder(DEFAULT_BORDER);
        return true;
    }

    private boolean validateToleranceEntries() {
        boolean valid = !toleranceEntries.isEmpty();

        for (ToleranceEntry entry : toleranceEntries) {
            if (!entry.isValid()) {
                valid = false;
                break;
            }
        }

        if (!valid) {
            windToleranceGrid.setBorder(ERROR_BORDER);
        } else {
            windToleranceGrid.setBorder(DEFAULT_BORDER);
        }

        return valid;
    }

    @FXML
    public void handleAddTolerance() {
        int rowIndex = toleranceEntries.size();

        TextField windSpeedField = new TextField();
        windSpeedField.setPromptText("Wind Speed");

        TextField maxAltitudeField = new TextField();
        maxAltitudeField.setPromptText("Max Altitude");

        Button removeButton = new Button("X");
        removeButton.setStyle("-fx-background-color: #ff6b6b; -fx-text-fill: white;");

        ToleranceEntry entry = new ToleranceEntry(windSpeedField, maxAltitudeField, removeButton, rowIndex);
        toleranceEntries.add(entry);

        windToleranceGrid.add(windSpeedField, 0, rowIndex);
        windToleranceGrid.add(maxAltitudeField, 1, rowIndex);
        windToleranceGrid.add(removeButton, 2, rowIndex);

        // Add validation listeners
        windSpeedField.textProperty().addListener((obs, oldVal, newVal) -> validateToleranceEntries());
        maxAltitudeField.textProperty().addListener((obs, oldVal, newVal) -> validateToleranceEntries());

        removeButton.setOnAction(e -> handleRemoveTolerance(entry));
    }

    private void handleRemoveTolerance(ToleranceEntry entry) {
        // Don't allow removing the last entry
        if (toleranceEntries.size() <= 1) {
            NotificationService.error("At least one wind tolerance entry is required.");
            return;
        }

        // Remove from grid
        windToleranceGrid.getChildren().removeAll(entry.windSpeedField, entry.maxAltitudeField, entry.removeButton);

        // Remove from list
        toleranceEntries.remove(entry);

        // Reposition remaining items
        reorganizeToleranceGrid();
    }

    private void reorganizeToleranceGrid() {
        windToleranceGrid.getChildren().clear();

        for (int i = 0; i < toleranceEntries.size(); i++) {
            ToleranceEntry entry = toleranceEntries.get(i);
            entry.rowIndex = i;

            windToleranceGrid.add(entry.windSpeedField, 0, i);
            windToleranceGrid.add(entry.maxAltitudeField, 1, i);
            windToleranceGrid.add(entry.removeButton, 2, i);
        }
    }

    private boolean validateAllFields() {
        StringBuilder errors = new StringBuilder();
        boolean valid = true;

        if (!validateNameField()) {
            errors.append("- Invalid model name\n");
            valid = false;
        }

        if (!validateComboBox()) {
            errors.append("- Drone type not selected\n");
            valid = false;
        }

        if (!validateToleranceEntries()) {
            errors.append("- Invalid wind tolerance entries\n");
            valid = false;
        }

        if (!valid) {
            NotificationService.error("Fix the following:\n" + errors);
        }

        return valid;
    }

    @FXML
    private void handleSaveAction() {
        if (!validateAllFields()) return;

        try {
            String modelName = modelNameField.getText().trim();
            String description = descriptionField.getText().trim();
            String droneType = droneTypeComboBox.getValue();
            String language = languageComboBox.getValue();

            // Build wind tolerance map
            Map<Double, Double> windTolerances = new HashMap<>();

            for (ToleranceEntry entry : toleranceEntries) {
                double windSpeed = Double.parseDouble(entry.windSpeedField.getText().trim());
                double maxAltitude = Double.parseDouble(entry.maxAltitudeField.getText().trim());
                windTolerances.put(windSpeed, maxAltitude);
            }

            boolean created = controller.createDroneModel(modelName, windTolerances, description, droneType, language);

            if (created) {
                NotificationService.info("Drone model created successfully.");
                clearFields();
                closeWindow();
            }
        } catch (Exception e) {
            NotificationService.error("Error creating drone model: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancelAction() {
        clearFields();
        closeWindow();
    }

    private void clearFields() {
        modelNameField.clear();
        descriptionField.clear();
        droneTypeComboBox.getSelectionModel().clearSelection();

        // Clear tolerance entries except the first
        while (toleranceEntries.size() > 1) {
            handleRemoveTolerance(toleranceEntries.get(toleranceEntries.size() - 1));
        }

        // Clear the first entry
        if (!toleranceEntries.isEmpty()) {
            toleranceEntries.get(0).windSpeedField.clear();
            toleranceEntries.get(0).maxAltitudeField.clear();
        }
    }

    private void closeWindow() {
        ((Stage) modelNameField.getScene().getWindow()).close();
    }

    // Helper class to manage wind tolerance entries
    private class ToleranceEntry {
        TextField windSpeedField;
        TextField maxAltitudeField;
        Button removeButton;
        int rowIndex;

        public ToleranceEntry(TextField windSpeedField, TextField maxAltitudeField, Button removeButton, int rowIndex) {
            this.windSpeedField = windSpeedField;
            this.maxAltitudeField = maxAltitudeField;
            this.removeButton = removeButton;
            this.rowIndex = rowIndex;
        }

        public boolean isValid() {
            try {
                String windSpeedText = windSpeedField.getText().trim();
                String maxAltitudeText = maxAltitudeField.getText().trim();

                if (windSpeedText.isEmpty() || maxAltitudeText.isEmpty()) {
                    return false;
                }

                double windSpeed = Double.parseDouble(windSpeedText);
                double maxAltitude = Double.parseDouble(maxAltitudeText);

                return windSpeed > 0 && maxAltitude > 0;
            } catch (NumberFormatException e) {
                return false;
            }
        }
    }
}