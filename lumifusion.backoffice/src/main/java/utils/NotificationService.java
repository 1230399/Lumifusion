package utils;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.util.Objects;
import java.util.logging.Logger;

/**
 * Utility service for displaying notifications and logging messages.
 */
public abstract class NotificationService {
    private static final Logger LOGGER = Logger.getLogger(NotificationService.class.getName());
    private static boolean testMode = false; // Flag para modo de teste

    /**
     * Enables test mode (logs instead of showing dialogs).
     */
    public static void enableTestMode() {
        testMode = true;
    }

    /**
     * Disables test mode.
     */
    public static void disableTestMode() {
        testMode = false;
    }

    /**
     * Shows a warning notification or logs a warning.
     *
     * @param message the warning message
     */
    public static void warning(String message) {
        if (testMode) {
            LOGGER.warning("Test Mode - Warning: " + message); // Log no modo de teste
        } else if (Platform.isFxApplicationThread()) {
            showAlert(Alert.AlertType.WARNING, "WARNING", message);
        } else {
            LOGGER.warning(message); // Log para threads não-JavaFX
        }
    }

    /**
     * Shows an info notification or logs info.
     *
     * @param message the info message
     */
    public static void info(String message) {
        if (testMode) {
            LOGGER.info("Test Mode - Info: " + message); // Log no modo de teste
        } else if (Platform.isFxApplicationThread()) {
            showAlert(Alert.AlertType.INFORMATION, "INFORMATION", message);
        } else {
            LOGGER.info(message); // Log para threads não-JavaFX
        }
    }

    /**
     * Shows an error notification or logs an error.
     *
     * @param message the error message
     */
    public static void error(String message) {
        if (testMode) {
            LOGGER.severe("Test Mode - Error: " + message); // Log no modo de teste
        } else if (Platform.isFxApplicationThread()) {
            showAlert(Alert.AlertType.ERROR, "ERROR", message);
        } else {
            LOGGER.severe(message); // Log para threads não-JavaFX
        }
    }

    /**
     * Shows a JavaFX alert dialog with custom style.
     *
     * @param type    the alert type
     * @param title   the dialog title
     * @param message the dialog message
     */
    private static void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);

        Label label = new Label(message);
        label.setWrapText(true);
        label.setMaxWidth(400);

        alert.getDialogPane().setContent(label);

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
