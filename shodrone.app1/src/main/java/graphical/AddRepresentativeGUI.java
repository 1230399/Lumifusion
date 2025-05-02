package graphical;

import controller.CustomerController;
import domainDTO.CustomerDTO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class AddRepresentativeGUI {

    private final CustomerController controller = new CustomerController();
    private CustomerDTO customer;

    @FXML
    private TextField repPositionField;

    @FXML
    private TextField repLastNameField;

    @FXML
    private TextField repFirstNameField;

    @FXML
    private TextField repEmailField;

    @FXML
    private TextField repPhoneField;

    @FXML
    private TextField passwordFieldRep;

    public void setCustomer(CustomerDTO customer) {
        this.customer = customer;
    }

    @FXML
    void handleCancelAction(ActionEvent event) {
        ((Stage) repFirstNameField.getScene().getWindow()).close();
    }

    @FXML
    void handleSaveAction(ActionEvent event) {
        if (customer == null) return;

        controller.addCostumerRepresentative(
                customer.getInternID(),
                repFirstNameField.getText(),
                repLastNameField.getText(),
                repPositionField.getText(),
                repEmailField.getText(),
                repPhoneField.getText(),
                passwordFieldRep.getText()
        );

        ((Stage) repFirstNameField.getScene().getWindow()).close();
    }
}
