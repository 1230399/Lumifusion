package graphical;

import controller.DroneController;
import controller.MaintenanceController;
import domain.users.Role;
import domainDTO.DroneDTO;
import domainDTO.DroneLanguageDTO;
import domainDTO.DroneModelDTO;
import domainDTO.MaintenaceTypeDTO;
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

public class DroneGUI {
    private final DroneController controller = new DroneController();

    @FXML
    private Button droneBtn;

    @FXML
    private Button calendarBtn;

    @FXML
    private Button showBtn;

    @FXML
    private Button auditBtn;

    @FXML
    private Button userBtn;

    @FXML
    private Button costumBtn;

    @FXML
    private Button figBtn;

    @FXML
    private TableView<DroneModelDTO> droneModelsTable;

    @FXML
    private TableColumn<DroneModelDTO, String> modelNameColumn;

    @FXML
    private TableColumn<DroneModelDTO, String> modelDescriptionColumn;

    @FXML
    private TableColumn<DroneModelDTO, String> modelTypeColumn;

    @FXML
    private TableView<DroneDTO> dronesTable;

    @FXML
    private TableColumn<DroneDTO, String> serialNumberColumn;

    @FXML
    private TableColumn<DroneDTO, String> droneModelColumn;

    @FXML
    private TableColumn<DroneDTO, String> droneStatusColumn;

    @FXML
    private TableColumn<DroneDTO, String> removalReasonColumn;

    @FXML
    private TableColumn<DroneDTO, String> removalDateColumn;

    @FXML
    private Button addModelBtn;

    @FXML
    private Button addDroneBtn;

    @FXML
    private Button removeDroneBtn;

    @FXML
    private Button maintenanceBtn;

    @FXML
    private Button activateBtn;

    @FXML
    private Button markBrokenBtn;

    @FXML
    private TextField searchBar;

    @FXML
    private TextField searchBarDrones;

    @FXML
    private Button searchDrones;

    @FXML
    private Button searchBtn;

    @FXML
    void searchAction(ActionEvent event) {
        String query = searchBar.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            loadDroneModels();
            loadDrones();
            loadLanguages();
            refreshTypesTable();
            getDronesInMaintenance();
            return;
        }

        List<DroneModelDTO> filteredModels = controller.getAllDroneModels().stream()
                .filter(model -> model.modelName.toLowerCase().contains(query) ||
                        model.modelDescription.toLowerCase().contains(query) ||
                        model.type.getName().toLowerCase().contains(query))
                .toList();

