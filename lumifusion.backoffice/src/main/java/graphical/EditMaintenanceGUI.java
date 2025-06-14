package graphical;

import controller.MaintenanceController;
import domainDTO.MaintenanceTypeDTO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;
import utils.NotificationService;

import java.net.URL;
import java.util.ResourceBundle;

public class EditMaintenanceGUI implements Initializable {
    private static MaintenanceTypeDTO maintenanceTypeDTO;
    private final MaintenanceController maintenanceController = new MaintenanceController();
    @FXML
    private TextArea descriptionfield;

    @FXML
    private TextField nameField;

    @FXML
    private Label descriptionLabel;

    @FXML
    private Label nameLabel;

    public static void setMaintenaceTypeDTO(MaintenanceTypeDTO dto) {
        EditMaintenanceGUI.maintenanceTypeDTO = dto;
    }

    @FXML
    private void handleCancelAction() {
        closeWindow();
    }

    private void closeWindow() {
        ((Stage) nameLabel.getScene().getWindow()).close();
    }

    @FXML
    void handleSaveAction(ActionEvent event) {
        try {
            String designation = nameField.getText();
            String description = descriptionfield.getText();

            boolean created = maintenanceController.editMaintenanceType(maintenanceTypeDTO.id, designation, description);
            if (created) {
                closeWindow();
            } else {
                NotificationService.info("Failed to save maintenance type.");
            }

        } catch (Exception e) {
            NotificationService.info("Error editing maintenance type: " + e.getMessage());
        }
    }

    private void setupTooltips() {
        Tooltip nameTooltip = new Tooltip("Name must:\n"
                + "- Not be empty\n"
                + "- Be at most 50 characters long\n"
                + "- Contain only letters, spaces, apostrophes, or hyphens");

        Tooltip descriptionTooltip = new Tooltip("Description should:\n"
                + "- Clearly explain the maintenance type\n"
                + "- Be concise and meaningful");

        installTooltip(nameLabel, nameField, nameTooltip);
        installTooltip(descriptionLabel, descriptionfield, descriptionTooltip);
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

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        if (maintenanceTypeDTO == null) {
            closeWindow();
        }
        fillDetails();
        setupTooltips();
    }

    private void fillDetails() {
        nameField.setText(maintenanceTypeDTO.name);
        descriptionfield.setText(maintenanceTypeDTO.description);
    }
}
