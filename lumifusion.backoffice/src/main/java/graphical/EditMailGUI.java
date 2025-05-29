package graphical;

import controller.CustomerController;
import domainDTO.CustomerDTO;
import domainDTO.RepresentativeDTO;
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

public class EditMailGUI implements Initializable {

    @FXML
    private Label designationLabel;

    @FXML
    private TextField mailField;

    private static RepresentativeDTO rep = null;
    private static CustomerDTO customer = null;
    private CustomerController controller;


    public static void setRepresentativeToEdit(CustomerDTO cust, RepresentativeDTO edit) {
        rep = edit;
        customer = cust;
    }

    @FXML
    private void handleCancelAction() {
        closeWindow();
    }

    private void closeWindow() {
        ((Stage) mailField.getScene().getWindow()).close();
    }

    @FXML
    void handleSaveAction(ActionEvent event) {
        String newEmail = mailField.getText();
        if (newEmail != null && !newEmail.trim().isEmpty()) {
            if (controller.changeEmail(customer.internID, rep.internID, newEmail)) closeWindow();
        } else {
            NotificationService.error("Please enter a valid email address.");
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        controller = new CustomerController();
        setupTooltips();
        mailField.setText(rep.email);
    }

    private void setupTooltips() {
        Tooltip emailTooltip = new Tooltip("Email must:\n"
                + "- Not be empty\n"
                + "- Be in a valid format (e.g., user@example.com)\n"
                + "- Contain only letters, digits, '+', '_', '.', or '-' before '@'\n"
                + "- Use 'shodrone.com' domain if required");

        installTooltip(designationLabel, mailField, emailTooltip);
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
