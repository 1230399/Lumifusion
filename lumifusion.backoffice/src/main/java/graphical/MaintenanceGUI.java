package graphical;

import controller.DroneController;
import controller.MaintenanceController;
import domainDTO.DroneDTO;
import domainDTO.MaintenanceTypeDTO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.stage.Stage;
import utils.NotificationService;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class MaintenanceGUI implements Initializable {
    private static DroneDTO droneDTO;
    private MaintenanceController maintenanceController;
    private DroneController controller;
    @FXML
    private ComboBox<MaintenanceTypeDTO> comboBoxMaintenance;
    @FXML
    private Label designationLabel;

    public static void setDroneDTO(DroneDTO droneDTO) {
        MaintenanceGUI.droneDTO = droneDTO;
    }

    @FXML
    void handleCancelAction(ActionEvent event) {
        ((Stage) designationLabel.getScene().getWindow()).close();
    }

    @FXML
    void handleSaveAction(ActionEvent event) {
        MaintenanceTypeDTO selectedType = comboBoxMaintenance.getSelectionModel().getSelectedItem();

        if (selectedType == null) {
            NotificationService.error("Please select a maintenance type.");
            return;
        }

        boolean success = controller.sendDroneToMaintenance(droneDTO.serialNumber, selectedType.id);
        if (success) {
            ((Stage) designationLabel.getScene().getWindow()).close();
        } else {
            NotificationService.error("Failed to send the drone to maintenance.");
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        maintenanceController = new MaintenanceController();
        controller = new DroneController();
        loadMaintenances();
        setupTooltips();
    }

    private void loadMaintenances() {
        List<MaintenanceTypeDTO> maintenanceTypes = maintenanceController.getMaintenanceTypes();
        comboBoxMaintenance.getItems().setAll(maintenanceTypes);
    }

    private void setupTooltips() {
        Tooltip designationTooltip = new Tooltip("You must:\n"
                + "- Choose from the list one of the maintenances available.");

        installTooltip(designationLabel, comboBoxMaintenance, designationTooltip);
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
}
