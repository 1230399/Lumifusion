package graphical;

import controller.*;
import domain.users.Role;
import domain.valueObjects.DSLCode;
import domain.valueObjects.DSLVersion;
import domainDTO.*;
import graphical.master.FileLocs;
import graphical.master.GlobalGUIController;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;
import utils.NotificationService;
import utils.UnauthorizedException;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.util.*;
import java.util.stream.Collectors;

public class ShowsGUI implements Initializable {

    @FXML
    private Button droneBtn;

    @FXML
    private Button calendarBtn;

    @FXML
    private Button showBtn;

    @FXML
    private Label locationLabel;

    @FXML
    private Button userBtn;

    @FXML
    private Button auditBtn;

    @FXML
    private Button costumBtn;

    @FXML
    private TableView<ShowRequestDTO> tableShows;

    @FXML
    private TableColumn<ShowRequestDTO, String> idShowColumn;

    @FXML
    private TableColumn<ShowRequestDTO, String> customerShowColumn;

    @FXML
    private TableColumn<ShowRequestDTO, String> scheduleShowColumn;

    @FXML
    private ListView<String> showFiguresListView;

    @FXML
    private Label durationLabel;

    @FXML
    private Label numberOfDronesLabel;

    @FXML
    private Button search;

    @FXML
    private Button edit;

    @FXML
    private Button addVideo;

    @FXML
    private TextField searchBar;

    @FXML
    private TextField searchBarProposal;

    @FXML
    private Button figBtn;

    @FXML
    private Button ApproveBtn;

    @FXML
    private Button simulateBtn;

    @FXML
    private TableView<ShowProposalDTO> tableShowsProps;

    @FXML
    private TableColumn<ShowProposalDTO, String> idShowPropsColumn;

    @FXML
    private TableColumn<ShowProposalDTO, String> customerShowPropsColumn;

    @FXML
    private TableColumn<ShowProposalDTO, String> statusShowPropsColumn;

    @FXML
    private ListView<String> showPropsFiguresListView;

    @FXML
    private Label numberOfDronesLabelProps;

    @FXML
    private Label durationLabelProps;

    @FXML
    private Label locationLabelProps;

    @FXML
    private Label scheduleLabelProps;

    @FXML
    private Label videoLabelProps;

    @FXML
    private Label priceLabel;

    @FXML
    private Label rejectionLabelProps;

    @FXML
    private Label dslversionshowProps;

    @FXML
    private TreeView<String> modelQuantityAndTypeTreeView;

    @FXML
    private Label repLabelProps;

    @FXML
    private Button addModelProposalBtn;

    @FXML
    private Button sendProposalBtn;

    @FXML
    private Button searchProposal;

    @FXML
    private Button createProposal;

    @FXML
    private Button addFigureProps;

    @FXML
    private Button generateDslBtn;

    private final ShowRequestController showRequestController = new ShowRequestController();
    private final CustomerController customerController = new CustomerController();
    private final FigureCatalogueController figuresController = new FigureCatalogueController();
    private final ShowProposalController showProposalController = new ShowProposalController();