        droneModelsTable.getItems().setAll(filteredModels);
    }

    @FXML
    void searchBarDronesAction(ActionEvent event) {
        String query = searchBarDrones.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            loadDroneModels();
            loadDrones();
            loadLanguages();
            refreshTypesTable();
            getDronesInMaintenance();
            return;
        }

        List<DroneDTO> filtered = controller.getAllDrones().stream()
                .filter(model ->
                        (model.modelName != null && model.modelName.toLowerCase().contains(query)) ||
                                (model.serialNumber != null && model.serialNumber.toLowerCase().contains(query)) ||
                                (model.droneStatus != null && model.droneStatus.toLowerCase().contains(query)) ||
                                (model.typeDesc != null && model.typeDesc.toLowerCase().contains(query)) ||
                                (model.acquisitionDate != null && model.acquisitionDate.toString().toLowerCase().contains(query)) ||
                                (model.removalDate != null && model.removalDate.toString().toLowerCase().contains(query)) ||
                                (model.removalReason != null && model.removalReason.toLowerCase().contains(query))
                )
                .toList();

        dronesTable.getItems().setAll(filtered);
    }

    @FXML
    void addModelAction(ActionEvent event) throws IOException {
        GlobalGUIController.openNewScene(FileLocs.ADD_MODEL, "Add New Drone Model");
        // Load initial data
        loadDroneModels();
        loadDrones();
        loadLanguages();
        refreshTypesTable();
        getDronesInMaintenance();
    }

    @FXML
    void addDroneAction(ActionEvent event) throws IOException {
        GlobalGUIController.openNewScene(FileLocs.ADD_DRONE, "Add New Drone");
        // Load initial data
        loadDroneModels();
        loadDrones();
        loadLanguages();
        refreshTypesTable();
        getDronesInMaintenance();
    }

    @FXML
    void searchBarAction(ActionEvent event) {
        String query = searchBar.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            loadDroneModels();
            loadDrones();
            loadLanguages();
            refreshTypesTable();
            getDronesInMaintenance();
            return;
        }

        List<DroneModelDTO> filteredModels = controller.getAllDroneModels().stream()
                .filter(model -> model.modelName.toLowerCase().contains(query) ||
                        model.modelDescription.toLowerCase().contains(query))
                .toList();
        droneModelsTable.getItems().setAll(filteredModels);

        List<DroneDTO> filteredDrones = controller.getAllDrones().stream()
                .filter(drone -> drone.serialNumber.toLowerCase().contains(query) ||
                        drone.droneStatus.toLowerCase().contains(query) ||
                        drone.modelName.toLowerCase().contains(query))
                .toList();
        dronesTable.getItems().setAll(filteredDrones);
    }

    @FXML
    void removeDroneAction(ActionEvent event) {
        DroneDTO selectedDrone = dronesTable.getSelectionModel().getSelectedItem();
        if (selectedDrone == null) {
            NotificationService.error("Please select a drone to remove");
            return;
        }

        String reason = showTextInput("Remove Drone", "Enter reason for removal:");
        if (reason != null && !reason.trim().isEmpty()) {
            boolean success = controller.removeDroneFromInventory(selectedDrone.serialNumber, reason);
            if (success) {
                DroneModelDTO selectedModel = droneModelsTable.getSelectionModel().getSelectedItem();
                if (selectedModel != null) {
                    loadDronesForModel(selectedModel);
                }
                // Load initial data
                loadDroneModels();
                loadDrones();
                loadLanguages();
                refreshTypesTable();
                getDronesInMaintenance();
            }
        }
    }

    @FXML
    void maintenanceAction(ActionEvent event) throws IOException {
        DroneDTO selectedDrone = dronesTable.getSelectionModel().getSelectedItem();
        if (selectedDrone == null) {
            NotificationService.error("Please select a drone to send to maintenance");
            return;
        }
        MaintenanceGUI.setDroneDTO(selectedDrone);
        GlobalGUIController.openNewScene(FileLocs.MAINTENANCE, "Select Maintenance Mode");

        DroneModelDTO selectedModel = droneModelsTable.getSelectionModel().getSelectedItem();
        if (selectedModel != null) {
            loadDronesForModel(selectedModel);
        }
        // Load initial data
        loadDroneModels();
        loadDrones();
        loadLanguages();
        refreshTypesTable();
        getDronesInMaintenance();
    }

    @FXML
    void activateAction(ActionEvent event) {
        DroneDTO selectedDrone = dronesTable.getSelectionModel().getSelectedItem();
        if (selectedDrone == null) {
            NotificationService.error("Please select a drone to activate");
            return;
        }

        boolean success = controller.restoreDroneFromMaintenance(selectedDrone.serialNumber);
        if (success) {
            DroneModelDTO selectedModel = droneModelsTable.getSelectionModel().getSelectedItem();
            if (selectedModel != null) {
                loadDronesForModel(selectedModel);
            }
            // Load initial data
            loadDroneModels();
            loadDrones();
            loadLanguages();
            refreshTypesTable();
            getDronesInMaintenance();
        }
    }

    @FXML
    void markBrokenAction(ActionEvent event) {
        DroneDTO selectedDrone = dronesTable.getSelectionModel().getSelectedItem();
        if (selectedDrone == null) {
            NotificationService.error("Please select a drone to mark as broken");
            return;
        }

        boolean success = controller.markDroneAsBroken(selectedDrone.serialNumber);
        if (success) {
            DroneModelDTO selectedModel = droneModelsTable.getSelectionModel().getSelectedItem();
            if (selectedModel != null) {
                loadDronesForModel(selectedModel);
            }
            loadDroneModels();
            loadDrones();
            loadLanguages();
            refreshTypesTable();
            getDronesInMaintenance();
        }
    }

    /*
    PARA AS LINGUAGENS
    */

    @FXML
    private Button addLangBtn;

    @FXML
    private TextArea validatorPluginTextArea;

    @FXML
    private TableColumn<DroneLanguageDTO, String> langVersColumn;

    @FXML
    private TableColumn<DroneLanguageDTO, String> langdesignColumn;

    @FXML
    private TableView<DroneLanguageDTO> languagesTable;

    @FXML
    void addLangAction(ActionEvent event) throws IOException {
        GlobalGUIController.openNewScene(FileLocs.ADD_DRONE_LANGUAGE, "Add New Drone Language");
        loadDroneModels();
        loadDrones();
        loadLanguages();
        refreshTypesTable();
        getDronesInMaintenance();
    }

    private void loadLanguagePluginForDrone(DroneLanguageDTO newVal) {
        validatorPluginTextArea.clear();
        validatorPluginTextArea.setText(newVal.pluginCode);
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
    void auditAction(ActionEvent event) {
        try {
            GlobalGUIController.changeScene(FileLocs.AUDIT);
        } catch (IOException e) {
            NotificationService.error(e.getMessage());
        }
    }

    @FXML
    void calendarAction(ActionEvent event) {
        try {
            GlobalGUIController.changeScene(FileLocs.CALENDAR);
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

    public void initialize() {
        try {
            disableByRole();
        } catch (UnauthorizedException e) {
            throw new RuntimeException(e);
        }

        // Setup drone models table
        modelNameColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().modelName));
        modelDescriptionColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().modelDescription));
        modelTypeColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().type.getName()));

        // Setup drones table
        serialNumberColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().serialNumber));
        droneModelColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().modelName));
        droneStatusColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().droneStatus));
        removalReasonColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().removalReason != null ?
                        data.getValue().removalReason : ""));
        removalDateColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().removalDate != null ?
                        data.getValue().removalDate.toString() : ""));

        langdesignColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().languageName));
        langVersColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().version));

        // Setup types table
        abbreviationColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().name));
        typeDescColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().description));

        // Setup maintenance table
        serialNumberMaintenanceColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().serialNumber));
        droneModelMaintenanceColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().modelName));
        droneStatusMaintenanceColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().droneStatus));
        maintenanceTypeColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().typeMaintenance));
        maintenanceDescColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().typeDesc));

        // Set up selection listeners
        droneModelsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean selected = newVal != null;
            addDroneBtn.setDisable(!selected);

            if (selected) {
                loadDronesForModel(newVal);
            } else {
                dronesTable.getItems().clear();
            }
        });

        dronesTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean selected = newVal != null;
            removeDroneBtn.setDisable(!selected);
            maintenanceBtn.setDisable(!selected);
            activateBtn.setDisable(!selected);
            markBrokenBtn.setDisable(!selected);

            // Additional logic for status-specific actions
            if (selected) {
                switch (newVal.droneStatus()) {
                    case ACTIVE:
                        maintenanceBtn.setDisable(false);
                        activateBtn.setDisable(true);
                        markBrokenBtn.setDisable(false);
                        break;
                    case MAINTENANCE:
                        maintenanceBtn.setDisable(true);
                        activateBtn.setDisable(false);
                        markBrokenBtn.setDisable(true);
                        break;
                    case BROKEN:
                        maintenanceBtn.setDisable(false);
                        activateBtn.setDisable(true);
                        markBrokenBtn.setDisable(true);
                        break;
                    case REMOVED:
                        removeDroneBtn.setDisable(true);
                        maintenanceBtn.setDisable(true);
                        activateBtn.setDisable(true);
                        markBrokenBtn.setDisable(true);
                        break;
                }
            }
        });

        typesTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean selected = newVal != null;
            editMaintenance.setDisable(!selected);
        });

        // Set up selection listeners
        languagesTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean selected = newVal != null;

            if (selected) {
                loadLanguagePluginForDrone(newVal);
            } else {
                dronesTable.getItems().clear();
            }
        });

        // Initialize button states
        removeDroneBtn.setDisable(true);
        maintenanceBtn.setDisable(true);
        activateBtn.setDisable(true);
        markBrokenBtn.setDisable(true);
        editMaintenance.setDisable(true);

        // Load initial data
        loadDroneModels();
        loadDrones();
        loadLanguages();
        refreshTypesTable();
        getDronesInMaintenance();
    }

    private void loadDroneModels() {
        DroneController controller = new DroneController();
        List<DroneModelDTO> models = controller.getAllDroneModels();
        dronesTable.getItems().clear();
        droneModelsTable.getItems().setAll(models);
    }

    private void loadDrones() {
        DroneController controller = new DroneController();
        List<DroneDTO> drones = controller.getAllDrones();
        dronesTable.getItems().clear();
        dronesTable.getItems().setAll(drones);
    }

    private void loadLanguages() {
        DroneController controller = new DroneController();
        List<DroneLanguageDTO> langs = controller.getAllDroneLanguages();
        languagesTable.getItems().clear();
        languagesTable.getItems().setAll(langs);
    }

    private void loadDronesForModel(DroneModelDTO model) {
        DroneController controller = new DroneController();
        List<DroneDTO> drones = controller.listActiveDronesByModel(model.getId());
        dronesTable.getItems().clear();
        dronesTable.getItems().setAll(drones);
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

    // FOR MAINTENANCES
    @FXML
    private Button searchBtnMaintenance;
    @FXML
    private Button createTypeMaintenance;
    @FXML
    private Button editMaintenance;
    @FXML
    private TextField searchBarMaintenance;

    @FXML
    private TableView<DroneDTO> maintenanceTable;

    @FXML
    private TableColumn<DroneDTO, String> serialNumberMaintenanceColumn;
    @FXML
    private TableColumn<DroneDTO, String> droneModelMaintenanceColumn;
    @FXML
    private TableColumn<DroneDTO, String> droneStatusMaintenanceColumn;
    @FXML
    private TableColumn<DroneDTO, String> maintenanceTypeColumn;
    @FXML
    private TableColumn<DroneDTO, String> maintenanceDescColumn;


    @FXML
    private TableColumn<MaintenaceTypeDTO, String> abbreviationColumn;
    @FXML
    private TableColumn<MaintenaceTypeDTO, String> typeDescColumn;
    @FXML
    private TableView<MaintenaceTypeDTO> typesTable;


    @FXML
    void createMaintenanceType(ActionEvent event) throws IOException {
        GlobalGUIController.openNewScene(FileLocs.ADD_MAINTENANCE, "Add New Maintenance Type");
        loadDroneModels();
        loadDrones();
        loadLanguages();
        refreshTypesTable();
        getDronesInMaintenance();
    }

    @FXML
    void editMaintenanceTypeAction(ActionEvent event) throws IOException {
        MaintenaceTypeDTO selected = typesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            NotificationService.warning("Please select a category to edit");
            return;
        }
        EditMaintenanceGUI.setMaintenaceTypeDTO(selected);

        GlobalGUIController.openNewScene(FileLocs.EDIT_MAINTENANCE, "Edit Maintenance Type: " + selected.name);
        loadDroneModels();
        loadDrones();
        loadLanguages();
        refreshTypesTable();
        getDronesInMaintenance();
    }

    @FXML
    void searchActionMaintenance(ActionEvent event) {
        String query = searchBarMaintenance.getText().trim().toLowerCase();

        MaintenanceController controller = new MaintenanceController();
        List<MaintenaceTypeDTO> allTypes = controller.getMaintenanceTypes();

        if (query.isEmpty()) {
            typesTable.getItems().setAll(allTypes);
            return;
        }

        List<MaintenaceTypeDTO> filtered = allTypes.stream()
                .filter(type ->
                        type.name.toLowerCase().contains(query) ||
                                type.description.toLowerCase().contains(query))
                .toList();

        typesTable.getItems().setAll(filtered);
    }

    void getDronesInMaintenance() {
        DroneController controller1 = new DroneController();
        List<DroneDTO> drones = controller1.getAllDronesInMaintenance();
        maintenanceTable.getItems().clear();
        maintenanceTable.getItems().addAll(drones);
    }

    void refreshTypesTable() {
        MaintenanceController controller = new MaintenanceController();
        List<MaintenaceTypeDTO> maintenaceTypeDTOS = controller.getMaintenanceTypes();
        typesTable.getItems().clear();
        typesTable.getItems().setAll(maintenaceTypeDTOS);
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
