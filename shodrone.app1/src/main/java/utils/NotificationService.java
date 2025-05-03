package utils;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.image.Image;
import javafx.stage.Stage;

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
