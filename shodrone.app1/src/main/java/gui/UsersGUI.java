package gui;

import gui.master.FileLocs;
import gui.master.GlobalGUIController;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;
import utils.NotificationService;

import java.io.IOException;

public class UsersGUI {

    @FXML
    private Button deactivateUser;

    @FXML
    private Button search;

    @FXML
    private TableColumn<?, ?> enabledColumn;

    @FXML
    private Button activateUser;

    @FXML
    private TableColumn<?, ?> nameColumn;

    @FXML
    private TableColumn<?, ?> rolesColumn;

    @FXML
    private TextField searchBar;

    @FXML
    private ComboBox<?> statusFilterCombo;

    @FXML
    private TableColumn<?, ?> mailColumn;

    @FXML
    private TableColumn<?, ?> phoneColumn;

    @FXML
    void addNewUserAction(ActionEvent event) {

    }

    @FXML
    void deactivateAction(ActionEvent event) {

    }

    @FXML
    void activateUserAction(ActionEvent event) {

    }

    @FXML
    void searchBarAction(ActionEvent event) {

    }

    @FXML
    void statusFilterAction(ActionEvent event) {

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
}
