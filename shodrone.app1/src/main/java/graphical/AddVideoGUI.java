package graphical;

import controller.ShowProposalController;
import domainDTO.ShowProposalDTO;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.Duration;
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

        // Add button animations
        addButtonAnimations();

        // Add real-time validation feedback
        setupValidationFeedback();

        videoField.requestFocus();
    }

    public static void setShowRequestDTO(ShowProposalDTO selectedItem) {
        showProposalDTO = selectedItem;
    }

    private void addButtonAnimations() {
        addHoverAnimation(saveBtn);
        addHoverAnimation(cancelBtn);
    }

    private void addHoverAnimation(Button button) {
        ScaleTransition scaleIn = new ScaleTransition(Duration.millis(100), button);
        scaleIn.setToX(1.05);
        scaleIn.setToY(1.05);

        ScaleTransition scaleOut = new ScaleTransition(Duration.millis(100), button);
        scaleOut.setToX(1.0);
        scaleOut.setToY(1.0);

        button.setOnMouseEntered(e -> scaleIn.play());
        button.setOnMouseExited(e -> scaleOut.play());
    }

    private void setupValidationFeedback() {
        // Add listener for real-time validation feedback
        videoField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && !newValue.trim().isEmpty()) {
                videoField.setStyle("-fx-border-color: #28a745; -fx-border-width: 2px;");
            } else {
                // Reset to default styling
                videoField.setStyle("-fx-border-color: #ffc107; -fx-border-width: 2px;");

            }
        });

        // Handle Enter key press to save
        videoField.setOnAction(e -> handleSaveAction(null));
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
            controller.updateVideoUrl(url, showProposalDTO.showProposalId);
            NotificationService.info("Video URL updated successfully.");

            closeWindow();

        } catch (Exception e) {
            NotificationService.error("An error occurred while saving: " + e.getMessage());
        }
    }


    private void closeWindow() {
        // Add a subtle fade out animation before closing
        FadeTransition fadeOut = new FadeTransition(Duration.millis(150));
        fadeOut.setNode(videoField.getScene().getRoot());
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        fadeOut.setOnFinished(e -> {
            Stage stage = (Stage) videoField.getScene().getWindow();
            stage.close();
        });
        fadeOut.play();
    }
}