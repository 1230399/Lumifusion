package graphical;

import controller.DroneController;
import domain.droneModel.WindToleranceLevel;
import domainDTO.DroneModelDTO;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import utils.NotificationService;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class AddDroneGUI implements Initializable {

    private static final Border ERROR_BORDER = new Border(
            new BorderStroke(Color.RED, BorderStrokeStyle.SOLID, new CornerRadii(3), new BorderWidths(2)));
    private static final Border DEFAULT_BORDER = null;

    private final DroneController controller = new DroneController();
    private List<DroneModelDTO> droneModels;

    @FXML
    private ComboBox<String> droneModelComboBox;
    @FXML
    private TextField serialNumberField;
    @FXML
    private Label modelLabel, serialNumberLabel;

    // Model details pane components
    @FXML
    private TitledPane modelDetailsPane;
    @FXML
    private Label modelNameValueLabel, droneTypeValueLabel;
    @FXML
    private TextArea descriptionValueArea;
    @FXML
    private ListView<String> tolerancesListView;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Load drone models
        loadDroneModels();

        setupTooltips();
        setupValidationListeners();
        setupModelSelectionListener();
    }

    private void loadDroneModels() {
        droneModels = controller.getAllDroneModels();
        List<String> modelNames = droneModels.stream()
                .map(DroneModelDTO::getModelName)
                .collect(Collectors.toList());

        droneModelComboBox.setItems(FXCollections.observableArrayList(modelNames));
    }

    private void setupTooltips() {
        installTooltip(modelLabel, droneModelComboBox, new Tooltip("Select the drone model from the available options"));
        installTooltip(serialNumberLabel, serialNumberField, new Tooltip("Serial number must:\n- Be unique\n- Has 8 to 12 digits\n- Only contain letters, numbers and hyphens"));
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
        serialNumberField.textProperty().addListener((obs, oldVal, newVal) -> validateSerialNumber());
    }

    private void setupModelSelectionListener() {
        droneModelComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                updateModelDetails(newVal);
                modelDetailsPane.setExpanded(true);
            } else {
                clearModelDetails();
                modelDetailsPane.setExpanded(false);
            }
        });
    }

    private void updateModelDetails(String modelName) {
        droneModels.stream()
                .filter(model -> model.modelName.equals(modelName))
                .findFirst()
                .ifPresent(model -> {
                    modelNameValueLabel.setText(model.modelName);
                    droneTypeValueLabel.setText(model.type.getName());
                    descriptionValueArea.setText(model.modelDescription);

                    // Update tolerances list
                    List<WindToleranceLevel> tolerances = model.windTolerances.getLevels();
                    List<String> formattedTolerances = new ArrayList<>();

                    for (WindToleranceLevel entry : tolerances) {
                        formattedTolerances.add(String.format("%.1f m/s → %.1f m altitude",
                                entry.getMaxWindSpeed(), entry.getTolerance()));
                    }

                    tolerancesListView.setItems(FXCollections.observableArrayList(formattedTolerances));
                });
    }

    private void clearModelDetails() {
        modelNameValueLabel.setText("");
        droneTypeValueLabel.setText("");
        descriptionValueArea.setText("");
        tolerancesListView.getItems().clear();
    }

    private boolean validateSerialNumber() {
        String serialNumber = serialNumberField.getText().trim();
        if (serialNumber.isEmpty() || !serialNumber.matches("\\d{8,12}")) {
            serialNumberField.setBorder(ERROR_BORDER);
            return false;
        }
        serialNumberField.setBorder(DEFAULT_BORDER);
        return true;
    }

    private boolean validateModelSelection() {
        if (droneModelComboBox.getValue() == null) {
            droneModelComboBox.setBorder(ERROR_BORDER);
            return false;
        }
        droneModelComboBox.setBorder(DEFAULT_BORDER);
        return true;
    }

    private boolean validateAllFields() {
        StringBuilder errors = new StringBuilder();
        boolean valid = true;

        if (!validateModelSelection()) {
            errors.append("- Drone model not selected\n");
            valid = false;
        }

        if (!validateSerialNumber()) {
            errors.append("- Invalid serial number\n");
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
            String modelName = droneModelComboBox.getValue();
            String serialNumber = serialNumberField.getText().trim();

            // Get model ID from selected model name
            Long modelId = droneModels.stream()
                    .filter(model -> model.modelName.equals(modelName))
                    .map(DroneModelDTO::getId)
                    .findFirst()
                    .orElse(null);

            if (modelId == null) {
                NotificationService.error("Could not find model ID for " + modelName);
                return;
            }

            boolean added = controller.addDroneToInventory(modelId, serialNumber);

            if (added) {
                NotificationService.info("Drone added to inventory successfully.");
                clearFields();
                closeWindow();
            }
        } catch (Exception e) {
            NotificationService.error("Error adding drone to inventory: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancelAction() {
        clearFields();
        closeWindow();
    }

    private void clearFields() {
        serialNumberField.clear();
        droneModelComboBox.getSelectionModel().clearSelection();
        clearModelDetails();
    }

    private void closeWindow() {
        ((Stage) serialNumberField.getScene().getWindow()).close();
    }
}