package controller;

import domain.catalogue.Figure;
import domain.droneModel.DroneModel;
import domain.proposalTemplate.Document;
import domain.showProposal.DroneModelQuantity;
import domain.showProposal.ProposalStatus;
import domain.showProposal.ShowProposal;
import domain.showRequest.ShowRequest;
import domainDTO.DocumentDTO;
import domainDTO.DroneModelDTO;
import domainDTO.FigureDTO;
import domainDTO.ShowProposalDTO;
import domainDTO.mapper.DroneModelMapper;
import domainDTO.mapper.FigureMapper;
import domainDTO.mapper.ShowProposalMapper;
import factory.DomainFactory;
import repository.*;
import services.auditLog.ActionHistoryService;
import utils.FileReader;
import utils.NotificationService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller class responsible for managing Show Proposals.
 * It provides functionalities to create, retrieve, and update show proposals,
 * and interacts with repositories, mappers, and utility services.
 */
public class ShowProposalController {
    private final ActionHistoryService actionHistoryService;
    private ShowProposalRepository showProposalRepository;
    private ShowRequestRepository showRequestRepository;
    private FigureRepository figureRepository;
    private DroneModelRepository droneModelRepository;
    private DroneRepository droneRepository;
    private ShowProposalTemplateController showProposalTemplateController;
    private CustomerController customerController;

    /**
     * Constructs a new ShowProposalController and initializes all required repositories and services.
     */
    public ShowProposalController() {
        showProposalRepository = new ShowProposalRepository();
        showRequestRepository = new ShowRequestRepository();
        figureRepository = new FigureRepository();
        droneModelRepository = new DroneModelRepository();
        droneRepository = new DroneRepository();
        showProposalTemplateController = new ShowProposalTemplateController();
        actionHistoryService = new ActionHistoryService();
        customerController = new CustomerController();
    }

    /**
     * Retrieves all existing show proposals in the system.
     *
     * @return a list of {@link ShowProposalDTO} objects
     */
    public List<ShowProposalDTO> getAllProposals() {
        return ShowProposalMapper.toDTOList(showProposalRepository.findAll());
    }

    /**
     * Creates a new show proposal based on the given request and template data.
     *
     * @param showRequestId the ID of the existing show request
     * @param templatedto   the DTO of the document template to be used
     * @param numberDrones  the number of drones to be used in the show
     * @param date          the scheduled date of the show
     * @param time          the scheduled time of the show
     * @param duration      the duration of the show in minutes
     * @param price         the price of the show in euros
     * @param latitude      the latitude coordinate of the show location
     * @param longitude     the longitude coordinate of the show location
     * @return {@code true} if the proposal was successfully created and saved, {@code false} otherwise
     */
    public boolean createShowProposal(Long showRequestId,
                                      DocumentDTO templatedto,
                                      int numberDrones,
                                      LocalDate date,
                                      LocalTime time,
                                      int duration,
                                      double price,
                                      double latitude,
                                      double longitude) {

        ShowRequest showRequest = showRequestRepository.findById(showRequestId);
        Document template = showProposalTemplateController.findById(templatedto.id);

        if (showRequest == null || template == null) {
            return false;
        }

        if (!customerController.isCustomerValidForOperations(showRequest.getCustomer().getInternID())) {
            NotificationService.error("Customer deleted or in Infringement to the company.");
            return false;
        }

        int order = showProposalRepository.getNextOrderNumberForYear(date.getYear());

        try {
            String name = FileReader.readGrammarName("lumifusion.dsl/show/DSLSHOW.g4");
            String content = FileReader.readCompleteFile("lumifusion.dsl/show/DSLSHOW.g4");


            ShowProposal proposal = DomainFactory.createShowProposal(
                    showRequest, numberDrones, date, time,
                    template, duration, price, latitude, longitude, order, name, content
            );

            if (proposal == null) {
                return false;
            }

            showProposalRepository.save(proposal);
            actionHistoryService.logAction(
                    "CREATE",
                    "SHOW PROPOSAL",
                    "Show Proposal (associated to " + proposal.getShowRequest().getShowRequestIdentifier() + ") created."
            );
            return true;
        }catch (Exception e){
            NotificationService.error("Error creating show proposal: " + e.getMessage());
            return false;
        }
    }

