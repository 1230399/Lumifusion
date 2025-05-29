package graphical;

import controller.CustomerController;
import domain.users.Role;
import domainDTO.CustomerDTO;
import domainDTO.RepresentativeDTO;
import graphical.master.FileLocs;
import graphical.master.GlobalGUIController;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import utils.NotificationService;
import utils.UnauthorizedException;

import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class CustomersGUI {
    private final CustomerController controller = new CustomerController();

    @FXML
    private Button droneBtn;

    @FXML
    private Button calendarBtn;

    @FXML
    private Button showBtn;

    @FXML
    private Button userBtn;

    @FXML
    private Button auditBtn;

    @FXML
    private Button costumBtn;

    @FXML
    private Button figBtn;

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
                .filter(c -> c.vatNumber.toLowerCase().contains(query) ||
                        c.name.toLowerCase().contains(query) ||
                        c.type.toLowerCase().contains(query) ||
                        c.status.toLowerCase().contains(query) ||
                        c.address.toLowerCase().contains(query) ||
                        c.phoneNumber.toLowerCase().contains(query)
                )
                .toList();

        customersTable.getItems().setAll(customers);
    }

    @FXML
    void addNewCostumerAction(ActionEvent event) throws IOException {
        GlobalGUIController.openNewScene(FileLocs.ADD_COSTUMER, "Add New Costumer");
        loadCustomers();
    }


    @FXML
    void editPhoneRep(ActionEvent event) throws IOException {
        CustomerDTO selectedCustomer = customersTable.getSelectionModel().getSelectedItem();
        RepresentativeDTO selectedRep = repsTable.getSelectionModel().getSelectedItem();
        if (selectedCustomer == null || selectedRep == null) return;

        EditPhoneGUI.setRepresentativeToEdit(selectedCustomer, selectedRep);
        GlobalGUIController.openNewScene(FileLocs.EDIT_PHONE, "Edit Phone for " + selectedRep.name);
        loadRepresentativesForCustomer(selectedCustomer); // Refresh table
    }

    @FXML
    void editMailRep(ActionEvent event) throws IOException {
        CustomerDTO selectedCustomer = customersTable.getSelectionModel().getSelectedItem();
        RepresentativeDTO selectedRep = repsTable.getSelectionModel().getSelectedItem();
        if (selectedCustomer == null || selectedRep == null) return;

        EditMailGUI.setRepresentativeToEdit(selectedCustomer, selectedRep);
        GlobalGUIController.openNewScene(FileLocs.EDIT_MAIL, "Edit Email for " + selectedRep.name);
        loadRepresentativesForCustomer(selectedCustomer); // Refresh table
    }

    @FXML
    void disableRep(ActionEvent event) {
        CustomerDTO selectedCustomer = customersTable.getSelectionModel().getSelectedItem();
        RepresentativeDTO selectedRep = repsTable.getSelectionModel().getSelectedItem();
        if (selectedCustomer == null || selectedRep == null) return;

        controller.deativateRepresentative(selectedCustomer.internID, selectedRep.internID);
        loadRepresentativesForCustomer(selectedCustomer); // Refresh table
    }

    @FXML
    void addRepresentativeAction(ActionEvent event) throws IOException {
        CustomerDTO selected = customersTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        AddRepresentativeGUI.setCustomer(selected);
        GlobalGUIController.openNewScene(FileLocs.ADD_REP, "Add Representative for " + selected.name);
        loadRepresentativesForCustomer(selected);
    }

    @FXML
    void editCostumerAction(ActionEvent event) throws IOException {
    }

    @FXML
    void removeCostumerAction(ActionEvent event) throws IOException {
        CustomerDTO selected = customersTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        controller.deleteCustomer(selected.internID);
        loadCustomers();

    }

    @FXML
    void logoutAction(ActionEvent event) {
        try {
            GlobalGUIController.getAuthController().logout();
            GlobalGUIController.changeScene(FileLocs.LOGIN);
        } catch (IOException e) {
            NotificationService.error(e.getMessage());
        }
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
        try {
            GlobalGUIController.changeScene(FileLocs.SHOW);
        } catch (IOException e) {
            NotificationService.error(e.getMessage());
        }
    }

    @FXML
    void figuresAction(ActionEvent event) {
        try {
            GlobalGUIController.changeScene(FileLocs.FIGURE);
        } catch (IOException e) {
            NotificationService.error(e.getMessage());
        }
    }

    @FXML
    void dronesAction(ActionEvent event) {
        try {
            GlobalGUIController.changeScene(FileLocs.DRONES);
        } catch (IOException e) {
            NotificationService.error(e.getMessage());
        }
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

    @FXML
    void auditAction(ActionEvent event) {
        try {
            GlobalGUIController.changeScene(FileLocs.AUDIT);
        } catch (IOException e) {
            NotificationService.error(e.getMessage());
        }
    }

    public void initialize() {
        try {
            disableByRole();
        } catch (UnauthorizedException e) {
            throw new RuntimeException(e);
        }
        removeCostumer.setDisable(true);
        addRep.setDisable(true);
        editCostumer.setDisable(true);
        removeCostumer.setDisable(true);
        editPhoneRepButton.setDisable(true);
        editMailRepButton.setDisable(true);
        disableRepButton.setDisable(true);

        nameColumn.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().name));
        vatColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().vatNumber));
        phoneColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().phoneNumber));
        typeColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().type));
        statusColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().status));
        addressColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().address));

        nameColumnReps.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().name));
        positionColumnReps.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().position));
        phoneColumnReps.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().phoneNumber));
        mailColumnReps.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().email));
        statusColumnReps.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().active));

        customersTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean selected = newVal != null;
            removeCostumer.setDisable(!selected);
            addRep.setDisable(!selected);

            if (selected) {
                loadRepresentativesForCustomer(newVal);
                if (controller.verifyIdValidity(newVal.internID)) addRep.setDisable(true);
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
        CustomerController controller = new CustomerController();
        List<RepresentativeDTO> reps = controller.listCustomerRepresentatives(customer.internID);
        repsTable.getItems().clear();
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

    public void disableByRole() throws UnauthorizedException {
        costumBtn.setDisable(true);
        figBtn.setDisable(true);
        showBtn.setDisable(true);
        calendarBtn.setDisable(true);
        droneBtn.setDisable(true);
        userBtn.setDisable(true);
        auditBtn.setDisable(true);

        for (Role role : GlobalGUIController.getAuthController().getCurrentUser().getRoles()) {
            switch (role) {
                case ADMIN -> {
                    // ADMIN tem acesso total, ativa tudo
                    costumBtn.setDisable(false);
                    figBtn.setDisable(false);
                    showBtn.setDisable(false);
                    calendarBtn.setDisable(false);
                    droneBtn.setDisable(false);
                    userBtn.setDisable(false);
                    auditBtn.setDisable(false);
                }
                case CRM_MANAGER -> {
                    costumBtn.setDisable(false);
                    figBtn.setDisable(false);
                    showBtn.setDisable(false);
                    // calendarBtn e droneBtn não são ativados
                }
                case CRM_COLLABORATOR -> {
                    costumBtn.setDisable(false);
                    figBtn.setDisable(false);
                    showBtn.setDisable(false);
                    // droneBtn e userBtn continuam desativados
                }
                case SHOW_DESIGNER -> {
                    showBtn.setDisable(false);
                    calendarBtn.setDisable(false);
                    // outros permanecem como estavam
                }
                case DRONE_TECH -> {
                    droneBtn.setDisable(false);
                    calendarBtn.setDisable(false);
                    // outros permanecem como estavam
                }
                case CUSTOMER -> {
                    calendarBtn.setDisable(false);
                }
            }
        }
    }
}