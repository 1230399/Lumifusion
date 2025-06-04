package graphical;

import controller.DroneController;
import controller.ShowProposalController;
import domainDTO.DroneModelDTO;
import domainDTO.ShowProposalDTO;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.stage.Stage;
import utils.NotificationService;


public class AddDroneModelProposalGUI {

    @FXML
    private TableColumn<ModelQuantityItem, String> modelColumn;

    @FXML
    private TableColumn<ModelQuantityItem, Integer> quantityColumn;

    @FXML
    private Label tableTooltip;

    @FXML
    private Label modelTooltip;

    @FXML
    private TextField quantityLabel;

    @FXML
    private Label quantityTooltip;

    @FXML
    private Button addBtn;

    @FXML
    private ComboBox<DroneModelDTO> modelComboBox;

    @FXML
    private TableView<ModelQuantityItem> resultsTable;

    private static ShowProposalDTO showProposal;
    private DroneController droneController;
    private ShowProposalController showProposalController;
    private final ObservableList<ModelQuantityItem> selectedItems = FXCollections.observableArrayList();


    public static void setProposalDto(ShowProposalDTO showProposalDTO) {
        showProposal = showProposalDTO;
    }

    @FXML
    private void initialize() {
        droneController = new DroneController();
        showProposalController = new ShowProposalController();

        ObservableList<DroneModelDTO> comboItems = FXCollections.observableArrayList(
                droneController.getAllDroneModels()
        );
        modelComboBox.setItems(comboItems);
        modelComboBox.setPromptText("Selecione um modelo");

        modelComboBox.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(DroneModelDTO item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getModelName());
            }
        });
        modelComboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(DroneModelDTO item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getModelName());
            }
        });

        modelColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getModel().getModelName())
        );

        quantityColumn.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(cellData.getValue().getQuantity()).asObject()
        );

        resultsTable.setItems(selectedItems);

        if (showProposal != null && showProposal.droneModelDTOS != null && showProposal.droneQuantities != null) {
            int sizeModels = showProposal.droneModelDTOS.size();
            int sizeQuantities = showProposal.droneQuantities.size();
            // Garante que listas tenham mesmo tamanho
            int limit = Math.min(sizeModels, sizeQuantities);
            for (int i = 0; i < limit; i++) {
                DroneModelDTO dto = showProposal.droneModelDTOS.get(i);
                int qty = showProposal.droneQuantities.get(i);
                if (dto != null && qty > 0) {
                    selectedItems.add(new ModelQuantityItem(dto, qty));
                }
            }
        }
    }

    @FXML
    void handleAddBtn(ActionEvent event) {
        DroneModelDTO chosenModel = modelComboBox.getValue();
        String qtyText = quantityLabel.getText();

        if (chosenModel == null) {
            NotificationService.error("Please select a drone model.");
            return;
        }
        if (qtyText == null || qtyText.isBlank()) {
            NotificationService.error("Please enter a quantity.");
            return;
        }

        int qty;
        try {
            qty = Integer.parseInt(qtyText);
            if (qty <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            NotificationService.error("Invalid quantity. Please enter a valid number.");
            return;
        }

        for (ModelQuantityItem item : selectedItems) {
            if (item.getModel().getId().equals(chosenModel.getId())) {
                item.setQuantity(qty);
                resultsTable.refresh();
                clearInputs();
                return;
            }
        }

        ModelQuantityItem newItem = new ModelQuantityItem(chosenModel, qty);
        selectedItems.add(newItem);
        clearInputs();
    }

    @FXML
    void handleSaveAction(ActionEvent event) {
        if (selectedItems.isEmpty()) {
            NotificationService.error("No drone model selected. Please select a drone model.");
            return;
        }

        var modelIds = new java.util.ArrayList<Long>();
        var quantities = new java.util.ArrayList<Integer>();
        for (ModelQuantityItem item : selectedItems) {
            modelIds.add(item.getModel().getId());
            quantities.add(item.getQuantity());
        }

        boolean success = showProposalController.configureDroneModels(
                showProposal.showProposalId,
                modelIds,
                quantities
        );
        if (success) {
            NotificationService.info("Drone model configuration successful.");
            closeWindow(event);
        }
    }

    @FXML
    void handleCancelAction(ActionEvent event) {
        closeWindow(event);
    }

    private void clearInputs() {
        modelComboBox.getSelectionModel().clearSelection();
        quantityLabel.clear();
    }

    private void closeWindow(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    public static class ModelQuantityItem {
        private final DroneModelDTO model;
        private final IntegerProperty quantity;

        public ModelQuantityItem(DroneModelDTO model, int quantity) {
            this.model = model;
            this.quantity = new SimpleIntegerProperty(quantity);
        }

        public DroneModelDTO getModel() {
            return model;
        }

        public int getQuantity() {
            return quantity.get();
        }

        public void setQuantity(int qty) {
            this.quantity.set(qty);
        }

    }
}
