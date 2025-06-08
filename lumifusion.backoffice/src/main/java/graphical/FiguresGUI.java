package graphical;

import controller.FigureCatalogueController;
import controller.FigureCategoryController;
import domain.users.Role;
import domainDTO.CategoryDTO;
import domainDTO.FigureDTO;
import graphical.master.FileLocs;
import graphical.master.GlobalGUIController;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import services.plugins.figureDSLAnalyser.PluginController;
import services.plugins.figureDSLAnalyser.PluginDTO;
import services.plugins.figureDSLAnalyser.PluginMapper;
import utils.NotificationService;
import utils.UnauthorizedException;

import java.io.IOException;
import java.net.URL;
import java.text.Normalizer;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class FiguresGUI implements Initializable {
    private ObservableList<CategoryDTO> categoryList;
    private FigureCategoryController categoryController = new FigureCategoryController();
    private FigureCatalogueController catalogueController = new FigureCatalogueController();
    private List<FigureDTO> figureList = FXCollections.observableArrayList();

    @FXML
    private Button editFigure;

    @FXML
    private TableColumn<FigureDTO, String> codeColumn;

    @FXML
    private Button droneBtn;

    @FXML
    private Button auditBtn;

    @FXML
    private Button calendarBtn;

    @FXML
    private TableColumn<CategoryDTO, String> statusCategoryColumn;

    @FXML
    private Button showBtn;

    @FXML
    private Button userBtn;

    @FXML
    private TableColumn<FigureDTO, String> typeColumn;

    @FXML
    private TableColumn<FigureDTO, String> categoryColumn;

    @FXML
    private Button costumBtn;

    @FXML
    private Label durationLabel;

    @FXML
    private TableColumn<CategoryDTO, String> categoryDesignationColumn;

    @FXML
    private TableView<FigureDTO> figuresTable;

    @FXML
    private Button search;

    @FXML
    private TableColumn<FigureDTO, String> styleColumn;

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
    private TableColumn<FigureDTO, String> descriptionColumn;

    @FXML
    private Button editCategory;

    @FXML
    private Button disableCategory;

    @FXML
    private Button simulatebtn;


    @FXML
    void addNewFigureAction(ActionEvent event) throws IOException {
        GlobalGUIController.openNewScene(FileLocs.ADD_FIGURE, "Create New Figure");
        refreshFigureTable();
    }


    @FXML
    void editFigureAction(ActionEvent event) throws IOException {
        FigureDTO selectedFigure = figuresTable.getSelectionModel().getSelectedItem();
        if (selectedFigure == null) {
            NotificationService.warning("Please select a figure to edit.");
            return;
        }

        EditFigureGUI.setFigureToEdit(selectedFigure);
        GlobalGUIController.openNewScene(FileLocs.EDIT_FIGURE, "Edit Figure");
        refreshFigureTable();
    }

    @FXML
    void removeFigureAction(ActionEvent event) {
        FigureDTO selectedFigure = figuresTable.getSelectionModel().getSelectedItem();
        if (selectedFigure == null) {
            NotificationService.warning("Please select a figure to remove.");
            return;
        }

        // Confirmação para remoção (opcional, mas recomendado)
        Alert confirmationAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmationAlert.setTitle("Confirm Removal");
        confirmationAlert.setHeaderText(null);
        confirmationAlert.setContentText("Are you sure you want to remove the selected figure?");
        confirmationAlert.getDialogPane().getStylesheets().add(
                Objects.requireNonNull(NotificationService.class.getResource("/GUI/stylesheets/alert-styles.css")).toExternalForm()
        );
        confirmationAlert.getDialogPane().getStyleClass().add("alert-dialog");
        Optional<ButtonType> result = confirmationAlert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            boolean success = catalogueController.decommissionFigure(selectedFigure.internID);
            if (success) {
                // Remove da tabela visual imediatamente
                //figuresTable.getItems().remove(selectedFigure);
                // Opcional: atualizar labels ou limpar seleção
                clearDurationLabel();
            } else {
                NotificationService.error("Failed to remove figure.");
            }
        }
        refreshFigureTable();
    }


    private void refreshFigureTable() {
        FigureCatalogueController controller = new FigureCatalogueController();
        List<FigureDTO> reps = controller.getFigureCatalogue();

        figuresTable.getItems().clear();
        figuresTable.getItems().setAll(reps);
        figureList = FXCollections.observableArrayList(reps);
    }


    @FXML
    void searchBarAction(ActionEvent event) {
        searchFigure();
    }

    @FXML
    void simulateAction(ActionEvent event) {
        //VALIDAR SINTAXE DA FIGURA COM PLUGIN
    }

    @FXML
    void addNewCategoryAction(ActionEvent event) throws IOException {
        GlobalGUIController.openNewScene(FileLocs.ADD_CATEGORY, "Add New Category");
        refreshCategoryTable();
    }

    @FXML
    void editCategoryAction(ActionEvent event) throws IOException {
        CategoryDTO selectedCategory = categoryTable.getSelectionModel().getSelectedItem();
        if (selectedCategory == null) {
            NotificationService.warning("Please select a category to edit");
            return;
        }

        EditCatGUI.setCategoryToEdit(selectedCategory);
        GlobalGUIController.openNewScene(FileLocs.EDIT_CATEGORY, "Edit Category " + selectedCategory.designation);
        refreshCategoryTable(); // Refresh table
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
                    //refreshFigureTable();
                } else {
                    NotificationService.error("Failed to disable category");
                }
            } else {
                boolean success = categoryController.activateFigureCategory(selectedCategory.internID);

                if (success) {
                    refreshCategoryTable();
                    //refreshFigureTable();
                } else {
                    NotificationService.error("Failed to disable category");
                }
            }

        } catch (Exception e) {
            //e.printStackTrace();
            NotificationService.error("Error disabling category: " + e.getMessage());
        }
    }

    private void refreshCategoryTable() {
        FigureCategoryController controller = new FigureCategoryController();
        try {
            categoryList.clear();
            categoryList.addAll(controller.getFigureCategories());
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
    void auditAction(ActionEvent event) {
        try {
            GlobalGUIController.changeScene(FileLocs.AUDIT);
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
        try {
            GlobalGUIController.changeScene(FileLocs.CALENDAR);
        } catch (IOException e) {
            NotificationService.error(e.getMessage());
        }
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
        auditBtn.setDisable(true);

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
                    auditBtn.setDisable(false);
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
            editFigure.setDisable(true);
            removeFigure.setDisable(true);
            simulatebtn.setDisable(true);

            // Configurar colunas da tabela
            codeColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().catalogCode.toString()));
            descriptionColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().description));
            categoryColumn.setCellValueFactory(data -> {
                List<CategoryDTO> categories = data.getValue().category;
                String joinedCategories = categories.stream()
                        .map(category -> category.designation)
                        .collect(Collectors.joining(", "));
                return new SimpleStringProperty(joinedCategories);
            });
            styleColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().status));
            typeColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().type));

            refreshFigureTable();
            refreshPluginTableAndText();

            // Adicionar o listener para atualizar o label de duração
            figuresTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
                if (newSelection != null) {
                    updateDurationLabel(newSelection);
                    editFigure.setDisable(false);
                    removeFigure.setDisable(false);
                    simulatebtn.setDisable(false);

                } else {
                    clearDurationLabel();
                    editFigure.setDisable(true);
                    removeFigure.setDisable(true);
                    simulatebtn.setDisable(true);

                }
            });


            pluginDesignationColumn.setCellValueFactory(new PropertyValueFactory<>("Name"));
            pluginVersionColumn.setCellValueFactory(new PropertyValueFactory<>("DSLVersion"));

            pluginsDSLtable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
                if (newSelection != null) {
                    updateTextArea(newSelection);
                } else {
                    clearDSLText();
                }
            });

            refreshPluginTableAndText();
        } catch (UnauthorizedException e) {
            throw new RuntimeException(e);
        }
    }

    private void updateDurationLabel(FigureDTO figure) {
        if (figure != null) {
            String catalogueCode = figure.catalogCode != null ? figure.catalogCode : "No information found";
            String duration = (Double) figure.duration != null ? String.format("%.2f", figure.duration) : "No information found";
            String version = figure.version != null ? figure.version : "No information found";
            String dslVersion = figure.dslVersion != null ? figure.dslVersion : "No information found";

            catalogueCodeLabel.setText(catalogueCode);
            durationLabel.setText(duration);
            versionLabel.setText(version);
            dslversionLabel.setText(dslVersion);
        } else {
            // Limpar ou mostrar mensagem padrão
            catalogueCodeLabel.setText("");
            durationLabel.setText("");
            versionLabel.setText("");
            dslversionLabel.setText("");
        }
    }

    private void clearDurationLabel() {
        catalogueCodeLabel.setText("nod");
        durationLabel.setText("nod");
        versionLabel.setText("nod");
        dslversionLabel.setText("nod");
    }


    private String normalize(String text) {
        String temp = Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")   // remove os diacríticos (acentos)
                .replace("ç", "c")
                .replace("Ç", "C");

        // Passo 2: deixar só letras, números e vírgulas
        // Remove tudo que não for a-z, A-Z, 0-9 ou vírgula
        return temp.replaceAll("[^a-zA-Z0-9,]", "").toLowerCase();
    }

    private void searchFigure() {
        String keyword = searchBar.getText().toLowerCase().trim();

        if (keyword.isEmpty()) {
            // Mostrar todas as figuras se a barra de busca estiver vazia
            ObservableList<FigureDTO> allFigures = FXCollections.observableArrayList(figureList);
            figuresTable.setItems(allFigures);
            return;
        }

        // Normalizar o texto da palavra-chave
        String normalizedKeyword = normalize(keyword);

        // Filtrar figuras com base nos critérios adicionais: código, descrição, tipo, estilo, ou categorias
        List<FigureDTO> matchingFigures = figureList.stream()
                .filter(figure -> {
                    // Normalizar os atributos relevantes da figura
                    String normalizedCode = normalize(figure.catalogCode != null ? figure.catalogCode : "");
                    String normalizedDescription = normalize(figure.description != null ? figure.description : "");
                    String normalizedType = normalize(figure.type != null ? figure.type : "");
                    String normalizedCategories = figure.category.stream()
                            .map(category -> normalize(category.designation))
                            .collect(Collectors.joining(", "));

                    // Verificar se o texto buscado está em qualquer atributo
                    return normalizedCode.contains(normalizedKeyword)
                            || normalizedDescription.contains(normalizedKeyword)
                            || normalizedType.contains(normalizedKeyword)
                            || normalizedCategories.contains(normalizedKeyword);
                })
                .collect(Collectors.toList());

        if (matchingFigures.isEmpty()) {
            NotificationService.info("No figures found for the given keyword.");
            return;
        }

        // Atualizar a tabela com os resultados filtrados
        ObservableList<FigureDTO> observableResults = FXCollections.observableArrayList(matchingFigures);
        figuresTable.setItems(observableResults);

        // Selecionar e rolar para o primeiro item da lista de resultados
        if (!observableResults.isEmpty()) {
            figuresTable.getSelectionModel().select(0);
            figuresTable.scrollTo(0);
        }
    }


    //FOR PLUGINS
    @FXML
    private TextField searchBarPlugins;

    @FXML
    private Button searchPluginsBtn;

    @FXML
    private TableView<PluginDTO> pluginsDSLtable;

    @FXML
    private TableColumn<String, PluginDTO> pluginDesignationColumn;

    @FXML
    private Button addPluginDSLBtn;

    @FXML
    private TableColumn<String, PluginDTO> pluginVersionColumn;

    @FXML
    private TextArea pluginDSLviewer;

    private final static PluginController pluginController = new PluginController();

    @FXML
    void addPluginAction(ActionEvent event) throws IOException {
        GlobalGUIController.openNewScene(FileLocs.ADD_DSLPLUGIN, "Add New Plugin DSL");
        refreshPluginTableAndText();
    }

    @FXML
    void searchPluginsAction(ActionEvent event) {
        String query = searchBarPlugins.getText().trim().toLowerCase();

        PluginController controller = new PluginController();
        List<PluginDTO> results = controller.getAllPlugins().stream()
                .map(PluginMapper::toDTO)
                .filter(dto -> dto.name.toLowerCase().contains(query)
                        || dto.dslVersion.toLowerCase().contains(query)
                        || dto.grammarName.toLowerCase().contains(query))
                .toList();

        pluginsDSLtable.getItems().setAll(results);
        pluginDSLviewer.clear();
    }


    private void updatePluginTable(List<PluginDTO> plugins) {
        ObservableList<PluginDTO> data = FXCollections.observableArrayList();

        data.addAll(plugins);


        pluginDesignationColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        pluginVersionColumn.setCellValueFactory(new PropertyValueFactory<>("dslVersion"));


        pluginsDSLtable.setItems(data);
    }


    private void refreshPluginTableAndText() {
        pluginDSLviewer.clear();
        pluginsDSLtable.getItems().clear();

        PluginController pluginController = new PluginController();
        List<PluginDTO> pluginDTOList = pluginController.getAllPluginsDTO();


        updatePluginTable(pluginDTOList);
    }


    private void clearDSLText() {
        pluginDSLviewer.setText("");
    }

    private void updateTextArea(Object newSelection) {
        if (newSelection instanceof PluginDTO selectedDTO) {
            PluginController controller = new PluginController();
            List<PluginDTO> allPlugins = controller.getAllPluginsDTO();

            for (PluginDTO plugin : allPlugins) {
                if (plugin.dslVersion.equals(selectedDTO.dslVersion)) {
                    pluginDSLviewer.setText(plugin.grammar);
                    return;
                }
            }
            pluginDSLviewer.setText("Error: plugin not found in repository.");
        }
    }

}