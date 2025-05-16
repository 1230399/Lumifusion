package graphical;

import controller.CustomerController;
import controller.ReportToPDF;
import controller.ShowRequestController;
import domain.users.Role;
import domainDTO.CustomerDTO;
import domainDTO.ShowRequestDTO;
import graphical.master.FileLocs;
import graphical.master.GlobalGUIController;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import utils.NotificationService;
import utils.UnauthorizedException;

import java.awt.*;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;

public class ShowsGUI implements Initializable {

    @FXML
    private Button droneBtn;

    @FXML
    private Button calendarBtn;

    @FXML
    private Button showBtn;

    @FXML
    private Label locationLabel;

    @FXML
    private Button userBtn;

    @FXML
    private Button costumBtn;

    @FXML
    private TableView<ShowRequestDTO> tableShows;

    @FXML
    private TableColumn<ShowRequestDTO, String> idShowColumn;

    @FXML
    private TableColumn<ShowRequestDTO, String> customerShowColumn;

    @FXML
    private TableColumn<ShowRequestDTO, String> statusShowColumn;

    @FXML
    private ListView<ShowRequestDTO> showFiguresListView;


    @FXML
    private Label durationLabel;

    @FXML
    private Label scheduleLabel;

    @FXML
    private Label numberOfDronesLabel;

    @FXML
    private Button search;

    @FXML
    private Button edit;

    @FXML
    private TextField searchBar;

    @FXML
    private Button figBtn;

    private final ShowRequestController showRequestController = new ShowRequestController();
    private final CustomerController customerController = new CustomerController();

    private void loadShowRequests() {
        ShowRequestController showRequestController1 = new ShowRequestController();
        List<ShowRequestDTO> shows = showRequestController1.getAllShowRequests();
        ObservableList<ShowRequestDTO> observableShows = FXCollections.observableArrayList(shows);

        idShowColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().showRequestIdentifier));

        // Get customer name from VAT and display it instead of VAT number
        customerShowColumn.setCellValueFactory(cellData -> {
            String vatNumber = cellData.getValue().customerVatNumber;
            Long customerId = customerController.findCustomerByVat(vatNumber);
            if (customerId != null) {
                CustomerDTO customer = customerController.findCustomerByID(customerId);
                if (customer != null) {
                    return new SimpleStringProperty(customer.name);
                }
            }
            return new SimpleStringProperty(vatNumber); // Fallback to VAT if name can't be found
        });

        statusShowColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().status));

        tableShows.setItems(observableShows);
    }


    private void fillDetailLabels(ShowRequestDTO show) {
        durationLabel.setText(show.duration + " min");
        scheduleLabel.setText(show.schedule.toString());
        numberOfDronesLabel.setText(String.valueOf(show.numberOfDrones));
        locationLabel.setText(show.location.toString());

        // Se quiseres mostrar as figuras associadas (supondo que há essa info)
        ObservableList<ShowRequestDTO> items = FXCollections.observableArrayList();
        items.add(show); // neste exemplo, só usamos o próprio show; adapta se houver lista de figuras
        showFiguresListView.setItems(items);
    }


    @FXML
    void createNewRequestAction(ActionEvent event) throws IOException {
        GlobalGUIController.openNewScene(FileLocs.ADD_SHOW_REQUEST, "Create New Show Request");
        loadShowRequests();
    }

    @FXML
    void searchBarAction(ActionEvent event) {
        String query = searchBar.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            loadShowRequests();
            return;
        }

        List<ShowRequestDTO> allShows = showRequestController.getAllShowRequests();

        List<ShowRequestDTO> filteredShows = allShows.stream()
                .filter(show -> {
                    String vat = show.customerVatNumber;
                    Long customerId = customerController.findCustomerByVat(vat);
                    if (customerId != null) {
                        CustomerDTO customer = customerController.findCustomerByID(customerId);
                        if (customer != null && customer.name.toLowerCase().contains(query)) {
                            return true;
                        }
                    }
                    return false;
                })
                .toList();

        ObservableList<ShowRequestDTO> observableShows = FXCollections.observableArrayList(filteredShows);
        tableShows.setItems(observableShows);
    }

    @FXML
    void editAction(ActionEvent event) {
        ShowRequestDTO selectedShow = tableShows.getSelectionModel().getSelectedItem();

        if (selectedShow == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("No Selection");
            alert.setHeaderText(null);
            alert.setContentText("Please select a show request to edit.");
            alert.showAndWait();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(FileLocs.EDIT_SHOW_REQUEST.getPath()));
            Parent root = loader.load();

            EditShowRequestGUI editController = loader.getController();
            editController.loadShowRequest(selectedShow);

            Stage editStage = new Stage();
            editStage.setTitle("Edit Show Request");
            editStage.setResizable(false);
            editStage.initOwner(tableShows.getScene().getWindow());
            editStage.initModality(Modality.WINDOW_MODAL);

            editStage.getIcons().add(
                    new javafx.scene.image.Image(
                            GlobalGUIController.class.getResourceAsStream("/GUI/icons/Prancheta 8.png")
                    )
            );

            Scene scene = new Scene(root,
                    FileLocs.EDIT_SHOW_REQUEST.getI1(),
                    FileLocs.EDIT_SHOW_REQUEST.getI2()
            );
            editStage.setScene(scene);
            editStage.showAndWait();

            loadShowRequests();

        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Could not open the edit window.");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }




    @FXML
    void simulateAction(ActionEvent event) {
        //AINDA NÃO FEITO
        ReportToPDF.generateReport("simulate-show-" + System.currentTimeMillis() + ".pdf");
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
            GlobalGUIController.changeScene(FileLocs.CALENDAR);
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

    public void disableByRole() throws UnauthorizedException {
        costumBtn.setDisable(true);
        figBtn.setDisable(true);
        showBtn.setDisable(true);
        calendarBtn.setDisable(true);
        droneBtn.setDisable(true);
        userBtn.setDisable(true);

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

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            disableByRole();
        } catch (UnauthorizedException e) {
            throw new RuntimeException(e);
        }
        edit.setDisable(true);


        showFiguresListView.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(ShowRequestDTO item, boolean empty) {
                super.updateItem(item, empty);

            }
        });

        showFiguresListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                fillDetailLabels(newVal);
            }
        });

        tableShows.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            // Ativa o botão edit apenas quando algo está selecionado
            edit.setDisable(newSelection == null);

            if (newSelection != null) {
                fillDetailLabels(newSelection);
            }
        });

        loadShowRequests();
    }
}