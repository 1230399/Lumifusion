package graphical;

import controller.FigureCatalogueController;
import controller.FigureCategoryController;
import domain.catalogue.FigureStyle;
import domain.catalogue.FigureType;
import domainDTO.CategoryDTO;
import domainDTO.FigureDTO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import utils.NotificationService;

import java.util.List;
import java.util.stream.Collectors;

public class EditFigureGUI {

    @FXML
    private TextField dslVersionLabel;

    @FXML
    private ComboBox<FigureStyle> styleComboBox;

    @FXML
    private ComboBox<FigureType> typeComboBox;

    @FXML
    private TextField dslCodeLabel;

    @FXML
    private TextField durationLabel;

    @FXML
    private TextField versionField;

    @FXML
    private ListView<CategoryDTO> categoriesListView;

    @FXML
    private TextArea descriptionLabel;

    private final FigureCategoryController categoryController = new FigureCategoryController();
    private FigureCatalogueController catalogueController = new FigureCatalogueController();

    private static FigureDTO figure = null;

    @FXML
    private void initialize() {
        // Populate ComboBoxes with enums
        styleComboBox.setItems(FXCollections.observableArrayList(FigureStyle.values()));
        typeComboBox.setItems(FXCollections.observableArrayList(FigureType.values()));

        // Populate ListView with category data
        categoriesListView.setItems(FXCollections.observableArrayList(getCategoryDTOs()));
        categoriesListView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        // Configure ListView to show category names
        categoriesListView.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(CategoryDTO item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.designation); // Show friendly name
            }
        });

        // Populate fields with figure data, if available
        if (figure != null) {
            populateFields();
        }
    }

    private ObservableList<CategoryDTO> getCategoryDTOs() {
        List<CategoryDTO> categories = categoryController.getActiveFigureCategories();
        return FXCollections.observableArrayList(categories);
    }

    private void populateFields() {
        dslVersionLabel.setText(figure.dslVersion);
        dslCodeLabel.setText(figure.dslCode);
        versionField.setText(figure.version);
        descriptionLabel.setText(figure.description);
        styleComboBox.setValue(FigureStyle.valueOf(figure.style));
        typeComboBox.setValue(FigureType.valueOf(figure.type));
        durationLabel.setText(String.valueOf(figure.duration));

        // Set selected categories
        List<CategoryDTO> selectedCategories = figure.category;
        if (selectedCategories != null) {
            categoriesListView.getSelectionModel().clearSelection();
            for (CategoryDTO category : selectedCategories) {
                categoriesListView.getSelectionModel().select(category);
            }
        }
    }

    public static void setFigureToEdit(FigureDTO figureToEdit) {
        figure = figureToEdit;
    }

    @FXML
    private void handleCancelAction() {
        closeWindow();
    }

    private void closeWindow() {
        ((Stage) dslCodeLabel.getScene().getWindow()).close();
    }

    @FXML
    private void handleSaveAction(ActionEvent event) {
        try {
            // Collect values from fields
            Long idString = figure.internID;
            String strVersion = versionField.getText();
            String strStyle = styleComboBox.getValue().name();
            String strType = typeComboBox.getValue().name();
            String strDescription = descriptionLabel.getText();
            String strDuration = durationLabel.getText();
            String strDslCode = dslCodeLabel.getText();
            String strDslVersion = dslVersionLabel.getText();

            // Collect selected categories
            List<String> listCategoryIDs = categoriesListView.getSelectionModel().getSelectedItems()
                    .stream()
                    .map(category -> String.valueOf(category.internID))
                    .collect(Collectors.toList());

            // Call controller to save updated figure
            boolean success = catalogueController.updateFigure(
                    idString,
                    strVersion,
                    strStyle,
                    strType,
                    strDescription,
                    strDuration,
                    strDslCode,
                    strDslVersion,
                    listCategoryIDs
            );

            if (success) {
                NotificationService.info("Figure updated successfully!");
                closeWindow();
            } else {
                NotificationService.error("Failed to update the figure. Please check the input data.");
            }
        } catch (Exception e) {
            NotificationService.error("An error occurred: " + e.getMessage());
        }
    }
}
