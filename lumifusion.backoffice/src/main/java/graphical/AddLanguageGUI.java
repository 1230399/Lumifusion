package graphical;

import controller.DroneController;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import utils.NotificationService;

import java.io.File;

public class AddLanguageGUI {
    private final DroneController controller = new DroneController();

    @FXML
    private Label versionLabel;

    @FXML
    private TextField pathField;

    @FXML
    private TextField designationField;

    @FXML
    private TextField versionField;

    @FXML
    private Label designationLabel;

    private String selectedG4FilePath;

    @FXML
    void handleCancelAction(ActionEvent event) {
        closeWindow();
    }

    private void closeWindow() {
        ((Stage) designationField.getScene().getWindow()).close();
    }

    @FXML
    void handleSaveAction(ActionEvent event) {
        try {
            String designation = designationField.getText();
            String versionField1Text = versionField.getText();

            boolean created = controller.addDroneLanguage(designation, versionField1Text, selectedG4FilePath);
            if (created) {
                closeWindow();
            } else {
                NotificationService.info("Failed to create drone language.");
            }

        } catch (Exception e) {
            NotificationService.info("Error creating drone language: " + e.getMessage());
        }
    }

    @FXML
    void handleOpenAction(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select plugin extension file .g4");

        FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter("ANTLR Grammar Files (*.g4)", "*.g4");
        fileChooser.getExtensionFilters().add(extFilter);

        File selectedFile = fileChooser.showOpenDialog(new Stage());

        if (selectedFile != null) {
            String filePath = selectedFile.getAbsolutePath();
            this.selectedG4FilePath = filePath;
            pathField.setText(filePath);
        } else {
            NotificationService.warning("No file selected.");
        }
    }

}
