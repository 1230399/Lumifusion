package graphical;

import controller.CustomerController;
import controller.FigureCatalogueController;
import controller.ShowRequestController;
import domainDTO.CustomerDTO;
import domainDTO.FigureDTO;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import repository.FigureRepository;
import utils.NotificationService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

public class CreateShowRequestGUI {

    @FXML
    private TextField numberOfDronesLabel;
    @FXML
    private DatePicker dateField;
    @FXML
    private TextField timeField;
    @FXML
    private TextArea descriptionText;
    @FXML
    private TextField durationLabel;
    @FXML
    private TextField latitudeLabel;
    @FXML
    private TextField longitudeLabel;
    @FXML
    private CheckBox hasNewFigureCheckBox;
    @FXML
    private CheckBox figureExclusiveCheckBox;
    @FXML
    private CheckBox lifetimeExclusivityCheckBox;
    @FXML
    private DatePicker exclusivityEndDateField;
    @FXML
    private TextArea newFigureDescriptionField;
    @FXML
    private ComboBox<CustomerDTO> comboCustomer;

    @FXML
    private TableView<FigureDTO> availableFiguresTable;
    @FXML
    private TableColumn<FigureDTO, String> codeAvailableColumn;
    @FXML
    private TableColumn<FigureDTO, String> descAvailableColumn;

    @FXML
    private TableView<FigureDTO> selectedFiguresTable;
    @FXML
    private TableColumn<FigureDTO, String> codeSelectedColumn;
    @FXML
    private TableColumn<FigureDTO, String> descSelectedColumn;

    @FXML
    private Button addFigureButton;
    @FXML
    private Button removeFigureButton;


    //Labels
    @FXML
    private Label numberOfDronesLabelHelper;
    @FXML
    private Label durationLabelHelper;
    @FXML
    private Label latitudeLabelHelper;
    @FXML
    private Label longitudeLabelHelper;
    @FXML
    private Label clientLabel;
    @FXML
    private Label showTimeLabelHelp;
    @FXML
    private Label FigureSequenceLabelHelper;
    @FXML
    private Label descriptionLabelHelper;
    @FXML
    private Label newFigureLabelHelper;
    @FXML
    private Label ExclusivityLabelHelper;
    @FXML
    private Label lifetimeExclusivityLabelHelper;
    @FXML
    private Label newFigureDescriptionLabel;



    private ObservableList<FigureDTO> availableFigures = FXCollections.observableArrayList();
    private ObservableList<FigureDTO> selectedFigures = FXCollections.observableArrayList();


    private ShowRequestController showRequestController;

    private CustomerController customerController;
    private FigureCatalogueController figureCatalogueController;

    public void initialize() {
        showRequestController = new ShowRequestController();
        customerController = new CustomerController();
        figureCatalogueController = new FigureCatalogueController();
        List<CustomerDTO> list = customerController.getAllValidCostumers();
        ObservableList<CustomerDTO> customersObservable = FXCollections.observableArrayList(list);
        comboCustomer.setItems(customersObservable);
        setupTooltips();

        // Define como exibir os clientes (ex: nome) na ComboBox
        comboCustomer.setConverter(new StringConverter<CustomerDTO>() {
            @Override
            public String toString(CustomerDTO customer) {
                return customer == null ? "" : customer.name;  // ou qualquer outro campo para mostrar
            }

            @Override
            public CustomerDTO fromString(String string) {
                return null; // Não usado nesse contexto
            }
        });

        figureExclusiveCheckBox.setDisable(true);
        lifetimeExclusivityCheckBox.setDisable(true);
        exclusivityEndDateField.setDisable(true);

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

        // botões
        addFigureButton.setOnAction(e -> addSelectedFigures());
        removeFigureButton.setOnAction(e -> removeSelectedFigures());
        newFigureDescriptionField.setDisable(true);

        // Listeners para checkboxes
        hasNewFigureCheckBox.selectedProperty().addListener((obs, wasSelected, isNowSelected) -> {
            updateNewFigureFields();
        });

        figureExclusiveCheckBox.selectedProperty().addListener((obs, wasSelected, isNowSelected) -> {
            updateExclusivityFields();
        });

        lifetimeExclusivityCheckBox.selectedProperty().addListener((obs, wasSelected, isNowSelected) -> {
            updateExclusivityFields();
        });
    }

