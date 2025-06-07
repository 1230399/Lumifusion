package graphical;

import controller.CustomerController;
import domain.costumer.StatusCostumer;
import domainDTO.CustomerDTO;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import utils.NotificationService;

import java.net.URL;
import java.util.Arrays;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class CustomerStatusGUI implements Initializable {

    @FXML
    private Label designationLabel;

    @FXML
    private ComboBox<StatusCostumer> comboBoxStatus;

    // Assumindo que você tem referências para estes objetos
    private CustomerController controller;

    private static CustomerDTO customerDTO;

    public static void setCustomerDTO(CustomerDTO customer) {
        customerDTO = customer;
    }

    @FXML
    void handleCancelAction(ActionEvent event) {
        closeWindow();
    }

    @FXML
    void handleSaveAction(ActionEvent event) {
        try {
            StatusCostumer selectedStatus = comboBoxStatus.getSelectionModel().getSelectedItem();
            if (selectedStatus != null) {
                if (controller.changeStatus(customerDTO.internID, selectedStatus)) {
                    closeWindow();
                } else {
                    NotificationService.error("Error occurred while saving: " + customerDTO.name);
                }
            } else {
                NotificationService.error("Please select a status to change.");
            }
        } catch (Exception e) {
            NotificationService.error("Error changing status: " + e.getMessage());
        }
    }

    private void closeWindow() {
        Stage stage = (Stage) comboBoxStatus.getScene().getWindow();
        stage.close();
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        controller = new CustomerController();
        comboBoxStatus.setItems(FXCollections.observableArrayList(
                Arrays.stream(StatusCostumer.values())
                        .filter(status -> status != StatusCostumer.CREATED && status != StatusCostumer.DELETED)
                        .collect(Collectors.toList())
        ));
    }
}