    /**
     * Updates the video URL associated with a given show proposal.
     *
     * @param url            the new video URL
     * @param showProposalId the ID of the show proposal to update
     */
    public boolean updateVideoUrl(String url, Long showProposalId) {
        try {
            ShowProposal proposal = showProposalRepository.findById(showProposalId);
            if (isShowUnmodifiableOrIrregularCustomer(proposal.getId())) return false;
            proposal.updateVideoUrl(url);
            showProposalRepository.save(proposal);
            actionHistoryService.logAction(
                    "UPDATE",
                    "SHOW PROPOSAL",
                    "Show Proposal video (associated to " + proposal.getShowProposalIdentifier().getId() + ") updated."
            );
            return true;
        } catch (Exception e) {
            NotificationService.error("Error updating video URL: " + e.getMessage());
            return false;
        }
    }

    /**
     * Retrieves all accepted show proposals for a given customer ID.
     *
     * @param cID the customer ID
     * @return a list of {@link ShowProposalDTO} objects representing accepted proposals
     */
    public List<ShowProposalDTO> getClientShowsAccepted(Long cID) {
        return ShowProposalMapper.toDTOList(showProposalRepository.findByCustomerIdInProduction(cID));
    }

    /**
     * Retrieves all show proposals awaiting a response for a given customer ID.
     *
     * @param cID the customer ID
     * @return a list of {@link ShowProposalDTO} objects representing pending proposals
     */
    public List<ShowProposalDTO> getClientShowsWaitingForAnswer(Long cID) {
        return ShowProposalMapper.toDTOList(showProposalRepository.findByCustomerIdAndWaitingForAnswer(cID));
    }

    /**
     * Adds a new figure to the proposal.
     *
     * @param figureId       the figure ID
     * @param showProposalId the show proposal
     * @param association    the type model association
     * @return a boolean flag
     */
    public boolean addFigure(Long figureId, Long showProposalId, Map<Long, List<String>> association) {
        try {
            Figure toAdd = figureRepository.findById(figureId);
            ShowProposal proposal = showProposalRepository.findById(showProposalId);

            if (isShowUnmodifiableOrIrregularCustomer(proposal.getId())) return false;
            if (!associationUsesAllDroneModels(association, proposal)) {
                NotificationService.warning("Association doesn't use all drone models of the show.");
                return false;
            }

            Map<DroneModel, List<String>> asso = new HashMap<>();
            for (Long key : association.keySet()) {
                droneModelRepository.findById(key);
                List<String> values = association.get(key);
                asso.put(droneModelRepository.findById(key), values);
            }

            int index = proposal.getFigures().size();

            proposal.addFigure(DomainFactory.createFigureAssociation(asso, toAdd, index));
            proposal.markAsNotSimulated();
            showProposalRepository.save(proposal);
            actionHistoryService.logAction(
                    "UPDATE",
                    "SHOW PROPOSAL",
                    "Show Proposal figure sequence (associated to " + proposal.getShowProposalIdentifier().getId() + ") updated."
            );
            return true;
        } catch (Exception e) {
            NotificationService.error("Error adding figure: " + e.getMessage());
            return false;
        }
    }

    /**
     * Checks if the provided association includes all drone models used in the given show proposal.
     *
     * @param association a mapping of drone model IDs to their associated command lists
     * @param proposal    the show proposal containing the set of drone models
     * @return {@code true} if the number of associated drone models matches the number in the proposal; {@code false} otherwise
     */
    private boolean associationUsesAllDroneModels(Map<Long, List<String>> association, ShowProposal proposal) {
        int a = proposal.getDroneModels().size();
        int b = association.size();
        return a == b;
    }

    /**
     * Retrieves all show drones models
     *
     * @param sID the show ID
     * @return a list of {@link DroneModelDTO} objects
     */
    public List<DroneModelDTO> getDroneModelDTOs(Long sID) {
        return DroneModelMapper.toDTOList(showProposalRepository.findById(sID).getDroneModels());
    }

    /**
     * Retrieves all figures associated with a given show proposal.
     *
     * @param showProposalId the ID of the show proposal to retrieve the figures for.
     * @return a list of {@link FigureDTO} objects representing the figures associated with the given show proposal.
     */
    public List<FigureDTO> getFiguresDTOs(Long showProposalId) {
        return FigureMapper.toDTOList(showProposalRepository.findById(showProposalId).getFigures());
    }