    private void setupTooltips() {
        installTooltip(numberOfDronesLabelHelper,numberOfDronesLabel , new Tooltip("Insert the number of drones for the show\nThe number must be superior to 0"));
        installTooltip(durationLabelHelper,durationLabel , new Tooltip("Insert a duration for the Show in minutes\nThe duration cannot be superior to 24 hours(1440 minutes)"));
        installTooltip(latitudeLabelHelper,latitudeLabel , new Tooltip("Insert the latitude for the Show\nMust be between -90 and 90 degrees"));
        installTooltip(longitudeLabelHelper,longitudeLabel , new Tooltip("Insert the longitude for the Show\nMust be between -180 and 180 degrees"));
        installTooltip(clientLabel,comboCustomer , new Tooltip("Select the customer for the Show"));
        installTooltip(showTimeLabelHelp,dateField , new Tooltip("Select the date and time for the Show\nThe date must be in the future"));
        installTooltip(FigureSequenceLabelHelper,selectedFiguresTable , new Tooltip("Insert the sequence of the Figures for the Show\nTo select more than one Figure, hold down the CTRL key"));
        installTooltip(descriptionLabelHelper,descriptionText , new Tooltip("Insert a description for the Show"));
        installTooltip(newFigureLabelHelper,hasNewFigureCheckBox , new Tooltip("Do you want to request a new figure?"));
        installTooltip(ExclusivityLabelHelper,lifetimeExclusivityCheckBox , new Tooltip("Do you want exclusive rights to this figure?\nThis means no other customer can use it"));
        installTooltip(newFigureDescriptionLabel,newFigureDescriptionField , new Tooltip("Please provide a detailed description of the new figure you want to request\nBe as specific as possible"));
        installTooltip(lifetimeExclusivityLabelHelper,exclusivityEndDateField , new Tooltip("Do you want a lifetime exclusivity?"));


    }

    private void installTooltip(Label label, Control fallback, Tooltip tooltip) {
        tooltip.setStyle("-fx-font-size: 12px;");
        tooltip.setShowDelay(javafx.util.Duration.millis(300));
        if (label != null) {
            Tooltip.install(label, tooltip);
        } else {
            Tooltip.install(fallback, tooltip);
        }
    }



    private void loadAvailableFigures() {
        List<FigureDTO> list = figureCatalogueController.activePublicFigures();
        availableFigures.setAll(list);
    }

    private void addSelectedFigures() {
        var sel = availableFiguresTable.getSelectionModel().getSelectedItems();
        for (FigureDTO f : sel) {
            if (!selectedFigures.contains(f)) {
                selectedFigures.add(f);
            }
        }
        availableFigures.removeAll(sel);
    }

    private void removeSelectedFigures() {
        var sel = selectedFiguresTable.getSelectionModel().getSelectedItems();
        for (FigureDTO f : sel) {
            if (!availableFigures.contains(f)) {
                availableFigures.add(f);
            }
        }
        selectedFigures.removeAll(sel);
    }

    private void updateNewFigureFields() {
        boolean hasNewFigure = hasNewFigureCheckBox.isSelected();
        figureExclusiveCheckBox.setDisable(!hasNewFigure);
        updateExclusivityFields();
        newFigureDescriptionField.setDisable(!hasNewFigure);
    }

    private void updateExclusivityFields() {
        boolean hasNewFigure = hasNewFigureCheckBox.isSelected();
        boolean isExclusive = figureExclusiveCheckBox.isSelected();
        boolean isLifetimeExclusive = lifetimeExclusivityCheckBox.isSelected();

        // Gerenciar estado da checkbox de exclusividade vitalícia
        lifetimeExclusivityCheckBox.setDisable(!hasNewFigure || !isExclusive);

        // Gerenciar estado do campo data de fim de exclusividade
        // Habilita a data de exclusividade APENAS se a exclusividade vitalícia NÃO estiver selecionada
        exclusivityEndDateField.setDisable(!hasNewFigure || !isExclusive || isLifetimeExclusive);

        // Opcional: se lifetimeExclusivityCheckBox foi selecionada, limpar a data para evitar inconsistência
        if (isLifetimeExclusive) {
            exclusivityEndDateField.setValue(null);
        }
    }


    @FXML
    void handleCancelAction(ActionEvent event) {
        ((Stage) numberOfDronesLabel.getScene().getWindow()).close();
    }

