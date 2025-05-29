package graphical;

import controller.FigureCategoryController;
import domainDTO.CategoryDTO;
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

public class EditCatGUI implements Initializable {

    @FXML
    private Label designationLabel;

    @FXML
    private TextField desiField;

    private static CategoryDTO cat = null;
    private FigureCategoryController categoryController;


    public static void setCategoryToEdit(CategoryDTO category) {
        cat = category;
    }

    @FXML
    private void handleCancelAction() {
        closeWindow();
    }

    private void closeWindow() {
        ((Stage) desiField.getScene().getWindow()).close();
    }

    @FXML
    void handleSaveAction(ActionEvent event) {
        String newDesig = desiField.getText();
        if (newDesig != null && !newDesig.trim().isEmpty()) {
            if (categoryController.updateCategoryDesignation(cat.internID, newDesig)) closeWindow();
        } else {
            NotificationService.error("Please enter a valid designation.");
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        categoryController = new FigureCategoryController();
        setupTooltips();
        desiField.setText(cat.designation);
    }

    private void setupTooltips() {
        Tooltip designationTooltip = new Tooltip("Designation must:\n"
                + "- Not be empty\n"
                + "- Be at most 50 characters long\n"
                + "- Contain only letters, spaces, apostrophes, or hyphens");

        installTooltip(designationLabel, desiField, designationTooltip);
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
