package utils;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.util.Objects;
import java.util.logging.Logger;

public class NotificationService {
    private static final Logger LOGGER = Logger.getLogger(NotificationService.class.getName());
    private static boolean testMode = false; // Flag para modo de teste

    public static void enableTestMode() {
        testMode = true;
    }

    public static void disableTestMode() {
        testMode = false;
    }

    public static void warning(String message) {
        if (testMode) {
            LOGGER.warning("Test Mode - Warning: " + message); // Log no modo de teste
        } else if (Platform.isFxApplicationThread()) {
            showAlert(Alert.AlertType.WARNING, "WARNING", message);
        } else {
            LOGGER.warning(message); // Log para threads não-JavaFX
        }
    }

    public static void info(String message) {
        if (testMode) {
            LOGGER.info("Test Mode - Info: " + message); // Log no modo de teste
        } else if (Platform.isFxApplicationThread()) {
            showAlert(Alert.AlertType.INFORMATION, "INFORMATION", message);
        } else {
            LOGGER.info(message); // Log para threads não-JavaFX
        }
    }

    public static void error(String message) {
        if (testMode) {
            LOGGER.severe("Test Mode - Error: " + message); // Log no modo de teste
        } else if (Platform.isFxApplicationThread()) {
            showAlert(Alert.AlertType.ERROR, "ERROR", message);
        } else {
            LOGGER.severe(message); // Log para threads não-JavaFX
        }
    }

    private static void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        // Define ícone da janela (barra de título)
        Stage stage = (Stage) alert.getDialogPane().getScene().getWindow();
        stage.getIcons().add(new Image(Objects.requireNonNull(
                NotificationService.class.getResourceAsStream("/GUI/icons/Prancheta 8.png"))));

        alert.getDialogPane().getStylesheets().add(
                Objects.requireNonNull(NotificationService.class.getResource("/GUI/stylesheets/alert-styles.css")).toExternalForm()
        );
        alert.getDialogPane().getStyleClass().add("alert-dialog");
        alert.showAndWait();
    }
}
