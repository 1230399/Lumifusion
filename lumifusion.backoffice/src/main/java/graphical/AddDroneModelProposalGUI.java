package graphical;

import controller.DroneController;
import controller.ShowProposalController;
import domainDTO.DroneModelDTO;
import domainDTO.ShowProposalDTO;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.stage.Stage;
import utils.NotificationService;

import java.util.Map;
import java.util.Optional;


public class AddDroneModelProposalGUI {

    private static ShowProposalDTO showProposal;
    private final ObservableList<ModelQuantityItem> selectedItems = FXCollections.observableArrayList();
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
    private Button removeBtn;
    @FXML
    private ComboBox<DroneModelDTO> modelComboBox;
    @FXML
    private TableView<ModelQuantityItem> resultsTable;
    private DroneController droneController;
    private ShowProposalController showProposalController;

    public static void setProposalDto(ShowProposalDTO showProposalDTO) {
        showProposal = showProposalDTO;
    }

    @FXML
    private void initialize() {
        setupTooltips();
        ;
        droneController = new DroneController();
        showProposalController = new ShowProposalController();

        ObservableList<DroneModelDTO> comboItems = FXCollections.observableArrayList(
                droneController.getAllDroneModels()
        );
        modelComboBox.setItems(comboItems);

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

        if (showProposal != null && showProposal.modelQuantities != null) {
            for (Map.Entry<DroneModelDTO, Integer> entry : showProposal.modelQuantities.entrySet()) {
                DroneModelDTO dto = entry.getKey();
                int qty = entry.getValue();
                if (dto != null && qty > 0) {
                    selectedItems.add(new ModelQuantityItem(dto, qty));
                }
            }
        }
        removeBtn.disableProperty().bind(
                resultsTable.getSelectionModel().selectedItemProperty().isNull()
        );
    }

    private void setupTooltips() {
        Tooltip.install(modelTooltip, new Tooltip("Select a drone model from the dropdown list."));
        Tooltip.install(quantityTooltip, new Tooltip("Enter the quantity of the selected drone model. Must be a non-negative integer."));
        Tooltip.install(tableTooltip, new Tooltip("This table shows the models added and their respective quantities. You can remove them."));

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
            if (qty < 0) throw new NumberFormatException();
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
    void handleRemoveBtn(ActionEvent event) {
        ModelQuantityItem selectedItem = resultsTable.getSelectionModel().getSelectedItem();
        if (selectedItem != null) {
            selectedItems.remove(selectedItem);
        } else {
            NotificationService.error("Please select a model in the table to remove.");
        }
    }

    @FXML
    void handleSaveAction(ActionEvent event) {
        if (selectedItems.isEmpty()) {
            Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
            confirmAlert.setTitle("Confirm Removal");
            confirmAlert.setHeaderText("No drone model selected.");
            confirmAlert.setContentText("Do you really wish to save this change?");
            Optional<ButtonType> result = confirmAlert.showAndWait();

            if (result.isEmpty() || result.get() != ButtonType.OK) {
                return;
            }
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
            NotificationService.info("Drone model configuration successfully saved!");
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
