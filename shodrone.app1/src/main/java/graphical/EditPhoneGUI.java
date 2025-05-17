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

public class EditPhoneGUI implements Initializable {

    @FXML
    private Label designationLabel;

    @FXML
    private TextField phoneField;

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
        ((Stage) phoneField.getScene().getWindow()).close();
    }

    @FXML
    void handleSaveAction(ActionEvent event) {
        String newPhone = phoneField.getText();
        if (newPhone != null && !newPhone.trim().isEmpty()) {
            if (controller.changePhoneNumber(customer.internID, rep.internID, newPhone)) closeWindow();
        } else {
            NotificationService.error("Please enter a valid phone number");
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        controller = new CustomerController();
        setupTooltips();
        //phoneField.setText(rep.phoneNumber);
    }

    private void setupTooltips() {
        Tooltip phoneTooltip = new Tooltip("Phone number must:\n"
                + "- Contain only digits, spaces, hyphens or parentheses\n"
                + "- Contain between 6 and 15 digits (excluding formatting)\n"
                + "- Not be empty");

        installTooltip(designationLabel, phoneField, phoneTooltip);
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
