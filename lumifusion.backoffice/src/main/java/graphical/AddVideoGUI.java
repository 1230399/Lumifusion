package graphical;

import controller.ShowProposalController;
import domainDTO.ShowProposalDTO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.stage.Stage;
import utils.NotificationService;

import java.net.URL;
import java.util.ResourceBundle;

public class AddVideoGUI implements Initializable {

    private static ShowProposalDTO showProposalDTO;
    private static ShowProposalController controller;
    public Label videoToolTip;
    @FXML
    private TextField videoField;
    @FXML
    private Button saveBtn;
    @FXML
    private Button cancelBtn;

    public static void setShowRequestDTO(ShowProposalDTO selectedItem) {
        showProposalDTO = selectedItem;
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        controller = new ShowProposalController();
        // Configure tooltips for fields
        setupTooltips();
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

    private void setupTooltips() {
        // Configure tooltip for video URL field
        Tooltip videoTooltipT = new Tooltip("Video URL must:\n" +
                "- Start with 'http://' or 'https:// or 'www.'\n" +
                "- Has a domain (.com, .org, .pt)");
        videoTooltipT.setShowDelay(javafx.util.Duration.millis(300));
        videoTooltipT.setStyle("-fx-font-size: 12px;");

        // Apply tooltips to fields if info labels exist
        if (videoToolTip != null) {
            Tooltip.install(videoToolTip, videoTooltipT);
        } else {
            Tooltip.install(videoToolTip, videoTooltipT);
        }
    }

    private void closeWindow() {
        Stage stage = (Stage) videoField.getScene().getWindow();
        stage.close();
    }
}