    /**
     * Configures the drone models and their quantities for a given show proposal.
     *
     * @param proposalId    the ID of the proposal to update
     * @param droneModelIds a list of drone model IDs to associate with the proposal
     * @param quantities    a list of quantities corresponding to each drone model
     * @return {@code true} if the configuration was successful; {@code false} otherwise
     */
    public boolean configureDroneModels(Long proposalId, List<Long> droneModelIds, List<Integer> quantities) {
        ShowProposal proposal = showProposalRepository.findById(proposalId);
        if (proposal == null) {
            NotificationService.error("Show Proposal not found (ID: " + proposalId + ").");
            return false;
        }

        if (isShowUnmodifiableOrIrregularCustomer(proposal.getId())) return false;

        if (!proposal.getTypeModelList().isEmpty()) {
            NotificationService.error("Cannot modify drone models because figures have already been associated with the proposal.");
            return false;
        }

        if (droneModelIds == null || quantities == null || droneModelIds.size() != quantities.size()) {
            NotificationService.error("Drone model list and quantities do not match.");
            return false;
        }

        int totalRequested = 0;
        for (Integer qty : quantities) {
            if (qty == null || qty <= 0) {
                NotificationService.error("Quantities must be positive numbers.");
                return false;
            }
            totalRequested += qty;
        }

        if (totalRequested > proposal.getNumberOfDrones().numberCount()) {
            NotificationService.error("The total number of drone models (" + totalRequested + ") exceeds the allowed number of drones (" + proposal.getNumberOfDrones().numberCount() + "). Please correct this and try again.");
            return false;
        }

        try {
            proposal.clearAllDroneModelQuantities();

            for (int i = 0; i < droneModelIds.size(); i++) {
                Long modelId = droneModelIds.get(i);
                Integer requestedQty = quantities.get(i);

                if (modelId == null || requestedQty == null || requestedQty < 0) {
                    NotificationService.error("Model or quantity invalid for " + i + ".");
                    return false;
                }

                DroneModel model = droneModelRepository.findById(modelId);
                int availableActive = droneRepository.findActiveByModel(model).size();
                if (requestedQty > availableActive) {
                    NotificationService.error(
                            String.format("The solicited quantity (%d) for the model '%s' exceeds the active stock (%d). Please correct this and try again.",
                                    requestedQty, model.getName(), availableActive));
                    return false;
                }

                proposal.addDroneModel(DomainFactory.createDroneModelAssociation(model, requestedQty));
            }

            proposal.markAsNotSimulated();
            showProposalRepository.save(proposal);
            actionHistoryService.logAction(
                    "UPDATE",
                    "SHOW PROPOSAL",
                    "Show Proposal drones models updated successfully (ID: " +
                            proposal.getShowProposalIdentifier().getId() + ")."
            );
            return true;

        } catch (Exception e) {
            NotificationService.error("Error adding the drone models: " + e.getMessage());
            return false;
        }
    }

    /**
     * Sends a show proposal to the customer by marking it as sent and saving the updated state.
     * Also logs the action in the action history.
     * <p>
     * The proposal will not be sent if it is unmodifiable or associated with an irregular customer.
     * </p>
     *
     * @param pID the unique identifier of the show proposal to be sent
     * @return {@code true} if the proposal was successfully sent; {@code false} otherwise
     */
    public boolean sendProposal(Long pID) {
        try {
            ShowProposal show = showProposalRepository.findById(pID);
            if (isShowUnmodifiableOrIrregularCustomer(pID)) return false;

           /* String proposalContent = sendProposalHelper(show);
            PluginFactory pluginFactory = new PluginFactory();
            ProposalStrategy proposalStrategy = pluginFactory.getStrategy();

            Falta implementar validar o proposal ou seja o plugin não ta feito
            */
            show.markAsSent();
            showProposalRepository.save(show);

            actionHistoryService.logAction(
                    "UPDATE",
                    "SHOW PROPOSAL",
                    "Proposal " + show.getShowProposalIdentifier().getId() + " sent to the customer."
            );

            return true;

        } catch (Exception e) {
            NotificationService.error("Error sending proposal: " + e.getMessage());
            return false;
        }
    }