    @FXML
    void continueAction(ActionEvent event) {
        if (!validateAllInputs()) return;


        CustomerDTO selectedCustomer = comboCustomer.getSelectionModel().getSelectedItem();
        LocalDate date = dateField.getValue();
        LocalTime time = LocalTime.parse(timeField.getText());

        Long cId = selectedCustomer.internID;
        Integer numberOfDrones = Integer.parseInt(numberOfDronesLabel.getText());
        Integer duration = Integer.parseInt(durationLabel.getText());
        double latitude = Double.parseDouble(latitudeLabel.getText());
        double longitude = Double.parseDouble(longitudeLabel.getText());
        FigureRepository figRepo = new FigureRepository();
        List<domain.catalogue.Figure> figures = selectedFigures.stream()
                .map(dto -> figRepo.findById(dto.internID))
                .toList();
        String description = descriptionText.getText();

        boolean hasNewFigure = hasNewFigureCheckBox.isSelected();
        boolean figureExclusive = figureExclusiveCheckBox.isSelected();
        boolean lifeTimeExclusive = lifetimeExclusivityCheckBox.isSelected();
        LocalDate exclusivityEndDate = null;
        if (hasNewFigure && figureExclusive && lifeTimeExclusive) {
            exclusivityEndDate = exclusivityEndDateField.getValue();
        }
        String newFigureDescription = null;

        if (hasNewFigure) {
            newFigureDescription = newFigureDescriptionField.getText();
        }

        boolean success = showRequestController.registerShowRequest(
                cId,
                numberOfDrones,
                duration,
                date,
                time,
                latitude,
                longitude,
                figures,
                description,
                hasNewFigure,
                figureExclusive,
                lifeTimeExclusive,
                exclusivityEndDate,
                newFigureDescription
        );

        if (success) {
            ((Stage) numberOfDronesLabel.getScene().getWindow()).close(); // fecha a janela
        }
    }

    private boolean validateAllInputs() {
        // 1. Validar se cliente foi selecionado
        if (comboCustomer.getSelectionModel().getSelectedItem() == null) {
            NotificationService.error("Please select a client.");
            return false;
        }

        // 2. Validar número de drones
        if (numberOfDronesLabel.getText().isEmpty()) {
            NotificationService.error("Please define the number of drones");
            return false;
        }
        try {
            int numDrones = Integer.parseInt(numberOfDronesLabel.getText());
            if (numDrones <= 0) {
                NotificationService.error("Number of drones must be greater than 0.");
                return false;
            }
        } catch (NumberFormatException e) {
            NotificationService.error("Number of drones must be a numeric value.");
            return false;
        }

        if (dateField.getValue() == null) {
            NotificationService.error("Please select a date.");
            return false;
        }
        if (dateField.getValue().isBefore(LocalDate.now())) {
            NotificationService.error("The date must be after the current date.");
            return false;
        }

        if (timeField.getText().isEmpty()) {
            NotificationService.error("Please define the time field.");
            return false;
        }
        try {
            LocalTime.parse(timeField.getText());
        } catch (DateTimeParseException e) {
            NotificationService.error("Time format is incorrect. Please use the format HH:MM");
            return false;
        }

        if (durationLabel.getText().isEmpty()) {
            NotificationService.error("Please define the duration field.");
            return false;
        }
        try {
            int duracao = Integer.parseInt(durationLabel.getText());
            if (duracao <= 0) {
                NotificationService.error("The duration must be greater than 0.");
                return false;
            }
        } catch (NumberFormatException e) {
            NotificationService.error("The duration must be a numeric value.");
            return false;
        }

        if (latitudeLabel.getText().isEmpty() || longitudeLabel.getText().isEmpty()) {
            NotificationService.error("Please define the latitude and longitude field.");
            return false;
        }
        try {
            double latitude = Double.parseDouble(latitudeLabel.getText());
            if (latitude < -90 || latitude > 90) {
                NotificationService.error("The latitude must be between -90 and 90.");
                return false;
            }
        } catch (NumberFormatException e) {
            NotificationService.error("The latitude must be a numeric value.");
            return false;
        }
        try {
            double longitude = Double.parseDouble(longitudeLabel.getText());
            if (longitude < -180 || longitude > 180) {
                NotificationService.error("The longitude must be between -180 and 180.");
                return false;
            }
        } catch (NumberFormatException e) {
            NotificationService.error("The longitude must be a numeric value.");
            return false;
        }

        if (descriptionText.getText().trim().isEmpty()) {
            NotificationService.error("Please define the description field.");
            return false;
        }

        if (hasNewFigureCheckBox.isSelected()) {
            if (newFigureDescriptionField.getText().trim().isEmpty()) {
                NotificationService.error("Please provide a description for the new figure.");
                return false;
            }
            if (figureExclusiveCheckBox.isSelected()) {
                boolean isLifetimeExclusive = lifetimeExclusivityCheckBox.isSelected();

                if (!isLifetimeExclusive) {
                    if (exclusivityEndDateField.getValue() == null) {
                        NotificationService.error("Please select an end date for exclusivity.");
                        return false;
                    }
                    if (exclusivityEndDateField.getValue().isBefore(LocalDate.now())) {
                        NotificationService.error("The exclusivity end date must be after the current date.");
                        return false;
                    }
                } else {
                    if (exclusivityEndDateField.getValue() != null) {
                        NotificationService.error("Exclusivity end date must be empty if lifetime exclusivity is selected.");
                        return false;
                    }
                }
            }
        }
        return true;
    }
}

