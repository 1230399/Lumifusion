package controller;

import domain.catalogue.Figure;
import domain.droneModel.DroneModel;
import domain.plugin.Plugin;
import domain.proposalTemplate.Document;
import domain.showProposal.ProposalStatus;
import domain.showProposal.ShowProposal;
import domain.showProposal.Video;
import domain.showRequest.ShowRequest;
import domain.valueObjects.StringProposal;
import domainDTO.*;
import domainDTO.mapper.DroneModelMapper;
import domainDTO.mapper.FigureMapper;
import domainDTO.mapper.ProposalSummaryMapper;
import domainDTO.mapper.ShowProposalMapper;
import factory.DomainFactory;
import factory.PluginFactory;
import repository.*;
import services.auditLog.ActionHistoryService;
import services.plugins.core.PluginCompiler;
import services.plugins.strategy.ExecutionStrategy;
import services.plugins.visitors.ProposalTemplateFillerVisitor;
import utils.FileReader;
import utils.NotificationService;

import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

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
        } catch (Exception e) {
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
            proposal.assignVideo(new Video(url));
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
     * Sends a proposal to the customer after generating and validating its content.
     * <p>
     * The process includes:
     * <ul>
     *   <li>Checking if the proposal is modifiable and the customer is valid</li>
     *   <li>Filling the proposal template using a visitor and plugin-based compiler</li>
     *   <li>Validating the filled proposal content via the corresponding {@link ExecutionStrategy}</li>
     *   <li>Saving the updated proposal with the generated summary document</li>
     *   <li>Logging the action if the process succeeds</li>
     * </ul>
     * If any error occurs during this process, an error notification is triggered and {@code false} is returned.
     * </p>
     *
     * @param pID the ID of the {@link ShowProposal} to be processed and sent.
     * @return {@code true} if the proposal is successfully sent; {@code false} otherwise.
     */
    public boolean sendProposal(Long pID) {
        try {
            ShowProposal show = showProposalRepository.findById(pID);
            if (isShowUnmodifiableOrIrregularCustomer(pID)) return false;

            String templateContent = show.getTemplate().getContent();

            // Obter o plugin de proposta associado ao template
            ShowProposalTemplateRepository templateRepo = new ShowProposalTemplateRepository();
            Plugin proposalPlugin = show.getTemplate().getPluginCode();

            // Usar PluginCompiler para obter as classes de listener
            PluginCompiler compiler = new PluginCompiler(createTempDirAndFiles(proposalPlugin), proposalPlugin.getG4File().getGrammarName()) {
                @Override
                public String getEntryPointMethodName() {
                    return "proposal";
                }
            };

            // Visitor para preencher o template
            ProposalTemplateFillerVisitor visitor = new ProposalTemplateFillerVisitor(compiler);
            String filledContent = visitor.fillTemplate(templateContent, show);

            PluginFactory pluginFactory = new PluginFactory();
            ExecutionStrategy executionStrategy = pluginFactory.getStrategy(proposalPlugin);
            if (!executionStrategy.validate(proposalPlugin, filledContent)) {
                NotificationService.error("Proposal content did not pass validation.");
                return false;
            } else {
                show.changeSummaryDocument(new StringProposal(filledContent));

                // Caminho de saída do ficheiro gerado
                //String outputDir = System.getProperty("user.dir");
                //String outputFile = String.format("%s%sShowProposal_%s.txt", outputDir, File.separator, show.getShowProposalIdentifier().getId());

                // Garante que o diretório existe
                //Path outputPath = Paths.get(outputFile).getParent();
                //if (outputPath != null && !Files.exists(outputPath)) {
                //  Files.createDirectories(outputPath);
                //}

                //Files.write(Paths.get(outputFile), filledContent.getBytes(StandardCharsets.UTF_8));

                show.markAsSent();
                showProposalRepository.save(show);

                //ReportToPDF.generateReport(filledContent, LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".pdf", "PROPOSAL " + show.getShowProposalIdentifier().getId());

                actionHistoryService.logAction(
                        "UPDATE",
                        "SHOW PROPOSAL",
                        "Proposal " + show.getShowProposalIdentifier().getId() + " sent to the customer."
                );

                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
            NotificationService.error("Error sending proposal: " + e.getMessage());
            return false;
        }
    }


    /**
     * Creates temporary directory and grammar files required for ANTLR compilation.
     * <p>
     * This method performs the following operations:
     * <ol>
     *   <li>Creates the "testPluginGrammarFiles" directory if it doesn't exist</li>
     *   <li>Extracts the grammar content from the plugin's G4 file</li>
     *   <li>Writes the grammar content to a temporary .g4 file</li>
     *   <li>Returns the full path to the created grammar file</li>
     * </ol>
     * <p>
     * The temporary files are created in a dedicated directory to avoid conflicts
     * and enable proper resource management during the compilation process.
     *
     * @param plugin the plugin containing the G4 file with grammar specifications.
     *               Must not be null and must contain a valid G4 file with
     *               grammar name and content.
     * @return the absolute path to the created grammar file as a String
     * @throws RuntimeException     if any I/O operation fails, including:
     *                              <ul>
     *                                <li>Directory creation failures</li>
     *                                <li>File writing errors</li>
     *                                <li>Access permission issues</li>
     *                              </ul>
     * @throws NullPointerException if plugin, plugin.getG4File(), or required
     *                              G4 file properties are null
     * @implNote This method creates files in the current working directory under
     * "testPluginGrammarFiles". Consider using system temp directories
     * or configurable paths for production use.
     * @apiNote The method does not clean up previously created files. Implement
     * cleanup mechanisms if file accumulation becomes an issue.
     * @example <pre>{@code
     * Plugin plugin = new Plugin(PluginType.DRONE_LANGUAGE);
     * // Assume plugin has G4 file with grammar name "DroneLanguage"
     * DroneLanguageStrategy strategy = new DroneLanguageStrategy();
     *
     * String grammarPath = strategy.createTempDirAndFiles(plugin);
     * // Returns something like: "testPluginGrammarFiles/DroneLanguage.g4"
     * }</pre>
     * @see Plugin#getG4File()
     * @see Files#createDirectories(Path, java.nio.file.attribute.FileAttribute...)
     * @see FileWriter
     */
    private String createTempDirAndFiles(Plugin plugin) {
        try {
            Path testDir = Paths.get("testPluginGrammarFiles");
            if (!Files.exists(testDir)) {
                Files.createDirectories(testDir);
            }

            String grammarContent = plugin.getG4File().getCode();

            String fileName = plugin.getG4File().getGrammarName() + ".g4";
            Path g4Path = testDir.resolve(fileName);

            try (FileWriter writer = new FileWriter(g4Path.toFile())) {
                writer.write(grammarContent);
            }

            return g4Path.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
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

            show.waitingForSimulation();

            //show.simulateProposalApproved();
            showProposalRepository.save(show);

            //String templateContent = FileReader.readCompleteFile("./lumifusion.simulator/collision_log.log");
            //ReportToPDF.generateReport(templateContent, LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".pdf", "PROPOSAL " + show.getShowProposalIdentifier().getId());

            actionHistoryService.logAction(
                    "UPDATE",
                    "SHOW PROPOSAL",
                    "Proposal " + show.getShowProposalIdentifier().getId() + " is now waiting for simulation."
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

    /**
     * Retrieves a list of proposal summary messages for a specific customer.
     * <p>
     * This method queries the {@code showProposalRepository} for all {@link ShowProposal} entries
     * associated with the given customer ID that are waiting for an answer. It then maps each proposal's
     * summary document to a {@link ProposalSummaryDTO} and returns the resulting list.
     * </p>
     *
     * @param customerId the ID of the customer whose messages are to be retrieved
     * @return a list of {@link ProposalSummaryDTO} objects representing the customer's proposal summaries
     */
    public List<ProposalSummaryDTO> getMessagesOfCustomer(Long customerId) {
        List<ShowProposal> listAll = showProposalRepository.findByCustomerId(customerId);
        List<ProposalSummaryDTO> list = new ArrayList<>();
        for (ShowProposal showProposal : listAll) {
            if (showProposal.getSummaryDocument() != null) {
                list.add(ProposalSummaryMapper.toDTO(showProposal.getSummaryDocument(), showProposal.getShowProposalIdentifier().getId() + " " + showProposal.getShowRequest().getDescription()));
            }
        }
        Collections.reverse(list);
        return list;
    }

    /**
     * Retrieves a list of show proposals that are waiting to be simulated.
     *
     * @return a list of {@link ShowProposalDTO} objects representing proposals waiting for simulation.
     */
    public List<ShowProposalDTO> getProposalsToSimulate() {
        return ShowProposalMapper.toDTOList(showProposalRepository.findAllWaitingSimulation());
    }

    /**
     * Marks a show proposal as either approved or rejected based on simulation results.
     *
     * <p>If the proposal is approved, it is updated accordingly. If not, it is marked as rejected.
     * The update is persisted in the database and an action history record is logged.
     * Any exceptions encountered during the process are caught and printed to the standard error output.</p>
     *
     * @param sId      the ID of the show proposal to update.
     * @param approved {@code true} if the simulation is approved; {@code false} if rejected.
     */
    public void simulationApproved(Long sId, boolean approved) {
        try {
            ShowProposal showProposal = showProposalRepository.findById(sId);
            if (approved) {
                showProposal.simulateProposalApproved();
            } else if (!approved) {
                showProposal.simulateProposalRejected();
            }
            showProposalRepository.save(showProposal);
            String status = approved ? "APPROVED" : "FAILED";
            actionHistoryService.logAction(
                    "UPDATE",
                    "SHOW PROPOSAL",
                    "Proposal " + showProposal.getShowProposalIdentifier().getId() + " marked as SIMULATION " + status + "."
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
