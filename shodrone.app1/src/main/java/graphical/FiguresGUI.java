package graphical;

import controller.FigureCategoryController;
import controller.ReportToPDF;
import domain.users.Role;
import domainDTO.CategoryDTO;
import graphical.master.FileLocs;
import graphical.master.GlobalGUIController;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import utils.NotificationService;
import utils.UnauthorizedException;

import java.io.IOException;
import java.net.URL;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;

public class FiguresGUI implements Initializable {
    private ObservableList<CategoryDTO> categoryList;
    private FigureCategoryController categoryController = new FigureCategoryController();

    @FXML
    private Button editFigure;

    @FXML
    private TableColumn<?, ?> codeColumn;

    @FXML
    private Button droneBtn;

    @FXML
    private Button calendarBtn;

    @FXML
    private TableColumn<CategoryDTO, String> statusCategoryColumn;

    @FXML
    private Button showBtn;

    @FXML
    private Button userBtn;

    @FXML
    private TableColumn<?, ?> typeColumn;

    @FXML
    private TableColumn<CategoryDTO, String> categoryColumn;

    @FXML
    private Button costumBtn;

    @FXML
    private Label durationLabel;

    @FXML
    private Label creatorEmailLabel;

    @FXML
    private TableColumn<CategoryDTO, String> categoryDesignationColumn;

    @FXML
    private TableView<?> figuresTable;

    @FXML
    private Button search;

    @FXML
    private TableColumn<?, ?> styleColumn;

    @FXML
    private Label catalogueCodeLabel;

    @FXML
    private Label versionLabel;

    @FXML
    private Label dslversionLabel;

    @FXML
    private TextField searchBar;

    @FXML
    private Button removeFigure;

    @FXML
    private Button figBtn;

    @FXML
    private TableView<CategoryDTO> categoryTable;

    @FXML
    private TableColumn<CategoryDTO, String> descriptionColumn;

    @FXML
    private Button editCategory;

    @FXML
    private Button disableCategory;

    @FXML
    void addNewFigureAction(ActionEvent event) {

    }

    @FXML
    void editFigureAction(ActionEvent event) {

    }

    @FXML
    void removeFigureAction(ActionEvent event) {

    }

    @FXML
    void searchBarAction(ActionEvent event) {

    }

    @FXML
    void simulateAction(ActionEvent event) {
        //AINDA NAO FEITO
        ReportToPDF.generateReport("simulate-figure-" + System.currentTimeMillis() + ".pdf");
    }

    @FXML
    void addNewCategoryAction(ActionEvent event) throws IOException {
        GlobalGUIController.openNewScene(FileLocs.ADD_CATEGORY, "Add New Category");
        refreshCategoryTable();
    }

    @FXML
    void editCategoryAction(ActionEvent event) {
        CategoryDTO selectedCategory = categoryTable.getSelectionModel().getSelectedItem();
        if (selectedCategory == null) {
            NotificationService.warning("Please select a category to edit");
            return;
        }

        try {
            Dialog<String> dialog = new Dialog<>();
            dialog.setTitle("Edit Category");
            dialog.setHeaderText("Edit category designation");

            ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new Insets(20, 150, 10, 10));

            TextField designationField = new TextField();
            designationField.setText(selectedCategory.designation);

            grid.add(new Label("Designation:"), 0, 0);
            grid.add(designationField, 1, 0);

            Node saveButton = dialog.getDialogPane().lookupButton(saveButtonType);
            saveButton.setDisable(true);

            designationField.textProperty().addListener((observable, oldValue, newValue) -> {
                saveButton.setDisable(newValue.trim().isEmpty());
            });

            dialog.getDialogPane().setContent(grid);
            dialog.getDialogPane().getStylesheets().add(Objects.requireNonNull(getClass().getResource("/GUI/stylesheets/alert-styles.css")).toExternalForm());

            Platform.runLater(() -> designationField.requestFocus());

            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == saveButtonType) {
                    return designationField.getText();
                }
                return null;
            });

            Optional<String> result = dialog.showAndWait();

            result.ifPresent(newDesignation -> {
                try {
                    boolean success = categoryController.updateCategoryDesignation(selectedCategory.internID, newDesignation);

                    if (success) {
                        refreshCategoryTable();
                    } else {
                        NotificationService.error("Failed to update category");
                    }
                } catch (Exception e) {
                    NotificationService.error("Error updating category: " + e.getMessage());
                }
            });

        } catch (Exception e) {
            NotificationService.error("Error editing category: " + e.getMessage());
        }
    }

    @FXML
    void disableCategoryAction(ActionEvent event) {
        CategoryDTO selectedCategory = categoryTable.getSelectionModel().getSelectedItem();
        if (selectedCategory == null) {
            NotificationService.warning("Please select a category to disable");
            return;
        }

        try {
            if (categoryController.isCatEnabled(selectedCategory.internID)) {
                boolean success = categoryController.deactivateFigureCategory(selectedCategory.internID);

                if (success) {
                    refreshCategoryTable();
                } else {
                    NotificationService.error("Failed to disable category");
                }
            } else {
                boolean success = categoryController.activateFigureCategory(selectedCategory.internID);

                if (success) {
                    refreshCategoryTable();
                } else {
                    NotificationService.error("Failed to disable category");
                }
            }

        } catch (Exception e) {
            NotificationService.error("Error disabling category: " + e.getMessage());
        }
    }

    private void refreshCategoryTable() {
        try {
            categoryList.clear();
            categoryList.addAll(categoryController.getFigureCategories());
        } catch (Exception e) {
            NotificationService.error("Error loading categories: " + e.getMessage());
        }
    }

    private void setupCategoryTable() {
        categoryList = FXCollections.observableArrayList();

        categoryDesignationColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().designation));

        statusCategoryColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().active.toString()));

        categoryTable.setItems(categoryList);

        categoryTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            boolean hasSelection = (newSelection != null);
            editCategory.setDisable(!hasSelection);
            disableCategory.setDisable(!hasSelection);
        });

        editCategory.setDisable(true);
        disableCategory.setDisable(true);

        refreshCategoryTable();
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
    void calendarAction(ActionEvent event) {
        /*
        try {
            GlobalGUIController.changeScene(FileLocs.CALENDAR);
        } catch (IOException e) {
            NotificationService.error(e.getMessage());
        }

         */
    }

    @FXML
    void usersAction(ActionEvent event) {
        try {
            GlobalGUIController.changeScene(FileLocs.USERS);
        } catch (IOException e) {
            NotificationService.error(e.getMessage());
        }
    }

    public void disableByRole() throws UnauthorizedException {
        costumBtn.setDisable(true);
        figBtn.setDisable(true);
        showBtn.setDisable(true);
        calendarBtn.setDisable(true);
        droneBtn.setDisable(true);
        userBtn.setDisable(true);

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

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            disableByRole();
            setupCategoryTable();
        } catch (UnauthorizedException e) {
            throw new RuntimeException(e);
        }
    }
}