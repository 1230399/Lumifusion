package graphical;

import controller.ShowProposalController;
import domainDTO.ShowProposalDTO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import utils.NotificationService;

import java.net.URL;
import java.util.ResourceBundle;

public class AddVideoGUI implements Initializable {

    @FXML
    private TextField videoField;
    @FXML
    private Button saveBtn;
    @FXML
    private Button cancelBtn;

    private static ShowProposalDTO showProposalDTO;
    private static ShowProposalController controller;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        controller = new ShowProposalController();
    }

    public static void setShowRequestDTO(ShowProposalDTO selectedItem) {
        showProposalDTO = selectedItem;
    }


    @FXML
    public void handleCancelAction(ActionEvent actionEvent) {
        closeWindow();
    }

    @FXML
    public void handleSaveAction(ActionEvent actionEvent) {
        String url = videoField.getText();

        if (url == null || url.trim().isEmpty()) {
            NotificationService.error("Please enter a video URL");
            videoField.requestFocus();
            return;
        }

        url = url.trim();

        try {
            if (controller.updateVideoUrl(url, showProposalDTO.showProposalId)) {
                NotificationService.info("Video URL updated successfully.");
                closeWindow();
            }
        } catch (Exception e) {
            NotificationService.error("An error occurred while saving: " + e.getMessage());
        }
    }

    private void closeWindow() {
        Stage stage = (Stage) videoField.getScene().getWindow();
        stage.close();
    }
}