    private String sendProposalHelper(ShowProposal show) {
        try {
            Document template = show.getTemplate();
            if (template == null) {
                NotificationService.error("Template not found for proposal ID: " + show.getId());
                return null;
            }

            ShowRequest request = show.getShowRequest();
            String language = template.getLanguage().toLowerCase(); // "pt" ou "en"
            StringBuilder result = new StringBuilder();

            // Dados comuns
            String customerName = request.getCustomer().getName().getFullName();
            String customerAddress = request.getCustomer().getAddress().toString();
            String vat = request.getCustomer().getVatNumber().getVat();
            String proposalNumber = show.getShowProposalIdentifier().getId();
            String date = request.getSchedule().getDate().toString();
            String time = request.getSchedule().getTime().toString();
            String videoLink = show.getVideo().getVideoPath() != null ? show.getVideo().getVideoPath() : "https://videoshow/default.mp4";
            double price = show.getPrice();
            double insuranceValue = price * 0.1;
            int duration = show.getDuration().getMinutes();


            String crmName = AuthController.getCurrentUser().getEmail().getEmail();

            String coordinates = String.format("%.6f, %.6f",
                    request.getLocation().getLatitude(),
                    request.getLocation().getLongitude()
            );

            // Cabeçalho
            if (language.equals("pt")) {
                result.append("Exmos. Senhores\n");
            } else {
                result.append("Dear Sirs,\n");
            }
            result.append(customerName).append("\n");
            result.append(customerAddress).append("\n");
            result.append(vat).append("\n\n");

            result.append("Referência ").append(proposalNumber).append(" / ").append(date).append("\n");

            // Corpo principal
            if (language.equals("pt")) {
                result.append("Proposta de Show\n\n")
                        .append("A Shodrone tem o prazer de submeter à V/ apreciação uma proposta para execução de um show aéreo com drones, conforme descrição abaixo. ")
                        .append("A Shodrone é uma empresa que dá prioridade à segurança, pelo que usa a mais avançada tecnologia de IA para apoiar o desenvolvimento dos seus shows, sendo que todos os shows são prévia e cuidadosamente testados/simulados com a tecnologia AI-Test© antes de serem apresentados ao cliente. ")
                        .append("No link ").append(videoLink).append(" encontra-se um vídeo com a simulação do show proposto.\n\n")
                        .append("Com a aplicação do AI-Test©, um exclusivo da Shodrone, temos a confiança de oferecer um seguro de responsabilidade civil no valor de ")
                        .append(String.format("%.2f", insuranceValue)).append("€ para o show. Os dados detalhados do show são apresentados em anexo.\n\n")
                        .append("Estando certos que seremos alvo da V/ preferência.\n\n")
                        .append("Subscrevemo-nos ao dispor.\n\n")
                        .append("Melhores cumprimentos,\n\n")
                        .append(crmName).append("\nCRM Manager\n\n");
            } else {
                result.append("Show Proposal\n\n")
                        .append("Shodrone is pleased to submit for your consideration a proposal for the execution of an aerial show with drones, as described below. ")
                        .append("Shodrone is a company that prioritizes safety, which is why it uses the most advanced AI technology to support the development of its shows, with all shows being previously and carefully tested/simulated with AI-Test© technology before being presented to the client. ")
                        .append("In the link ").append(videoLink).append(" there is a video with a simulation of the proposed show.\n\n")
                        .append("With the application of AI-Test©, a Shodrone exclusive, we are confident in offering liability insurance in the amount of ")
                        .append(String.format("%.2f", insuranceValue)).append("€ for the show. Detailed show data is presented in the attachment.\n\n")
                        .append("Being certain that we will be the target of your preference.\n\n")
                        .append("We subscribe at your disposal.\n\n")
                        .append("Best regards,\n\n")
                        .append(crmName).append("\nCRM Manager\n\n");
            }

            // Page break
            result.append("[page break]\n\n");

            // Anexo
            if (language.equals("pt")) {
                result.append("Anexo – Detalhes do Show ").append(proposalNumber).append("\n\n");
                result.append("Local de realização – ").append(coordinates).append("\n");
                result.append("Data – ").append(date).append("\n");
                result.append("Hora – ").append(time).append("\n");
                result.append("Duração – ").append(duration).append(" minutos\n\n");

                result.append("#Lista de drones utilizados\n");
            } else {
                result.append("Attachment – Show Details ").append(proposalNumber).append("\n\n");
                result.append("Location – ").append(coordinates).append("\n");
                result.append("Date – ").append(date).append("\n");
                result.append("Time – ").append(time).append("\n");
                result.append("Duration – ").append(duration).append(" minutes\n\n");

                result.append("#List of used drones\n");
            }

            for (DroneModelQuantity drone : show.getDroneModelQuantities()) {
                result.append(drone.getDroneModel()).append(" – ").append(drone.getQuantity());
                result.append(language.equals("pt") ? " unidades.\n" : " units.\n");
            }

            // Lista de figuras
            if (language.equals("pt")) {
                result.append("\n#Lista de figuras\n");
            } else {
                result.append("\n#List of figures\n");
            }

            int pos = 1;
            for (Figure fig : show.getFigures()) {
                result.append(pos++).append(" – ").append(fig.getCategory()).append("\n");
            }

            return result.toString();
        } catch (Exception e) {
            NotificationService.error("Error generating proposal content: " + e.getMessage());
            return null;
        }
    }


