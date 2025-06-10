package graphical;

import controller.FigureCatalogueController;
import controller.ShowProposalController;
import domainDTO.DroneModelDTO;
import domainDTO.FigureDTO;
import domainDTO.ShowProposalDTO;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Callback;
import javafx.util.StringConverter;
import utils.NotificationService;

import java.net.URL;
import java.util.*;

public class AddFigureProposalGUI implements Initializable {

    private static ShowProposalDTO showProposal;
    @FXML
    private Label figureTooltip;
    @FXML
    private Label droneTypeTooltipT;
    @FXML
    private ComboBox<FigureDTO> figureComboBox;
    @FXML
    private VBox associationSection;
    @FXML
    private ListView<String> droneTypesListView;
    @FXML
    private Label selectedDroneTypeLabel;
    @FXML
    private ComboBox<DroneModelDTO> droneModelComboBox;
    @FXML
    private Button addAssociationButton;
    @FXML
    private TableView<AssociationRow> associationsTableView;
    @FXML
    private TableColumn<AssociationRow, String> droneModelColumn;
    @FXML
    private TableColumn<AssociationRow, String> droneTypesColumn;
    @FXML
    private TableColumn<AssociationRow, String> actionsColumn;
    @FXML
    private Button saveButton;
    private FigureCatalogueController figureCatalogueController;
    private ShowProposalController showProposalController;
    private FigureDTO selectedFigure;

    // Dados para as associações
    private List<String> availableDroneTypes = new ArrayList<>();
    private List<DroneModelDTO> availableDroneModels = new ArrayList<>();
    private Map<Long, List<String>> associations = new HashMap<>();
    private ObservableList<AssociationRow> associationRows = FXCollections.observableArrayList();

    public static void setProposalDto(ShowProposalDTO showProposalDTO) {
        showProposal = showProposalDTO;
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        figureCatalogueController = new FigureCatalogueController();
        showProposalController = new ShowProposalController();
        setupTooltips();
        setupFigureComboBox();
        setupDroneTypesListView();
        setupDroneModelComboBox();
        setupAssociationsTable();

        getAllFigures();
    }

    private void setupTooltips() {
        Tooltip figureTooltipInfo = new Tooltip("Select a figure to associate with drone types and models.\n" +
                "Only active figures are listed.");
        figureTooltipInfo.setShowDelay(javafx.util.Duration.millis(300));
        figureTooltipInfo.setStyle("-fx-font-size: 12px;");
        Tooltip.install(figureTooltip, figureTooltipInfo);

        Tooltip droneTypeTooltip = new Tooltip("Select a drone type from the list to associate it with a drone model.\n" +
                "You must select a drone type before proceeding.");
        droneTypeTooltip.setShowDelay(javafx.util.Duration.millis(300));
        droneTypeTooltip.setStyle("-fx-font-size: 12px;");
        Tooltip.install(droneTypeTooltipT, droneTypeTooltip);

    }


    private void setupFigureComboBox() {
        figureComboBox.setOnAction(event -> onFigureSelected());
    }

