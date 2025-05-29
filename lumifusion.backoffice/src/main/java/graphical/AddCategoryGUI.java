package graphical;

import controller.FigureCategoryController;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import utils.NotificationService;

public class AddCategoryGUI {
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
}