    private void loadShowRequests() {
        ShowRequestController showRequestController1 = new ShowRequestController();
        List<ShowRequestDTO> shows = showRequestController1.getAllShowRequests();
        ObservableList<ShowRequestDTO> observableShows = FXCollections.observableArrayList(shows);

        idShowColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().showRequestIdentifier));

        customerShowColumn.setCellValueFactory(cellData -> {
            String vatNumber = cellData.getValue().customerVatNumber;
            Long customerId = customerController.findCustomerByVat(vatNumber);
            if (customerId != null) {
                CustomerDTO customer = customerController.findCustomerByID(customerId);
                if (customer != null) {
                    return new SimpleStringProperty(customer.name);
                }
            }
            return new SimpleStringProperty(vatNumber);
        });

        scheduleShowColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().schedule.toString()));

        tableShows.setItems(observableShows);
    }

    private void loadShowProposals() {
        ShowProposalController showProposalController = new ShowProposalController();
        List<ShowProposalDTO> proposals = showProposalController.getAllProposals();
        ObservableList<ShowProposalDTO> observableProposals = FXCollections.observableArrayList(proposals);

        idShowPropsColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().showProposalIdentifier));

        customerShowPropsColumn.setCellValueFactory(cellData -> {
            Long requestById = cellData.getValue().requestDTO.id;
            Long customerId = showRequestController.findRequestById(requestById).getCustomer().getInternID();
            if (customerId != null) {
                CustomerDTO customer = customerController.findCustomerByID(customerId);
                if (customer != null) {
                    return new SimpleStringProperty(customer.name);
                }
            }
            return new SimpleStringProperty("Not found");
        });

        statusShowPropsColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().status.toString()));

        tableShowsProps.setItems(observableProposals);
    }

    private void fillProposalDetailLabels(ShowProposalDTO proposal) {
        ShowRequestDTO showRequest = proposal.requestDTO;
        if (showRequest != null) {
            durationLabelProps.setText(proposal.duration + " min");
            numberOfDronesLabelProps.setText(String.valueOf(proposal.numberOfDrones));
            locationLabelProps.setText(proposal.getLocation());
            scheduleLabelProps.setText(proposal.getSchedule());
            videoLabelProps.setText(proposal.videoUrl != null ? proposal.videoUrl : "N/A");
            priceLabel.setText(proposal.price + " €");
            repLabelProps.setText(proposal.reportId != null ? (proposal.reportId) : "N/A");
            rejectionLabelProps.setText(proposal.rejectReason != null ? (proposal.rejectReason) : "N/A");
            dslversionshowProps.setText(proposal.dslV);

            List<String> figures = proposal.figures.stream()
                    .map(figure -> figure.catalogCode + ": " + figure.description)
                    .toList();

            showPropsFiguresListView.setItems(FXCollections.observableArrayList(figures));
            buildDroneModelTreeView(proposal.showProposalId);
        }
    }

    private void buildDroneModelTreeView(Long showProposalId) {
        ShowProposalController showProposalController = new ShowProposalController();
        try {
            Map<DroneModelDTO, Integer> quantityMap = showProposalController.getProposalById(showProposalId).modelQuantities;
            List<AssociatedFigureDTO> association = showProposalController.getProposalById(showProposalId).typeModelAssociation;

            // Group associations by model name and type
            Map<String, Map<String, List<AssociatedFigureDTO>>> groupedAssociations = new HashMap<>();

            for (AssociatedFigureDTO assoc : association) {
                String modelName = assoc.droneModel.modelName;
                String type = assoc.type;

                // Get or create model map
                Map<String, List<AssociatedFigureDTO>> modelMap = groupedAssociations.computeIfAbsent(modelName, k -> new HashMap<>());

                // Get or create type list
                List<AssociatedFigureDTO> typeList = modelMap.computeIfAbsent(type, k -> new ArrayList<>());

                // Add association to the list
                typeList.add(assoc);
            }

            // Create root item
            TreeItem<String> rootItem = new TreeItem<>("Drone Models");
            rootItem.setExpanded(false);

            // Iterate through drone models
            for (Map.Entry<DroneModelDTO, Integer> entry : quantityMap.entrySet()) {
                DroneModelDTO droneModel = entry.getKey();
                Integer quantity = entry.getValue();

                // Create parent node with model name and quantity
                String modelDisplayName = droneModel.modelName + " (Qty: " + quantity + ")";
                TreeItem<String> modelItem = new TreeItem<>(modelDisplayName);
                modelItem.setExpanded(false); // Start collapsed

                // Get types and figures for this model
                Map<String, List<AssociatedFigureDTO>> typesForModel = groupedAssociations.get(droneModel.modelName);

                if (typesForModel != null && !typesForModel.isEmpty()) {
                    for (Map.Entry<String, List<AssociatedFigureDTO>> typeEntry : typesForModel.entrySet()) {
                        String type = typeEntry.getKey();
                        List<AssociatedFigureDTO> figures = typeEntry.getValue();

                        // Create type node
                        TreeItem<String> typeItem = new TreeItem<>(type);
                        typeItem.setExpanded(false);

                        // Add figures as children of the type
                        for (AssociatedFigureDTO figure : figures) {
                            String figureDisplay = figure.figure.catalogCode + " - " + figure.figure.description;
                            TreeItem<String> figureItem = new TreeItem<>(figureDisplay);
                            typeItem.getChildren().add(figureItem);
                        }

                        modelItem.getChildren().add(typeItem);
                    }
                } else {
                    TreeItem<String> noTypesItem = new TreeItem<>("No types available");
                    modelItem.getChildren().add(noTypesItem);
                }

                rootItem.getChildren().add(modelItem);
            }

            // Set the root item to the TreeView
            modelQuantityAndTypeTreeView.setRoot(rootItem);
            modelQuantityAndTypeTreeView.setShowRoot(false); // Hide the root item

        } catch (Exception e) {
            NotificationService.error("Error loading drone model information: " + e.getMessage());
        }
    }

    private void fillDetailLabels(ShowRequestDTO show) {
        durationLabel.setText(show.duration + " min");
        numberOfDronesLabel.setText(String.valueOf(show.numberOfDrones));
        locationLabel.setText(show.getLocation());

        List<FigureDTO> dtos = figuresController.getFiguresByCode(show.figures);
        List<String> figureDescriptions = dtos.stream()
                .map(dto -> dto.catalogCode + ": " + dto.description)
                .collect(Collectors.toList());
        showFiguresListView.setItems(FXCollections.observableArrayList(figureDescriptions));
    }

    @FXML
    void createNewRequestAction(ActionEvent event) throws IOException {
        GlobalGUIController.openNewScene(FileLocs.ADD_SHOW_REQUEST, "Create New Show Request");
        loadShowRequests();
    }

    @FXML
    void searchBarAction(ActionEvent event) {
        String query = searchBar.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            loadShowRequests();
            return;
        }

        List<ShowRequestDTO> allShows = showRequestController.getAllShowRequests();

        List<ShowRequestDTO> filteredShows = allShows.stream()
                .filter(show -> {
                    String vat = show.customerVatNumber;
                    Long customerId = customerController.findCustomerByVat(vat);
                    if (customerId != null) {
                        CustomerDTO customer = customerController.findCustomerByID(customerId);
                        if (customer != null && customer.name.toLowerCase().contains(query)) {
                            return true;
                        }
                    }

                    // Search by Show Request ID
                    if (show.showRequestIdentifier.toLowerCase().contains(query)) {
                        return true;
                    }

                    return false;
                })
                .toList();

        ObservableList<ShowRequestDTO> observableShows = FXCollections.observableArrayList(filteredShows);
        tableShows.setItems(observableShows);
    }

    @FXML
    void editAction(ActionEvent event) throws IOException {
        ShowRequestDTO selectedShow = tableShows.getSelectionModel().getSelectedItem();

        if (selectedShow == null) {
            NotificationService.warning("Please select a show request to edit.");
            return;
        }
        EditShowRequestGUI.setShowRequestDTO(selectedShow);
        GlobalGUIController.openNewScene(FileLocs.EDIT_SHOW_REQUEST, "Edit Show Request " + selectedShow.showRequestIdentifier);

        loadShowRequests();
    }

    @FXML
    void addFigureAction(ActionEvent event) throws IOException {
        AddFigureProposalGUI.setProposalDto(tableShowsProps.getSelectionModel().getSelectedItem());
        GlobalGUIController.openNewScene(FileLocs.ADD_FIGURE_PROPOSAL, "Add new figure to proposal " + tableShowsProps.getSelectionModel().getSelectedItem().showProposalId);
        loadShowProposals();
        showPropsFiguresListView.getItems().clear();
        tableShowsProps.getSelectionModel().clearSelection();
    }

    @FXML
    void addModelAction(ActionEvent event) throws IOException {
        ShowProposalDTO sel = tableShowsProps.getSelectionModel().getSelectedItem();
        if (sel == null) {
            NotificationService.warning("First select a show proposal to edit.");
            return;
        }

        if (sel.figures != null && !sel.figures.isEmpty()) {
            NotificationService.warning("It's not possible do edit the drone model because these proposal already has figures associated with it.");
            return;
        }

        AddDroneModelProposalGUI.setProposalDto(sel);
        GlobalGUIController.openNewScene(
                FileLocs.ADD_MODEL_PROPOSAL,
                "Add Drone Model to proposal " + sel.showProposalId
        );
        loadShowProposals();
        tableShowsProps.getSelectionModel().clearSelection();
    }


    @FXML
    void generateDslAction(ActionEvent event) throws Exception {
        ShowProposalDTO sel = tableShowsProps.getSelectionModel().getSelectedItem();
        if (sel == null) {
            return;
        }

        try {
            ShowGenerateController showGenerateController = new ShowGenerateController();
            DSLCode showDSL = showGenerateController.generateShowDescription(sel.showProposalId);
            DSLVersion version = new DSLVersion(sel.dslV);

            if (showDSL != null) {
                exportDSLToFile(showDSL, version, sel.showProposalId);
            } else {
                NotificationService.error("Failed to generate DSL for the selected proposal.");
            }
        } catch (Exception e) {
            NotificationService.error("Error generating DSL: " + e.getMessage());
        }

        loadShowProposals();
        tableShowsProps.getSelectionModel().clearSelection();
    }

    private void exportDSLToFile(DSLCode showDSL, DSLVersion version, Long proposalId) {
        DirectoryChooser directoryChooser = new DirectoryChooser();
        directoryChooser.setTitle("Select Export Directory");
        directoryChooser.setInitialDirectory(new File(System.getProperty("user.home")));

        Stage stage = (Stage) tableShowsProps.getScene().getWindow();
        File selectedDirectory = directoryChooser.showDialog(stage);

        if (selectedDirectory != null) {
            String fileName = "show-dsl-proposal-" + proposalId + ".txt";

            try {
                File exportFile = new File(selectedDirectory, fileName);
                String dslContent = generateDSLContent(showDSL, version);

                try (FileWriter writer = new FileWriter(exportFile)) {
                    writer.write(dslContent);
                }

                NotificationService.info("DSL exported successfully to: " + exportFile.getAbsolutePath());

            } catch (IOException e) {
                NotificationService.error("Error exporting DSL file: " + e.getMessage());
            }
        }
    }

    private void cleanTree() {
        modelQuantityAndTypeTreeView.setRoot(null);
    }

    private String generateDSLContent(DSLCode showDSL, DSLVersion dslVersion) {
        if (showDSL == null) {
            return "// No DSL data available";
        }

        StringBuilder content = new StringBuilder();

        // Add header with version information
        content.append("// Show DSL Export\n");
        content.append("// Generated on: ").append(java.time.LocalDateTime.now()).append("\n");

        if (showDSL.getCode() != null) {
            content.append("// DSL Version: ").append(dslVersion.getVersion()).append("\n");
        }

        content.append("\n");

        // Add the actual DSL code
        if (showDSL.getCode() != null) {
            content.append(showDSL.getCode());
        } else {
            content.append("// No DSL code available");
        }

        return content.toString();
    }

    @FXML
    void simulateProposalAction(ActionEvent event) {
        try {
            boolean f = showProposalController.simulateProposal(tableShowsProps.getSelectionModel().getSelectedItem().showProposalId);
            if (!f) {
                NotificationService.warning("Proposal simulation failed.");
            }
        } catch (Exception e) {
            NotificationService.error("Error simulating proposal: " + e.getMessage());
        } finally {
            loadShowRequests();
            loadShowProposals();
        }
    }

    @FXML
    void createProposalAction(ActionEvent event) throws IOException {
        AddShowProposalGUI.setShowRequestDTO(tableShows.getSelectionModel().getSelectedItem());
        GlobalGUIController.openNewScene(FileLocs.ADD_SHOW_PROPOSAL, "Create New Show Proposal");
        loadShowProposals();
    }

    @FXML
    void addVideoAction(ActionEvent event) throws IOException {
        AddVideoGUI.setShowRequestDTO(tableShowsProps.getSelectionModel().getSelectedItem());
        GlobalGUIController.openNewScene(FileLocs.ADD_VIDEO_PROPOSAL, "Add Video Proposal");
        loadShowProposals();
    }


    @FXML
    void searchBarProposalAction(ActionEvent event) {

        String query = searchBarProposal.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            loadShowRequests();
            return;
        }

        List<ShowProposalDTO> allShows = showProposalController.getAllProposals();

        List<ShowProposalDTO> filteredShows = allShows.stream()
                .filter(show -> {
                    String vat = showRequestController.findRequestById(show.requestDTO.id).getCustomer().getVatNumber().getVat();
                    Long customerId = customerController.findCustomerByVat(vat);
                    if (customerId != null) {
                        CustomerDTO customer = customerController.findCustomerByID(customerId);
                        if (customer != null && customer.name.toLowerCase().contains(query)) {
                            return true;
                        }
                    }

                    // Search by Show Request ID
                    if (show.showProposalIdentifier.toLowerCase().contains(query)) {
                        return true;
                    }


                    return false;
                })
                .toList();

        ObservableList<ShowProposalDTO> observableShows = FXCollections.observableArrayList(filteredShows);
        tableShowsProps.setItems(observableShows);

    }

    @FXML
    void sendProposalAction(ActionEvent event) {
        try {
            boolean f = showProposalController.sendProposal(tableShowsProps.getSelectionModel().getSelectedItem().showProposalId);
            if (!f) {
                NotificationService.warning("Proposal sending failed.");
            }
        } catch (Exception e) {
            NotificationService.error("Error sending proposal: " + e.getMessage());
        } finally {
            loadShowRequests();
            loadShowProposals();
        }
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
    void auditAction(ActionEvent event) {
        try {
            GlobalGUIController.changeScene(FileLocs.AUDIT);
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

    @FXML
    void approveAction(ActionEvent event) {
        ShowProposalDTO selectedProposal = tableShowsProps.getSelectionModel().getSelectedItem();

        try {
            ShowProposalController controller = new ShowProposalController();
            boolean success = controller.approveProposal(selectedProposal.showProposalId);

            if (success) {
                NotificationService.info("Proposal successufully approved.");
                loadShowProposals();
                tableShowsProps.getSelectionModel().clearSelection();
                showPropsFiguresListView.getItems().clear();
            } else {
                NotificationService.error("Proposal could not be approved.");
            }
        } catch (Exception e) {
            NotificationService.error("Error approving proposal" + e.getMessage());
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
        addModelProposalBtn.setDisable(true);

        for (Role role : GlobalGUIController.getAuthController().getCurrentUser().getRoles()) {
            switch (role) {
                case ADMIN -> {
                    costumBtn.setDisable(false);
                    figBtn.setDisable(false);
                    showBtn.setDisable(false);
                    calendarBtn.setDisable(false);
                    droneBtn.setDisable(false);
                    userBtn.setDisable(false);
                    auditBtn.setDisable(false);
                    addModelProposalBtn.setDisable(false);
                }
                case CRM_MANAGER -> {
                    costumBtn.setDisable(false);
                    figBtn.setDisable(false);
                    showBtn.setDisable(false);
                    addModelProposalBtn.setDisable(false);
                }
                case CRM_COLLABORATOR -> {
                    costumBtn.setDisable(false);
                    figBtn.setDisable(false);
                    showBtn.setDisable(false);
                    addModelProposalBtn.setDisable(false);
                }
                case SHOW_DESIGNER -> {
                    showBtn.setDisable(false);
                    calendarBtn.setDisable(false);
                    addModelProposalBtn.setDisable(false);
                }
                case DRONE_TECH -> {
                    droneBtn.setDisable(false);
                    calendarBtn.setDisable(false);
                    addModelProposalBtn.setDisable(false);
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
        } catch (UnauthorizedException e) {
            throw new RuntimeException(e);
        }


        edit.setDisable(true);
        createProposal.setDisable(true);
        sendProposalBtn.setDisable(true);
        addVideo.setDisable(true);
        addFigureProps.setDisable(true);
        generateDslBtn.setDisable(true);
        addModelProposalBtn.setDisable(true);
        ApproveBtn.setDisable(true);
        simulateBtn.setDisable(true);


        showFiguresListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(String code, boolean empty) {
                super.updateItem(code, empty);
                if (empty || code == null) {
                    setText(null);
                } else {
                    setText(code);
                }
            }
        });

        tableShows.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel != null) {
                fillDetailLabels(sel);
                boolean isCustomerValid = !showRequestController.canModifyShowRequest(sel.id);
                edit.setDisable(isCustomerValid);
                createProposal.setDisable(isCustomerValid);
            } else {
                edit.setDisable(true);
                createProposal.setDisable(true);
            }
        });

        tableShowsProps.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel != null) {
                fillProposalDetailLabels(sel);

                String status = sel.status.toString();

                // Estados das propostas
                boolean isCustomerApproved = status.equals("CUSTOMER_APPROVED");
                boolean isSimApproved = status.equals("SIMULATION_APPROVED");
                boolean isSent = status.equals("SENT");
                boolean isAccepted = status.equals("ACCEPTED");
                boolean isRejected = status.equals("REJECTED");

                // Verifica se cliente está irregular ou proposta é imutável
                boolean isUnmodifiable = showProposalController.isShowUnmodifiableOrIrregularCustomer(sel.showProposalId);

                if (isUnmodifiable) {
                    // Se cliente irregular ou proposta imutável, desabilita tudo
                    ApproveBtn.setDisable(!isCustomerApproved);
                    sendProposalBtn.setDisable(true);
                    createProposal.setDisable(true);
                    addVideo.setDisable(true);
                    generateDslBtn.setDisable(true);
                    addFigureProps.setDisable(true);
                    addModelProposalBtn.setDisable(true);
                    simulateBtn.setDisable(true);
                    return;
                }

                // Verifica se existem drones e figuras
                boolean hasDrones = !new ShowProposalController().getDroneModelDTOs(sel.showProposalId).isEmpty();
                boolean hasFigures = !new ShowProposalController().getFiguresDTOs(sel.showProposalId).isEmpty(); // Assumindo que existe este método

                // Lógica dos botões baseada nos estados

                // APPROVE PROPOSAL: só ativo se CUSTOMER_APPROVED
                ApproveBtn.setDisable(!isCustomerApproved);

                // SEND PROPOSAL: só ativo se SIMULATION_APPROVED
                sendProposalBtn.setDisable(!isSimApproved);

                // Botões que devem estar desabilitados se já foi CUSTOMER_APPROVED, SENT, ACCEPTED ou REJECTED
                boolean isProposalFinalized = isCustomerApproved || isSent || isAccepted || isRejected;

                createProposal.setDisable(isProposalFinalized);
                addVideo.setDisable(isProposalFinalized);
                generateDslBtn.setDisable(isProposalFinalized);
                simulateBtn.setDisable(isProposalFinalized);

                // ADD FIGURE: precisa ter drones E não estar finalizada
                addFigureProps.setDisable(!hasDrones || isProposalFinalized);

                // EDIT DRONE MODELS: não pode estar ativo se já existem figuras OU se proposta finalizada
                addModelProposalBtn.setDisable(hasFigures || isProposalFinalized);

            } else {
                // Nenhuma proposta selecionada — desativa tudo
                ApproveBtn.setDisable(true);
                sendProposalBtn.setDisable(true);
                createProposal.setDisable(true);
                addVideo.setDisable(true);
                generateDslBtn.setDisable(true);
                addFigureProps.setDisable(true);
                addModelProposalBtn.setDisable(true);
                simulateBtn.setDisable(true);
                cleanTree();
            }
        });

        loadShowRequests();
        loadShowProposals();

        templateNameColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().name));
        templateLanguageColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().language));
        templateDescriptionColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().description));

        tableTemplates.setItems(FXCollections.observableArrayList(controller.getAllTemplateDTOs()));

        tableTemplates.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selectedTemplate) -> {
            if (selectedTemplate != null) {
                ObservableList<String> lines = FXCollections.observableArrayList(selectedTemplate.content.split("\\R"));
                templateListView.setItems(lines);
            } else {
                templateListView.getItems().clear();
            }
        });
    }


    //Template
    @FXML
    public TableColumn<DocumentDTO, String> templateDescriptionColumn;
    @FXML
    public TableColumn<DocumentDTO, String> templateLanguageColumn;
    @FXML
    public TableColumn<DocumentDTO, String> templateNameColumn;
    @FXML
    public TableView<DocumentDTO> tableTemplates;
    @FXML
    public Button searchTemplate;
    @FXML
    public Button addTemplate;
    @FXML
    public TextField searchBarTemplates;
    @FXML
    public ListView<String> templateListView;
    private static final ShowProposalTemplateController controller = new ShowProposalTemplateController();


    public void addTemplateAction(ActionEvent actionEvent) throws IOException {
        GlobalGUIController.openNewScene(FileLocs.ADD_TEMPLATE, "Add New Proposal Template");
        loadTemplatesInTable(controller.getAllTemplateDTOs());

    }

    private void loadTemplatesInTable(List<DocumentDTO> templates) {
        tableTemplates.setItems(FXCollections.observableArrayList(templates));
    }


    public void searchBarTemplatesAction(ActionEvent actionEvent) {
        String query = searchBarTemplates.getText().trim().toLowerCase();

        List<DocumentDTO> allTemplates = controller.getAllTemplateDTOs();

        List<DocumentDTO> filtered = allTemplates.stream()
                .filter(dto -> dto.name.toLowerCase().contains(query) ||
                        dto.description.toLowerCase().contains(query) ||
                        dto.language.toLowerCase().contains(query))
                .collect(Collectors.toList());

        loadTemplatesInTable(filtered);
    }


    public void searchBarTemplateAction(ActionEvent actionEvent) {
        String query = searchBarTemplates.getText().trim().toLowerCase();

        List<DocumentDTO> allTemplates = controller.getAllTemplateDTOs();

        List<DocumentDTO> filtered = allTemplates.stream()
                .filter(dto -> dto.name.toLowerCase().contains(query) ||
                        dto.description.toLowerCase().contains(query) ||
                        dto.language.toLowerCase().contains(query))
                .collect(Collectors.toList());

        loadTemplatesInTable(filtered);
    }
}
