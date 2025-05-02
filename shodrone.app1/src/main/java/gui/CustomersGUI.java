package gui;

import controller.CustomerController;
import domainDTO.CustomerDTO;
import domainDTO.RepresentativeDTO;
import gui.master.FileLocs;
import gui.master.GlobalGUIController;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import utils.NotificationService;

import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class CustomersGUI {
    private final CustomerController controller = new CustomerController();

    @FXML
    private TableView<CustomerDTO> customersTable;

    @FXML
    private TableColumn<CustomerDTO, String> addressColumn;

    @FXML
    private Button search;

    @FXML
    private Button editPhoneRepButton;

    @FXML
    private Button editMailRepButton;

    @FXML
    private Button disableRepButton;

    @FXML
    private Button removeCostumer;

    @FXML
    private TableColumn<CustomerDTO, String> nameColumn;

    @FXML
    private TableColumn<CustomerDTO, String> statusColumn;

    @FXML
    private TextField searchBar;

    @FXML
    private Button addRep;

    @FXML
    private Button editCostumer;

    @FXML
    private TableColumn<CustomerDTO, String> typeColumn;

    @FXML
    private TableColumn<CustomerDTO, String> vatColumn;

    @FXML
    private TableColumn<CustomerDTO, String> phoneColumn;

    @FXML
    private TableView<RepresentativeDTO> repsTable;

    @FXML
    private TableColumn<RepresentativeDTO, String> statusColumnReps;

    @FXML
    private TableColumn<RepresentativeDTO, String> nameColumnReps;

    @FXML
    private TableColumn<RepresentativeDTO, String> positionColumnReps;

    @FXML
    private TableColumn<RepresentativeDTO, String> phoneColumnReps;

    @FXML
    private TableColumn<RepresentativeDTO, String> mailColumnReps;

    @FXML
    void searchBarAction(ActionEvent event) {
        String query = searchBar.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            loadCustomers();
            return;
        }

        List<CustomerDTO> customers = controller.getAllCostumers().stream()
                .filter(c -> c.vatNumber.getVat().toLowerCase().contains(query) ||
                        c.getName().getFirstName().toLowerCase().contains(query) ||
                        c.getName().getLastName().toLowerCase().contains(query) ||
                        c.type.name().toLowerCase().contains(query) ||
                        c.status.name().toLowerCase().contains(query) ||
                        c.address.getCountry().getCountry().getName().toLowerCase().contains(query) ||
                        c.address.getCity().getCity().toLowerCase().contains(query) ||
                        c.address.getStreet().getStreet().toLowerCase().contains(query) ||
                        c.address.getZipCode().getZip().toLowerCase().contains(query) ||
                        c.phoneNumber.getNumber().toLowerCase().contains(query)
                )
                .toList();

        customersTable.getItems().setAll(customers);
    }

    @FXML
    void addNewCostumerAction(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/GUI/addCustomer-view.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Add New Costumer");
            stage.setScene(new Scene(root));
            stage.show();


        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @FXML
    void editPhoneRep(ActionEvent event) {
        CustomerDTO selectedCustomer = customersTable.getSelectionModel().getSelectedItem();
        RepresentativeDTO selectedRep = repsTable.getSelectionModel().getSelectedItem();
        if (selectedCustomer == null || selectedRep == null) return;

        String newPhone = showTextInput("Edit Phone", "Enter new phone number:");
        if (newPhone != null && !newPhone.trim().isEmpty()) {
            controller.changePhoneNumber(selectedCustomer.getInternID(), selectedRep.internID, newPhone);
            loadRepresentativesForCustomer(selectedCustomer); // Refresh table
        }
    }

    @FXML
    void editMailRep(ActionEvent event) {
        CustomerDTO selectedCustomer = customersTable.getSelectionModel().getSelectedItem();
        RepresentativeDTO selectedRep = repsTable.getSelectionModel().getSelectedItem();
        if (selectedCustomer == null || selectedRep == null) return;

        String newEmail = showTextInput("Edit Email", "Enter new email address:");
        if (newEmail != null && !newEmail.trim().isEmpty()) {
            controller.changeEmail(selectedCustomer.getInternID(), selectedRep.internID, newEmail);
            loadRepresentativesForCustomer(selectedCustomer); // Refresh table
        }
    }

    @FXML
    void disableRep(ActionEvent event) {
        CustomerDTO selectedCustomer = customersTable.getSelectionModel().getSelectedItem();
        RepresentativeDTO selectedRep = repsTable.getSelectionModel().getSelectedItem();
        if (selectedCustomer == null || selectedRep == null) return;

        controller.deativateRepresentative(selectedCustomer.getInternID(), selectedRep.internID);
        loadRepresentativesForCustomer(selectedCustomer); // Refresh table
    }

    @FXML
    void addRepresentativeAction(ActionEvent event) {
        CustomerDTO selected = customersTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Add Representative");

        TextField firstName = new TextField();
        TextField lastName = new TextField();
        TextField position = new TextField();
        TextField email = new TextField();
        TextField phone = new TextField();

        GridPane grid = new GridPane();
        grid.setVgap(10);
        grid.setHgap(10);
        grid.add(new Label("First Name:"), 0, 0);
        grid.add(firstName, 1, 0);
        grid.add(new Label("Last Name:"), 0, 1);
        grid.add(lastName, 1, 1);
        grid.add(new Label("Position:"), 0, 2);
        grid.add(position, 1, 2);
        grid.add(new Label("Email:"), 0, 3);
        grid.add(email, 1, 3);
        grid.add(new Label("Phone:"), 0, 4);
        grid.add(phone, 1, 4);

        dialog.getDialogPane().setContent(grid);
        ButtonType submitBtn = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(submitBtn, ButtonType.CANCEL);

        dialog.setResultConverter(button -> {
            if (button == submitBtn) {
                controller.addCostumerRepresentative(
                        selected.getInternID(),
                        firstName.getText(),
                        lastName.getText(),
                        position.getText(),
                        email.getText(),
                        phone.getText()
                );
            }
            return null;
        });
        dialog.getDialogPane().getStylesheets().add(
                Objects.requireNonNull(getClass().getResource("/GUI/stylesheets/alert-styles.css")).toExternalForm()
        );
        dialog.getDialogPane().getStyleClass().add("alert-dialog");
        dialog.showAndWait();
        loadRepresentativesForCustomer(selected);
    }

    @FXML
    void editCostumerAction(ActionEvent event) {

    }

    @FXML
    void removeCostumerAction(ActionEvent event) {

    }

    @FXML
    void logoutAction(ActionEvent event) {

    }

    @FXML
    void costumersAction(ActionEvent event) {
        try {
            GlobalGUIController.changeScene(FileLocs.CUSTOMERS);
        } catch (IOException e) {
            NotificationService.error(e.getMessage());
        }
    }

    @FXML
    void showsAction(ActionEvent event) {
        /*
        try {
            GlobalGUIController.changeScene(FileLocs.CUSTOMERS);
        } catch (IOException e) {
            NotificationService.error(e.getMessage());
        }
         */
    }

    @FXML
    void figuresAction(ActionEvent event) {
        /*
        try {
            GlobalGUIController.changeScene(FileLocs.CUSTOMERS);
        } catch (IOException e) {
            NotificationService.error(e.getMessage());
        }
         */
    }

    @FXML
    void dronesAction(ActionEvent event) {
                /*
        try {
            GlobalGUIController.changeScene(FileLocs.CUSTOMERS);
        } catch (IOException e) {
            NotificationService.error(e.getMessage());
        }
         */
    }

    @FXML
    void calendarAction(ActionEvent event) {
        /*
        try {
            GlobalGUIController.changeScene(FileLocs.CUSTOMERS);
        } catch (IOException e) {
            NotificationService.error(e.getMessage());
        }
         */
    }

    @FXML
    void usersAction(ActionEvent event) {
        try {
            GlobalGUIController.changeScene(FileLocs.USERS);
        } catch (IOException e) {
            NotificationService.error(e.getMessage());
        }
    }

    public void initialize() {
        removeCostumer.setDisable(true);
        addRep.setDisable(true);
        editCostumer.setDisable(true);
        editPhoneRepButton.setDisable(true);
        editMailRepButton.setDisable(true);
        disableRepButton.setDisable(true);

        nameColumn.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getName().getFirstName() + " " + data.getValue().getName().getLastName()));
        vatColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().vatNumber.getVat()));
        phoneColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPhoneNumber().getNumber()));
        typeColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().type.name()));
        statusColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().status.name()));
        addressColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().address.getStreet().getStreet()));

        nameColumnReps.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().name.getFirstName() + " " + data.getValue().name.getLastName()));
        positionColumnReps.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().position.getPosition()));
        phoneColumnReps.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().phoneNumber.getNumber()));
        mailColumnReps.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().email.getEmail()));
        statusColumnReps.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().active ? "Active" : "Disabled"));

        customersTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean selected = newVal != null;
            removeCostumer.setDisable(!selected);
            addRep.setDisable(!selected);

            if (selected) {
                loadRepresentativesForCustomer(newVal);
            } else {
                repsTable.getItems().clear();
            }
        });

        repsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean selected = newVal != null;
            editPhoneRepButton.setDisable(!selected);
            editMailRepButton.setDisable(!selected);
            disableRepButton.setDisable(!selected);
        });


        loadCustomers();
    }

    private void loadRepresentativesForCustomer(CustomerDTO customer) {
        List<RepresentativeDTO> reps = controller.listCustomerRepresentatives(customer.getInternID());
        repsTable.getItems().setAll(reps);
    }

    private void loadCustomers() {
        List<CustomerDTO> customers = controller.getAllCostumers();
        customersTable.getItems().setAll(customers);
    }

    private String showTextInput(String title, String content) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle(title);
        dialog.setHeaderText(null);
        dialog.setContentText(content);
        dialog.getDialogPane().getStylesheets().add(
                Objects.requireNonNull(getClass().getResource("/GUI/stylesheets/alert-styles.css")).toExternalForm()
        );
        dialog.getDialogPane().getStyleClass().add("alert-dialog");
        Optional<String> result = dialog.showAndWait();
        return result.orElse(null);
    }
}