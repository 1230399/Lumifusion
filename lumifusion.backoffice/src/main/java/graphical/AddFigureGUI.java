package graphical;

import controller.FigureCatalogueController;
import controller.FigureCategoryController;
import domain.catalogue.FigureType;
import domainDTO.CategoryDTO;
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

public class AddFigureGUI {

    @FXML
    private TextField dslVersionLabel;

    @FXML
    private ComboBox<FigureType> typeComboBox;

    @FXML
    private TextField durationLabel;

    @FXML
    private TextField pathField;

    @FXML
    private TextField versionField;

    @FXML
    private ListView<CategoryDTO> categoriesListView;

    @FXML
    private TextArea descriptionLabel;

    //Labels
    @FXML
    private Label versionLabel;
    @FXML
    private Label typeLabel;
    @FXML
    private Label categoryLabel;
    @FXML
    private Label descriptionLabelHelp;
    @FXML
    private Label dslVersionLabelHelper;
    @FXML
    private Label dslCodeLabelHelper;
    @FXML
    private Label durationLabelHelper;

    private String txtFileSelected;


    private final FigureCategoryController categoryController = new FigureCategoryController();

    @FXML
    private void initialize() {
        typeComboBox.setItems(FXCollections.observableArrayList(FigureType.values()));
        setupTooltips();


        categoriesListView.setItems(FXCollections.observableArrayList(getCategoryDTOs()));
        categoriesListView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        categoriesListView.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(CategoryDTO item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.designation);
                }
            }
        });
    }

    private ObservableList<CategoryDTO> getCategoryDTOs() {
        List<CategoryDTO> categories = categoryController.getActiveFigureCategories();
        return FXCollections.observableArrayList(categories);
    }

    private void setupTooltips() {
        installTooltip(versionLabel, versionField, new Tooltip("Insert the version of the figure"));
        installTooltip(typeLabel, typeComboBox, new Tooltip("Select the figure type from the available options"));
        installTooltip(descriptionLabelHelp, descriptionLabel, new Tooltip("Insert the description of the figure"));
        installTooltip(categoryLabel, categoriesListView, new Tooltip("Select the category of the figure\nYou can select multiple categories by pressing Ctrl + clicking"));
        installTooltip(dslVersionLabelHelper, dslVersionLabel, new Tooltip("Insert the DSL version of the figure"));
        installTooltip(durationLabelHelper, durationLabel, new Tooltip("Insert the duration of the figure in seconds (i.e. 10, 20, 30, etc.) \nThe duration cannot exceed 24 hours (86400 seconds)"));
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
    private void handleCancelAction() {
        closeWindow();
    }

    @FXML
    void handleOpenAction(ActionEvent event) {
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

    private void closeWindow() {
        ((Stage) dslVersionLabel.getScene().getWindow()).close();
    }

    @FXML
    void handleSaveAction(ActionEvent event) {
        try {
            // Recupera os valores da interface
            String strDslVersion = dslVersionLabel.getText();
            String strDslCode = txtFileSelected;
            String strVersion = versionField.getText();
            String strDescription = descriptionLabel.getText();
            FigureType figureType = typeComboBox.getValue();
            List<CategoryDTO> selectedCategories = categoriesListView.getSelectionModel().getSelectedItems();
            int duration = Integer.parseInt(durationLabel.getText());

            // Validação básica
            if (strDslVersion.isBlank() || strDslCode.isBlank() || strVersion.isBlank() || strDescription.isBlank()
                    || figureType == null || selectedCategories.isEmpty()) {
                NotificationService.error("All fields must be filled.");
                return;
            }

            // Chama o controlador para salvar a figura
            FigureCatalogueController controller = new FigureCatalogueController();
            boolean success = controller.createFigure(
                    strVersion, figureType, strDescription, duration, strDslCode, strVersion, selectedCategories);

            if (success) {
                NotificationService.info("Figure created successfully.");
                closeWindow();
            } else {
                NotificationService.error("Figure creation failed.");
            }
        } catch (NumberFormatException e) {
            NotificationService.error("Duration must be a valid number.");
        } catch (Exception e) {
            NotificationService.error("An error occurred: " + e.getMessage());
        }
    }
}