    /**
     * Simulates the approval of a show proposal with the given proposal ID.
     * <p>
     * This method attempts to retrieve the show proposal by its ID, checks if it is modifiable
     * and if the customer is regular, simulates the approval, saves the updated proposal,
     * and logs the action. If any exception occurs during the process, an error notification is sent.
     * </p>
     *
     * @param pID the unique identifier of the show proposal to simulate approval for
     * @return {@code true} if the simulation was successful; {@code false} otherwise
     */
    public boolean simulateProposal(Long pID) {
        try {
            ShowProposal show = showProposalRepository.findById(pID);
            if (isShowUnmodifiableOrIrregularCustomer(pID)) return false;

            show.simulateProposalApproved();
            showProposalRepository.save(show);
            //ReportToPDF.generateReport("simulate-show-" + System.currentTimeMillis() + ".pdf");
            actionHistoryService.logAction(
                    "UPDATE",
                    "SHOW PROPOSAL",
                    "Proposal " + show.getShowProposalIdentifier().getId() + " simulation approved."
            );
            return true;
        } catch (Exception e) {
            NotificationService.error("Error simulating proposal: " + e.getMessage());
            return false;
        }
    }

    /**
     * Checks whether a show proposal is unmodifiable due to its status
     * or if its customer is invalid or irregular.
     *
     * @param id the ID of the show proposal
     * @return {@code true} if the show proposal cannot be modified or the customer is invalid; {@code false} otherwise
     */
    public boolean isShowUnmodifiableOrIrregularCustomer(Long id) {
        try {
            ShowProposal proposal = showProposalRepository.findById(id);
            if (proposal.getProposalStatus() == ProposalStatus.APPROVED || proposal.getProposalStatus() == ProposalStatus.NOT_APPROVED || proposal.getProposalStatus() == ProposalStatus.CUSTOMER_APPROVED || proposal.getProposalStatus() == ProposalStatus.SENT) {
                return true;
            }

            if (!customerController.isCustomerValidForOperations(proposal.getShowRequest().getCustomer().getInternID())) {
                return true;
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Approves a proposal based on customer's approval.
     *
     * @param proposalId the ID of the proposal to approve
     * @return {@code true} if the proposal was approved successfully; {@code false} otherwise
     */
    public boolean approveProposalByCustomer(Long proposalId) {
        ShowProposal proposal = showProposalRepository.findById(proposalId);
        if (proposal == null) {
            return false;
        }
        try {
            proposal.customerApproval();
            showProposalRepository.save(proposal);
            actionHistoryService.logAction(
                    "UPDATE",
                    "SHOW PROPOSAL",
                    "Proposal " + proposal.getShowProposalIdentifier().getId() + " approved by customer."
            );
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Rejects a proposal based on customer's rejection with a reason.
     *
     * @param proposalId the ID of the proposal to reject
     * @param reason     the reason for rejection provided by the customer
     * @return {@code true} if the proposal was rejected successfully; {@code false} otherwise
     */
    public boolean rejectProposalByCustomer(Long proposalId, String reason) {
        ShowProposal proposal = showProposalRepository.findById(proposalId);
        if (proposal == null) {
            return false;
        }
        try {
            proposal.rejectProposal(reason);

            showProposalRepository.save(proposal);
            actionHistoryService.logAction(
                    "UPDATE",
                    "SHOW PROPOSAL",
                    "Proposal " + proposal.getShowProposalIdentifier().getId() + " not approved by customer."
            );
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Approves a proposal internally after customer approval.
     *
     * @param proposalId the ID of the proposal to approve
     * @return {@code true} if the proposal was approved successfully; {@code false} otherwise
     */
    public boolean approveProposal(Long proposalId) {
        ShowProposal proposal = showProposalRepository.findById(proposalId);
        if (proposal == null) {
            NotificationService.error("Proposal not found.");
            return false;
        }

        if (proposal.getProposalStatus() != ProposalStatus.CUSTOMER_APPROVED) {
            NotificationService.error("Proposal must be in CUSTOMER_APPROVED state to be approved.");
            return false;
        }

        try {
            proposal.approveProposal();
            showProposalRepository.save(proposal);
            actionHistoryService.logAction(
                    "UPDATE",
                    "SHOW PROPOSAL",
                    "Proposal " + proposal.getShowProposalIdentifier().getId() + " marked as APPROVED."
            );
            return true;
        } catch (Exception e) {
            NotificationService.error("Error approving proposal: " + e.getMessage());
            return false;
        }
    }

    /**
     * Retrieves a show proposal by its ID.
     *
     * @param proposalId the ID of the proposal to retrieve
     * @return a {@link ShowProposalDTO} representing the proposal, or null if not found
     */
    public ShowProposalDTO getProposalById(Long proposalId) {
        return ShowProposalMapper.toDTO(showProposalRepository.findById(proposalId));
    }
}
