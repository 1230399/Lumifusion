package graphical;

import controller.CustomerController;
import controller.ReportToPDF;
import controller.ShowRequestController;
import domain.users.Role;
import domainDTO.ShowRequestDTO;
import graphical.master.FileLocs;
import graphical.master.GlobalGUIController;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import utils.NotificationService;
import utils.UnauthorizedException;

import java.io.IOException;
import java.net.URL;
import java.util.List;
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
        List<ShowRequestDTO> showRequests = showRequestController.listAllShowRequests();
        ObservableList<ShowRequestDTO> observableList = FXCollections.observableArrayList(showRequests);
        tableShows.setItems(observableList);
        showFiguresListView.setItems(observableList); // mesmo conteúdo na ListView
    }

    private void fillDetailLabels(ShowRequestDTO show) {
        durationLabel.setText(show.getDurationSeconds() / 60 + " min");
        scheduleLabel.setText(show.getScheduleDate() + " " + show.getScheduleTime());
        numberOfDronesLabel.setText(String.valueOf(show.getNumberOfDrones()));
        locationLabel.setText(show.getLatitude() + ", " + show.getLongitude());
    }

    @FXML
    void createNewRequestAction(ActionEvent event) throws IOException {
        GlobalGUIController.openNewScene(FileLocs.ADD_SHOW_REQUEST, "Create New Show Request");
        loadShowRequests();
    }

    @FXML
    void searchBarAction(ActionEvent event) {

    }

    @FXML
    void editAction(ActionEvent event) {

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

        idShowColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getShowRequestIdentifier()));
        customerShowColumn.setCellValueFactory(data -> new SimpleStringProperty(customerController.findCustomerByID(data.getValue().getCustomerId()).name));
        statusShowColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus().name()));

        showFiguresListView.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(ShowRequestDTO item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getShowRequestIdentifier());
            }
        });

        showFiguresListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                fillDetailLabels(newVal);
            }
        });

        loadShowRequests();
    }
}
