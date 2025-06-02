package graphical;

import controller.FigureCatalogueController;
import controller.ShowProposalController;
import domainDTO.DocumentDTO;
import domainDTO.FigureDTO;
import domainDTO.ShowRequestDTO;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Callback;
import utils.NotificationService;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class AddShowProposalGUI implements Initializable {

    @FXML
    private Label showRequestIdLabel;
    @FXML
    private Label customerLabel;
    @FXML
    private TextField numberOfDronesField;
    @FXML
    private TextField durationField;
    @FXML
    private DatePicker scheduleDateField;
    @FXML
    private TextField scheduleTimeField;
    @FXML
    private TextField longitudeField;
    @FXML
    private TextField latitudeField;
    @FXML
    private TextArea descriptionField;
    @FXML
    private Button editRequestBtn;
    @FXML
    private ComboBox<DocumentDTO> templateContent;
    @FXML
    private TextField priceField;
    @FXML
    private Button saveProposalBtn;
    @FXML
    private Button cancelBtn;

    @FXML
    private TableView<FigureDTO> selectedFiguresTable;
    @FXML
    private Button removeFigureButton;
    @FXML
    private TableColumn<FigureDTO, String> codeSelectedColumn;
    @FXML
    private TableColumn<FigureDTO, String> codeAvailableColumn;
    @FXML
    private TableColumn<FigureDTO, String> descAvailableColumn;
    @FXML
    private TableView<FigureDTO> availableFiguresTable;
    @FXML
    private TableColumn<FigureDTO, String> descSelectedColumn;
    @FXML
    private Button addFigureButton;

    // Data
    private static ShowRequestDTO selectedShowRequest;
    private ShowProposalController controller;
    private boolean isEditingRequest = false;
    private ObservableList<FigureDTO> availableFigures = FXCollections.observableArrayList();
    private ObservableList<FigureDTO> selectedFigures = FXCollections.observableArrayList();
    private FigureCatalogueController figureCatalogueController;

    public static void setShowRequestDTO(ShowRequestDTO showRequest) {
        selectedShowRequest = showRequest;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        controller = new ShowProposalController();
        figureCatalogueController = new FigureCatalogueController();

        // Setup template ComboBox
        setupTemplateComboBox();
        loadTemplates();

        codeAvailableColumn.setCellValueFactory(cd ->
                new ReadOnlyStringWrapper(cd.getValue().catalogCode));
        descAvailableColumn.setCellValueFactory(cd ->
                new ReadOnlyStringWrapper(cd.getValue().description));

        codeSelectedColumn.setCellValueFactory(cd ->
                new ReadOnlyStringWrapper(cd.getValue().catalogCode));
        descSelectedColumn.setCellValueFactory(cd ->
                new ReadOnlyStringWrapper(cd.getValue().description));

        availableFiguresTable.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        selectedFiguresTable.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        loadAvailableFigures();

        availableFiguresTable.setItems(availableFigures);
        selectedFiguresTable.setItems(selectedFigures);

        if (selectedShowRequest != null) {
            populateShowRequestInfo();
        }
    }

    private void loadAvailableFigures() {
        try {
            if (selectedShowRequest != null && selectedShowRequest.figures != null) {
                List<FigureDTO> list1 = figureCatalogueController.getFiguresByCode(selectedShowRequest.figures);
                selectedFigures.setAll(list1);

                List<FigureDTO> allFigures = figureCatalogueController.activePublicFigures();
                availableFigures.setAll(allFigures);
            }
        } catch (Exception e) {
            NotificationService.error("Failed loading the figures: " + e.getMessage());
        }
    }

    private void setupTemplateComboBox() {
        // Custom cell factory for displaying items in the dropdown
        templateContent.setCellFactory(new Callback<ListView<DocumentDTO>, ListCell<DocumentDTO>>() {
            @Override
            public ListCell<DocumentDTO> call(ListView<DocumentDTO> param) {
                return new ListCell<DocumentDTO>() {
                    @Override
                    protected void updateItem(DocumentDTO item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            setText(null);
                            setGraphic(null);
                        } else {
                            // Create a VBox with name and preview
                            VBox content = new VBox(3);
                            content.setStyle("-fx-padding: 5px;");

                            Label nameLabel = new Label(item.name + " (" + item.language + ")");
                            nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #212529;");

                            Label previewLabel = new Label(item.preview);
                            previewLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #6c757d;");
                            previewLabel.setWrapText(true);
                            previewLabel.setMaxWidth(300);

                            content.getChildren().addAll(nameLabel, previewLabel);
                            setGraphic(content);
                            setText(null);
                        }
                    }
                };
            }
        });

        // Custom button cell for showing selected item
        templateContent.setButtonCell(new ListCell<DocumentDTO>() {
            @Override
            protected void updateItem(DocumentDTO item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("Choose a template");
                    setStyle("-fx-text-fill: #6c757d;");
                } else {
                    setText(item.name + " (" + item.language + ")");
                    setStyle("-fx-text-fill: #212529;");
                }
            }
        });
    }

    private void loadTemplates() {
        try {
            List<DocumentDTO> templates = controller.getDocumentDTOs();
            templateContent.getItems().clear();
            templateContent.getItems().addAll(templates);
        } catch (Exception e) {
            NotificationService.error("Failed to load templates: " + e.getMessage());
        }
    }

    private void populateShowRequestInfo() {
        showRequestIdLabel.setText(selectedShowRequest.showRequestIdentifier);
        customerLabel.setText(selectedShowRequest.customerVatNumber);
        numberOfDronesField.setText(String.valueOf(selectedShowRequest.numberOfDrones));
        durationField.setText(String.valueOf(selectedShowRequest.duration));

        // Parse schedule
        String[] scheduleParts = selectedShowRequest.schedule.split(" ");
        if (scheduleParts.length >= 2) {
            try {
                scheduleDateField.setValue(LocalDate.parse(scheduleParts[0]));
                scheduleTimeField.setText(scheduleParts[1]);
            } catch (Exception e) {
                NotificationService.warning("Could not parse schedule: " + selectedShowRequest.schedule);
            }
        }

        longitudeField.setText(String.valueOf(selectedShowRequest.longitude));
        latitudeField.setText(String.valueOf(selectedShowRequest.latitude));
        descriptionField.setText(selectedShowRequest.description);

        setFieldsEditable(false);
    }

    private void setFieldsEditable(boolean editable) {
        // Update field states
        numberOfDronesField.setDisable(!editable);
        durationField.setDisable(!editable);
        scheduleDateField.setDisable(!editable);
        scheduleTimeField.setDisable(!editable);
        longitudeField.setDisable(!editable);
        latitudeField.setDisable(!editable);
        descriptionField.setDisable(!editable);
    }

    @FXML
    private void editRequestAction(ActionEvent event) {
        if (!isEditingRequest) {
            // Entrar no modo de edição
            isEditingRequest = true;
            editRequestBtn.setText("Save");
            setFieldsEditable(true);
            //NotificationService.info("Edit mode enabled. Modify the fields as needed.");
        } else {
            // Tentar salvar e sair do modo de edição
            if (validateRequestFields()) {
                isEditingRequest = false;
                editRequestBtn.setText("Edit");
                setFieldsEditable(false);
                NotificationService.info("Request changes saved locally.");
            } else {
                // Opcional: manter em modo de edição caso a validação falhe
                NotificationService.warning("Please correct the highlighted fields.");
            }
        }
    }

    @FXML
    private void saveProposalAction(ActionEvent event) {
        if (validateForm()) {
            try {
                DocumentDTO documentDTO = templateContent.getValue();

                int numberOfDrones = Integer.parseInt(numberOfDronesField.getText().trim());
                int duration = Integer.parseInt(durationField.getText().trim());
                LocalDate scheduleDate = scheduleDateField.getValue();
                LocalTime scheduleTime = scheduleTimeField.getText().isEmpty() ?
                        null : LocalTime.parse(scheduleTimeField.getText().trim());
                double latitude = Double.parseDouble(latitudeField.getText().trim());
                double longitude = Double.parseDouble(longitudeField.getText().trim());
                double price = Double.parseDouble(priceField.getText().trim());
                List<Long> figures = selectedFigures.stream()
                        .map(figure -> figure.internID)
                        .toList();

                boolean proposal = controller.createShowProposal(
                        selectedShowRequest.id,
                        documentDTO, numberOfDrones, scheduleDate, scheduleTime,
                        duration, price, latitude, longitude, figures
                );

                if (!proposal) {
                    NotificationService.error("Failed to create show proposal. Please check your inputs.");
                    return;
                }

                NotificationService.info("Show proposal created successfully!");
                closeWindow();

            } catch (Exception e) {
                NotificationService.error("Failed to create show proposal: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void addFigureAction(ActionEvent event) {
        var sel = availableFiguresTable.getSelectionModel().getSelectedItems();
        for (FigureDTO f : sel) {
            if (!selectedFigures.get(selectedFigures.size() - 1).catalogCode.equals(f.catalogCode)) {
                selectedFigures.add(f);
            } else {
                NotificationService.warning("You can't add two consecutive equal figures.");
            }
        }
    }

    @FXML
    private void removeFigureAction(ActionEvent event) {
        var sel = selectedFiguresTable.getSelectionModel().getSelectedItems();
        selectedFigures.removeAll(sel);
    }

    @FXML
    private void cancelAction(ActionEvent event) {
        closeWindow();
    }

    private boolean validateRequestFields() {
        List<String> errors = new ArrayList<>();

        try {
            int drones = Integer.parseInt(numberOfDronesField.getText().trim());
            if (drones <= 0) {
                errors.add("Number of drones must be positive.");
            }
        } catch (NumberFormatException e) {
            errors.add("Number of drones must be a valid number.");
        }

        try {
            int dur = Integer.parseInt(durationField.getText().trim());
            if (dur <= 0) {
                errors.add("Duration must be positive.");
            }
        } catch (NumberFormatException e) {
            errors.add("Duration must be a valid number.");
        }

        if (scheduleDateField.getValue() == null) {
            errors.add("Schedule date is required.");
        }

        try {
            if (!scheduleTimeField.getText().trim().isEmpty()) {
                LocalTime.parse(scheduleTimeField.getText().trim());
            }
        } catch (Exception e) {
            errors.add("Schedule time must be in HH:mm format.");
        }

        try {
            Double.parseDouble(latitudeField.getText().trim());
        } catch (NumberFormatException e) {
            errors.add("Latitude must be a valid number.");
        }

        try {
            Double.parseDouble(longitudeField.getText().trim());
        } catch (NumberFormatException e) {
            errors.add("Longitude must be a valid number.");
        }

        if (!errors.isEmpty()) {
            NotificationService.error("Validation failed:\n" + String.join("\n", errors));
            return false;
        }

        return true;
    }

    private boolean validateForm() {
        List<String> errors = new ArrayList<>();

        if (templateContent.getValue() == null) {
            errors.add("Please select a template.");
        }

        if (priceField.getText().trim().isEmpty()) {
            errors.add("Price is required.");
        } else {
            try {
                double price = Double.parseDouble(priceField.getText().trim());
                if (price <= 0) {
                    errors.add("Price must be positive.");
                }
            } catch (NumberFormatException e) {
                errors.add("Price must be a valid number.");
            }
        }

        // Validate request fields as well
        if (!validateRequestFieldsQuiet()) {
            errors.add("Please fix the show request details first.");
        }

        if (!errors.isEmpty()) {
            NotificationService.error("Validation failed:\n" + String.join("\n", errors));
            return false;
        }

        return true;
    }

    private boolean validateRequestFieldsQuiet() {
        try {
            int drones = Integer.parseInt(numberOfDronesField.getText().trim());
            if (drones <= 0) return false;

            int dur = Integer.parseInt(durationField.getText().trim());
            if (dur <= 0) return false;

            if (scheduleDateField.getValue() == null) return false;

            if (!scheduleTimeField.getText().trim().isEmpty()) {
                LocalTime.parse(scheduleTimeField.getText().trim());
            }

            Double.parseDouble(latitudeField.getText().trim());
            Double.parseDouble(longitudeField.getText().trim());

            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void closeWindow() {
        Stage stage = (Stage) showRequestIdLabel.getScene().getWindow();
        stage.close();
    }
}