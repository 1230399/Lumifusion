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
 * Provides methods for showing different types of alerts and handling both GUI and non-GUI contexts.
 */
public abstract class NotificationService {
    private static final Logger LOGGER = Logger.getLogger(NotificationService.class.getName());
    private static boolean testMode = false; // Flag para modo de teste

    /**
     * Enables test mode which logs messages instead of showing dialog boxes.
     * Useful for automated testing environments.
     */
    public static void enableTestMode() {
        testMode = true;
    }

    /**
     * Disables test mode and returns to normal dialog box display.
     */
    public static void disableTestMode() {
        testMode = false;
    }

    /**
     * Shows a warning notification or logs a warning message.
     * In test mode, messages are logged instead of displayed.
     * In JavaFX thread, shows an alert dialog.
     * In non-JavaFX thread, logs the message.
     *
     * @param message the warning message to display or log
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
     * Shows an informational notification or logs an info message.
     * In test mode, messages are logged instead of displayed.
     * In JavaFX thread, shows an alert dialog.
     * In non-JavaFX thread, logs the message.
     *
     * @param message the information message to display or log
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
     * Shows an error notification or logs an error message.
     * In test mode, messages are logged instead of displayed.
     * In JavaFX thread, shows an alert dialog.
     * In non-JavaFX thread, logs the message.
     *
     * @param message the error message to display or log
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
     * Shows a success notification or logs a success message.
     * In test mode, messages are logged instead of displayed.
     * In JavaFX thread, shows an alert dialog.
     * In non-JavaFX thread, logs the message.
     *
     * @param message the success message to display or log
     */
    public static void success(String message) {
        if (testMode) {
            LOGGER.info("Test Mode - Success: " + message); // Log no modo de teste
        } else if (Platform.isFxApplicationThread()) {
            showAlert(Alert.AlertType.INFORMATION, "SUCCESS", message);
        } else {
            LOGGER.info(message); // Log para threads não-JavaFX
        }
    }

    /**
     * Shows an alert dialog with the specified type and message.
     * Only for use in JavaFX application thread.
     *
     * @param type    the type of alert (WARNING, ERROR, INFORMATION, etc.)
     * @param title   the title of the alert dialog
     * @param message the message to display in the alert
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
