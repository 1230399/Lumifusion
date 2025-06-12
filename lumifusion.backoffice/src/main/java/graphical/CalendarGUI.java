package graphical;

import controller.AuthController;
import domain.users.Role;
import domainDTO.ShowProposalDTO;
import domainDTO.mapper.ShowProposalMapper;
import graphical.master.FileLocs;
import graphical.master.GlobalGUIController;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.Pane;
import repository.ShowProposalRepository;
import utils.NotificationService;
import utils.UnauthorizedException;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class CalendarGUI implements Initializable {
    @FXML
    private TableView<ShowProposalTableView> agendaTable;
    @FXML
    private Button droneBtn;
    @FXML
    private Button calendarBtn;
    @FXML
    private Button showBtn;
    @FXML
    private TableColumn<ShowProposalTableView, String> dateColumn;
    @FXML
    private TableColumn<ShowProposalTableView, String> customerColumn;
    @FXML
    private Button userBtn;
    @FXML
    private Pane pane;
    @FXML
    private Button costumBtn;
    @FXML
    private Button auditBtn;
    @FXML
    private Button figBtn;
    @FXML
    private TableColumn<ShowProposalTableView, String> descriptionColumn;
    private CustomCalendarView calendarView;
    private LocalDate selectedDate;
    private ShowProposalRepository showProposalRepository;
    private List<ShowProposalDTO> allApprovedProposals;
    private ShowDetailsPopup showDetailsPopup;

    @FXML
    void clearSelectionAction(ActionEvent event) {
        selectedDate = null;
        calendarView.clearSelection();
        updateTable();
        NotificationService.info("Showing all proposals");
    }

    @FXML
    void prevMonthAction(ActionEvent event) {
        calendarView.previousMonth();
        updateTable();
    }

    @FXML
    void nextMonthAction(ActionEvent event) {
        calendarView.nextMonth();
        updateTable();
    }

    @FXML
    void logoutAction(ActionEvent event) {
        try {
            AuthController.logout();
            GlobalGUIController.changeScene(FileLocs.LOGIN);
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
    void dronesAction(ActionEvent event) throws IOException {
        try {
            GlobalGUIController.changeScene(FileLocs.DRONES);
        } catch (IOException e) {
            NotificationService.error(e.getMessage());
            System.out.println(e.getMessage());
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

        for (Role role : AuthController.getCurrentUser().getRoles()) {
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

    private void loadApprovedProposals() {
        try {
            // Verifica se o usuário é Admin
            boolean isAdmin = AuthController.getCurrentUser().getRoles().contains(Role.ADMIN);

            if (isAdmin) {
                // Admin vê todas as propostas aprovadas
                allApprovedProposals = ShowProposalMapper.toDTOList(showProposalRepository.findAllApproved());
            } else {
                // Outros usuários veem apenas suas propostas aprovadas
                Long currentUserId = AuthController.getCurrentUser().getId();
                allApprovedProposals = ShowProposalMapper.toDTOList(showProposalRepository.findApprovedByUserId(currentUserId));
            }
        } catch (Exception e) {
            NotificationService.error("Error loading Approved Shows: " + e.getMessage());
            allApprovedProposals = List.of();
        }
    }

    private void updateTable() {
        List<ShowProposalDTO> proposalsToShow;

        if (selectedDate == null) {
            // Se nenhuma data selecionada, mostra todas as propostas aprovadas
            proposalsToShow = allApprovedProposals;
        } else {
            // Filtra as propostas para a data selecionada
            proposalsToShow = allApprovedProposals.stream()
                    .filter(proposal -> {
                        LocalDate proposalDate = proposal.proposalDate;
                        return proposalDate.equals(selectedDate);
                    })
                    .collect(Collectors.toList());
        }

        // Converte para objetos de visualização da tabela
        ObservableList<ShowProposalTableView> tableData = FXCollections.observableArrayList();
        for (ShowProposalDTO proposal : proposalsToShow) {
            tableData.add(new ShowProposalTableView(proposal));
        }

        agendaTable.setItems(tableData);
    }

    private void setupTable() {
        // Configura as colunas da tabela
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        customerColumn.setCellValueFactory(new PropertyValueFactory<>("customer"));

        // Adiciona coloração das linhas baseada na data
        agendaTable.setRowFactory(tv -> {
            TableRow<ShowProposalTableView> row = new TableRow<>();


            // Adiciona click handler para mostrar detalhes
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 1 && row.getItem() != null) {
                    showDetailsPopup.showDetails(row.getItem().getOriginalProposal(), event.getScreenX(), event.getScreenY());
                }
            });

            return row;
        });
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        try {
            // Inicializa o repositório
            showProposalRepository = new ShowProposalRepository();
            showDetailsPopup = new ShowDetailsPopup();

            disableByRole();
            setupTable();
            loadApprovedProposals();

            calendarView = new CustomCalendarView();

            // Passa as propostas aprovadas para o calendário para destacar os dias
            calendarView.setApprovedProposals(allApprovedProposals);

            calendarView.prefWidthProperty().bind(pane.widthProperty());
            calendarView.prefHeightProperty().bind(pane.heightProperty());

            pane.getChildren().add(calendarView);

            calendarView.setOnDateSelected(selectedDate -> {
                this.selectedDate = selectedDate;
                updateTable();
            });

            // Inicializa a tabela mostrando todas as propostas
            updateTable();
        } catch (UnauthorizedException e) {
            throw new RuntimeException(e);
        }
    }

    // Classe interna para representar os dados na tabela
    public static class ShowProposalTableView {
        private final String date;
        private final String description;
        private final String customer;
        private final String location;
        private final ShowProposalDTO originalProposal;

        public ShowProposalTableView(ShowProposalDTO proposal) {
            this.originalProposal = proposal;
            this.date = proposal.proposalDate.format(DateTimeFormatter.ofPattern("dd-MM-yyyy")); // Assumindo formato adequado
            this.description = proposal.description; // Assumindo que Description tem toString()
            this.customer = proposal.costumerName; // Assumindo que Customer tem getName()
            this.location = proposal.getLocation(); // Assumindo que Geolocation tem toString()
        }

        // Getters para JavaFX PropertyValueFactory
        public String getDate() {
            return date;
        }

        public String getDescription() {
            return description;
        }

        public String getCustomer() {
            return customer;
        }

        public String getLocation() {
            return location;
        }

        public ShowProposalDTO getOriginalProposal() {
            return originalProposal;
        }
    }
}