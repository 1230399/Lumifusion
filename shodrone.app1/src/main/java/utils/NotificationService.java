package utils;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

import java.util.Collection;
import java.util.Objects;

public abstract class NotificationService {

    public static void warning(String message) {
        showAlert(AlertType.WARNING, "WARNING", message);
    }

    public static void info(String message) {
        showAlert(AlertType.INFORMATION, "INFORMATION", message);
    }

    public static void error(String message) {
        showAlert(AlertType.ERROR, "ERROR", message);
    }

    private static void showAlert(AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.getDialogPane().getStylesheets().add(
                Objects.requireNonNull(NotificationService.class.getResource("/GUI/stylesheets/alert-styles.css")).toExternalForm()
        );
        alert.getDialogPane().getStyleClass().add("alert-dialog");
        alert.showAndWait();
    }


}
