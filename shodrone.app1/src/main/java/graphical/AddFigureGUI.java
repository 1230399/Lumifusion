package graphical;

import controller.FigureCatalogueController;
import controller.FigureCategoryController;
import domain.catalogue.FigureStyle;
import domain.catalogue.FigureType;
import domainDTO.CategoryDTO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import utils.NotificationService;

import java.util.ArrayList;
import java.util.List;

public class AddFigureGUI {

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

    @FXML
    private void initialize() {
        styleComboBox.setItems(FXCollections.observableArrayList(FigureStyle.values()));
        typeComboBox.setItems(FXCollections.observableArrayList(FigureType.values()));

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


    @FXML
    private void handleCancelAction() {
        closeWindow();
    }

    private void closeWindow() {
        ((Stage) dslCodeLabel.getScene().getWindow()).close();
    }

    @FXML
    void handleSaveAction(ActionEvent event) {
        try {
            // Recupera os valores da interface
            String strDslVersion = dslVersionLabel.getText();
            String strDslCode = dslCodeLabel.getText();
            String strVersion = versionField.getText();
            String strDescription = descriptionLabel.getText();
            FigureStyle figureStyle = styleComboBox.getValue();
            FigureType figureType = typeComboBox.getValue();
            List<CategoryDTO> selectedCategories = categoriesListView.getSelectionModel().getSelectedItems();
            int duration = Integer.parseInt(durationLabel.getText());

            // Validação básica
            if (strDslVersion.isBlank() || strDslCode.isBlank() || strVersion.isBlank() || strDescription.isBlank()
                    || figureStyle == null || figureType == null || selectedCategories.isEmpty()) {
                NotificationService.error("All fields must be filled.");
                return;
            }

            // Chama o controlador para salvar a figura
            FigureCatalogueController controller = new FigureCatalogueController();
            boolean success = controller.createFigure(
            strVersion,figureStyle,figureType,strDescription,duration,strDslCode, strVersion, selectedCategories);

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