    private void setupDroneTypesListView() {
        droneTypesListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectedDroneTypeLabel.setText(newVal);
                updateAddAssociationButton();
            }
        });
    }

    private void setupDroneModelComboBox() {
        droneModelComboBox.setConverter(new StringConverter<DroneModelDTO>() {
            @Override
            public String toString(DroneModelDTO droneModel) {
                return droneModel != null ? formatDroneModel(droneModel) : "";
            }

            @Override
            public DroneModelDTO fromString(String string) {
                return null;
            }
        });

        droneModelComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            updateAddAssociationButton();
        });
    }

    private void setupAssociationsTable() {
        droneModelColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getDroneModelName()));

        droneTypesColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.join(", ", cellData.getValue().getDroneTypes())));

        actionsColumn.setCellFactory(new Callback<TableColumn<AssociationRow, String>, TableCell<AssociationRow, String>>() {
            @Override
            public TableCell<AssociationRow, String> call(TableColumn<AssociationRow, String> param) {
                return new TableCell<AssociationRow, String>() {
                    private final Button removeButton = new Button("Remove");

                    {
                        removeButton.setOnAction(event -> {
                            AssociationRow row = getTableView().getItems().get(getIndex());
                            removeAssociation(row);
                        });
                    }

                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(removeButton);
                        }
                    }
                };
            }
        });

        associationsTableView.setItems(associationRows);
    }

    private void onFigureSelected() {
        selectedFigure = figureComboBox.getSelectionModel().getSelectedItem();
        if (selectedFigure != null) {
            loadDroneTypesForFigure();
            loadDroneModelsForShowProposal();
            associationSection.setVisible(true);
            clearAssociations();
        } else {
            associationSection.setVisible(false);
        }
        updateSaveButton();
    }

    private void loadDroneTypesForFigure() {
        List<String> droneTypes = figureCatalogueController.getAllFigureDroneTypes(selectedFigure.internID);
        if (droneTypes != null && !droneTypes.isEmpty()) {
            availableDroneTypes = new ArrayList<>(droneTypes);
            droneTypesListView.setItems(FXCollections.observableArrayList(availableDroneTypes));
        } else {
            availableDroneTypes.clear();
            droneTypesListView.setItems(FXCollections.observableArrayList());
            NotificationService.info("No drone types found for this figure.");
        }
    }

    private void loadDroneModelsForShowProposal() {
        List<DroneModelDTO> droneModels = showProposalController.getDroneModelDTOs(showProposal.showProposalId);
        if (droneModels != null && !droneModels.isEmpty()) {
            availableDroneModels = new ArrayList<>(droneModels);
            droneModelComboBox.setItems(FXCollections.observableArrayList(availableDroneModels));
        } else {
            availableDroneModels.clear();
            droneModelComboBox.setItems(FXCollections.observableArrayList());
            NotificationService.info("No drone models found for this show proposal.");
        }
    }

    @FXML
    private void handleAddAssociation(ActionEvent event) {
        String selectedDroneType = droneTypesListView.getSelectionModel().getSelectedItem();
        DroneModelDTO selectedDroneModel = droneModelComboBox.getSelectionModel().getSelectedItem();

        if (selectedDroneType != null && selectedDroneModel != null) {
            Long droneModelId = selectedDroneModel.id;

            // Verificar se já existe associação - ISTO AQUI REQUER VALIDAÇÃO
            //boolean alreadyAssociated = associations.values().stream()
            //      .anyMatch(types -> types.contains(selectedDroneType));

            //if (alreadyAssociated) {
            // NotificationService.error("This drone type is already associated with another drone model!");
            //  return;
            //}

            // Adicionar à associação
            associations.computeIfAbsent(droneModelId, k -> new ArrayList<>()).add(selectedDroneType);

            // Remover da lista de disponíveis
            //availableDroneTypes.remove(selectedDroneType);
            droneTypesListView.setItems(FXCollections.observableArrayList(availableDroneTypes));

            // Atualizar a tabela
            updateAssociationsTable();

            // Limpar seleções
            droneTypesListView.getSelectionModel().clearSelection();
            selectedDroneTypeLabel.setText("None selected");
            updateAddAssociationButton();
            updateSaveButton();
        }
    }

    private void updateAssociationsTable() {
        associationRows.clear();
        for (Map.Entry<Long, List<String>> entry : associations.entrySet()) {
            Long droneModelId = entry.getKey();
            List<String> droneTypes = entry.getValue();

            // Encontrar o nome do drone model
            String droneModelName = availableDroneModels.stream()
                    .filter(dm -> dm.id.equals(droneModelId))
                    .findFirst()
                    .map(this::formatDroneModel)
                    .orElse("Unknown");

            associationRows.add(new AssociationRow(droneModelId, droneModelName, droneTypes));
        }
    }

    private void removeAssociation(AssociationRow row) {
        // Remover da estrutura de dados
        associations.remove(row.getDroneModelId());

        // Adicionar de volta aos disponíveis
        availableDroneTypes.addAll(row.getDroneTypes());
        droneTypesListView.setItems(FXCollections.observableArrayList(availableDroneTypes));

        // Atualizar tabela
        updateAssociationsTable();
        updateSaveButton();
    }

    private void updateAddAssociationButton() {
        boolean canAdd = droneTypesListView.getSelectionModel().getSelectedItem() != null &&
                droneModelComboBox.getSelectionModel().getSelectedItem() != null;
        addAssociationButton.setDisable(!canAdd);
    }

    private void updateSaveButton() {
        boolean canSave = selectedFigure != null && !associations.isEmpty();
        saveButton.setDisable(!canSave);
    }

    private void clearAssociations() {
        associations.clear();
        associationRows.clear();
        selectedDroneTypeLabel.setText("None selected");
        updateSaveButton();
    }

    @FXML
    void handleSaveAction(ActionEvent event) {
        try {
            if (selectedFigure != null && !associations.isEmpty()) {
                if (showProposalController.addFigure(
                        selectedFigure.internID,
                        showProposal.showProposalId,
                        associations)) {
                    closeWindow();
                } else {
                    NotificationService.error("Failed to save figure with associations!");
                }
            } else {
                NotificationService.error("No figure selected or no associations made!");
            }
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
        }
    }

    @FXML
    private void handleCancelAction() {
        closeWindow();
    }

    private void closeWindow() {
        ((Stage) figureComboBox.getScene().getWindow()).close();
    }

    private void getAllFigures() {
        try {
            // Busca todas as figuras ativas
            List<FigureDTO> allFigures = figureCatalogueController.activeFigures();

            // Preenche o ComboBox
            figureComboBox.getItems().clear();
            figureComboBox.getItems().addAll(allFigures);

            figureComboBox.setCellFactory(comboBox -> new javafx.scene.control.ListCell<>() {
                @Override
                protected void updateItem(FigureDTO item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(formatFigure(item));
                    }
                }
            });

            figureComboBox.setButtonCell(new javafx.scene.control.ListCell<>() {
                @Override
                protected void updateItem(FigureDTO item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(formatFigure(item));
                    }
                }
            });

        } catch (Exception e) {
            NotificationService.error("Error loading figures: " + e.getMessage());
        }
    }

    private String formatFigure(FigureDTO figure) {
        return String.format("%s: %s (Type: %s)",
                figure.catalogCode, figure.description,
                figure.type);
    }

    private String formatDroneModel(DroneModelDTO droneModel) {
        return droneModel.modelName != null ? droneModel.modelName : "Drone Model #" + droneModel.id;
    }

    // Classe auxiliar para representar uma linha na tabela
    public static class AssociationRow {
        private final Long droneModelId;
        private final String droneModelName;
        private final List<String> droneTypes;

        public AssociationRow(Long droneModelId, String droneModelName, List<String> droneTypes) {
            this.droneModelId = droneModelId;
            this.droneModelName = droneModelName;
            this.droneTypes = new ArrayList<>(droneTypes);
        }

        public Long getDroneModelId() {
            return droneModelId;
        }

        public String getDroneModelName() {
            return droneModelName;
        }

        public List<String> getDroneTypes() {
            return droneTypes;
        }
    }
}