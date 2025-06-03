package graphical;

import controller.FigureCatalogueController;
import controller.FigureCategoryController;
import domain.catalogue.FigureType;
import domainDTO.CategoryDTO;
import domainDTO.FigureDTO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import utils.NotificationService;

import java.io.File;
import java.util.List;
import java.util.stream.Collectors;

public class EditFigureGUI {

    @FXML
    private TextField dslVersionLabel;
    @FXML
    private Label typeHelpLabel;
    @FXML
    private Label descriptionLabelHelp;
    @FXML
    private Label catehelp;
    @FXML
    private Label codehelp;
    @FXML
    private Label versionhelp;
    @FXML
    private Label durationhelp;



    @FXML
    private TextField pathField;

    @FXML
    private ComboBox<FigureType> typeComboBox;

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
    private String txtFileSelected;

    @FXML
    private void initialize() {
        setupTooltips();
        // Populate ComboBoxes with enums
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
        pathField.setText(figure.dslCode != null ? "Selected file not available" : "Null");
        versionField.setText(figure.version);
        descriptionLabel.setText(figure.description);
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
        ((Stage) descriptionLabel.getScene().getWindow()).close();
    }

    private void setupTooltips() {
        installTooltip(versionhelp, versionField, new Tooltip("Insert the version of the figure"));
        installTooltip(typeHelpLabel, typeComboBox, new Tooltip("Select the figure type from the available options"));
        installTooltip(versionhelp, descriptionLabel, new Tooltip("Insert the description of the figure"));
        installTooltip(catehelp, categoriesListView, new Tooltip("Select the category of the figure\nYou can select multiple categories by pressing Ctrl + clicking"));
        installTooltip(versionhelp, dslVersionLabel, new Tooltip("Insert the DSL version of the figure"));
        installTooltip(durationhelp, durationLabel, new Tooltip("Insert the duration of the figure in seconds (i.e. 10, 20, 30, etc.) \nThe duration cannot exceed 24 hours (86400 seconds)"));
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

    @FXML
    private void handleOpenAction(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select TXT description DSL file");

        FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter("DSL Files (*.txt)", "*.txt");
        fileChooser.getExtensionFilters().add(extFilter);

        File selectedFile = fileChooser.showOpenDialog(new Stage());

        if (selectedFile != null) {
            String filePath = selectedFile.getAbsolutePath();
            this.txtFileSelected = filePath;
            pathField.setText(filePath);
        } else {
            NotificationService.warning("No file selected.");
        }
    }

    @FXML
    private void handleSaveAction(ActionEvent event) {
        try {
            // Collect values from fields
            Long idString = figure.internID;
            String strVersion = versionField.getText();
            String strType = typeComboBox.getValue().name();
            String strDescription = descriptionLabel.getText();
            String strDuration = durationLabel.getText();
            String strDslCode = txtFileSelected;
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
