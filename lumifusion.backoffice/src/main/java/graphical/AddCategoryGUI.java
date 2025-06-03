package graphical;

import controller.FigureCategoryController;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.stage.Stage;
import utils.NotificationService;

import java.net.URL;
import java.util.ResourceBundle;

public class AddCategoryGUI implements Initializable {
    private final FigureCategoryController controller = new FigureCategoryController();
    @FXML
    private Label designationLabel;

    @FXML
    private TextField designationField;

    @FXML
    private void handleCancelAction() {
        closeWindow();
    }

    private void closeWindow() {
        ((Stage) designationField.getScene().getWindow()).close();
    }

    @FXML
    void handleSaveAction(ActionEvent event) {
        try {
            String designation = designationField.getText();

            boolean created = controller.addFigureCategory(designation);
            if (created) {
                closeWindow();
            } else {
                NotificationService.info("Failed to create customer.");
            }

        } catch (Exception e) {
            NotificationService.info("Error creating customer: " + e.getMessage());
        }
    }

    private void setupTooltips() {
        Tooltip designationTooltip = new Tooltip("Designation must:\n"
                + "- Not be empty\n"
                + "- Be at most 50 characters long\n"
                + "- Contain only letters, spaces, apostrophes, or hyphens");

        installTooltip(designationLabel, designationField, designationTooltip);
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
        setupTooltips();
    }
}
