package graphical;

import controller.UserManagementController;
import domain.users.Role;
import domainDTO.UserDTO;
import graphical.master.FileLocs;
import graphical.master.GlobalGUIController;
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

public class UsersGUI implements Initializable {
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
    private Button deactivateUser;

    @FXML
    private Button search;

    @FXML
    private TableColumn<UserDTO, Boolean> enabledColumn;

    @FXML
    private Button activateUser;

    @FXML
    private TableColumn<UserDTO, String> nameColumn;

    @FXML
    private TableColumn<UserDTO, List<Role>> rolesColumn;

    @FXML
    private TextField searchBar;

    @FXML
    private ComboBox<String> statusFilterCombo;

    @FXML
    private TableColumn<UserDTO, String> mailColumn;

    @FXML
    private TableColumn<UserDTO, String> phoneColumn;

    @FXML
    private TableView<UserDTO> tableUsers;

    private UserManagementController userController;
    private ObservableList<UserDTO> usersData;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            disableByRole();
        } catch (UnauthorizedException e) {
            throw new RuntimeException(e);
        }
        userController = new UserManagementController();

        // Initialize status filter combo box
        statusFilterCombo.setItems(FXCollections.observableArrayList("All", "Active", "Inactive"));
        statusFilterCombo.getSelectionModel().selectFirst();

        // Set up table columns using custom cell value factories instead of PropertyValueFactory
        // This allows direct access to public fields instead of using getters
        enabledColumn.setCellValueFactory(cellData -> {
            // Create a SimpleBooleanProperty directly from the isActive boolean field
            return new javafx.beans.property.SimpleBooleanProperty(cellData.getValue().isActive);
        });

        mailColumn.setCellValueFactory(cellData -> {
            return new javafx.beans.property.SimpleStringProperty(cellData.getValue().email);
        });

        nameColumn.setCellValueFactory(cellData -> {
            return new javafx.beans.property.SimpleStringProperty(cellData.getValue().name);
        });

        phoneColumn.setCellValueFactory(cellData -> {
            return new javafx.beans.property.SimpleStringProperty(cellData.getValue().phoneNumber);
        });

        rolesColumn.setCellValueFactory(cellData -> {
            return new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().roles);
        });

        // Custom renderer for boolean column (enabled/disabled)
        enabledColumn.setCellFactory(column -> new TableCell<UserDTO, Boolean>() {
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item ? "Active" : "Inactive");
                }
            }
        });

        // Custom renderer for roles column
        rolesColumn.setCellFactory(column -> new TableCell<UserDTO, List<Role>>() {
            @Override
            protected void updateItem(List<Role> roles, boolean empty) {
                super.updateItem(roles, empty);
                if (empty || roles == null) {
                    setText(null);
                } else {
                    StringBuilder rolesText = new StringBuilder();
                    for (int i = 0; i < roles.size(); i++) {
                        rolesText.append(roles.get(i).name());
                        if (i < roles.size() - 1) {
                            rolesText.append(", ");
                        }
                    }
                    setText(rolesText.toString());
                }
            }
        });

        // Load user data
        refreshUserTable();

        // Listen for table selection changes to enable/disable buttons
        tableUsers.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            boolean hasSelection = newSelection != null;
            if (hasSelection) {
                deactivateUser.setDisable(!newSelection.isActive);
                activateUser.setDisable(newSelection.isActive);
            } else {
                deactivateUser.setDisable(true);
                activateUser.setDisable(true);
            }
        });

        // Initially disable buttons
        deactivateUser.setDisable(true);
        activateUser.setDisable(true);
    }

    private void refreshUserTable() {
        userController = new UserManagementController();
        List<UserDTO> users = userController.getAllUsers();
        usersData = FXCollections.observableArrayList(users);
        tableUsers.setItems(usersData);
    }

    @FXML
    void addNewUserAction(ActionEvent event) throws IOException {
        GlobalGUIController.openNewScene(FileLocs.ADD_USER, "Add New User");
        refreshUserTable();
    }

    @FXML
    void deactivateAction(ActionEvent event) {
        UserDTO selectedUser = tableUsers.getSelectionModel().getSelectedItem();
        if (selectedUser != null) {
            try {
                boolean success = userController.disableUser(selectedUser.id);
                if (success) {
                    NotificationService.info("User deactivated successfully");
                    refreshUserTable();
                } else {
                    NotificationService.error("Failed to deactivate user");
                }
            } catch (IllegalArgumentException e) {
                NotificationService.error(e.getMessage());
            }
        } else {
            NotificationService.error("No user selected");
        }
    }

    @FXML
    void activateUserAction(ActionEvent event) {
        UserDTO selectedUser = tableUsers.getSelectionModel().getSelectedItem();
        if (selectedUser != null) {
            boolean success = userController.enableUser(selectedUser.id);
            if (success) {
                NotificationService.info("User activated successfully");
                refreshUserTable();
            } else {
                NotificationService.error("Failed to activate user");
            }
        } else {
            NotificationService.error("No user selected");
        }
    }

    @FXML
    void searchBarAction(ActionEvent event) {
        String searchText = searchBar.getText().toLowerCase().trim();
        if (searchText.isEmpty()) {
            refreshUserTable();
            return;
        }

        // Try to filter by email first, then by name if no results
        List<UserDTO> filteredUsers = userController.filterByEmail(searchText);
        if (filteredUsers.isEmpty()) {
            filteredUsers = userController.filterByName(searchText);
        }

        usersData = FXCollections.observableArrayList(filteredUsers);
        tableUsers.setItems(usersData);
    }

    @FXML
    void statusFilterAction(ActionEvent event) {
        String selected = statusFilterCombo.getValue();
        if (selected == null) return;

        List<UserDTO> filteredUsers;
        switch (selected) {
            case "Active":
                filteredUsers = userController.filterByStatus(true);
                break;
            case "Inactive":
                filteredUsers = userController.filterByStatus(false);
                break;
            default:
                filteredUsers = userController.getAllUsers();
                break;
        }

        usersData = FXCollections.observableArrayList(filteredUsers);
        tableUsers.setItems(usersData);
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
    void auditAction(ActionEvent event) {
        try {
            GlobalGUIController.changeScene(FileLocs.AUDIT);
        } catch (IOException e) {
            NotificationService.error(e.getMessage());
        }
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