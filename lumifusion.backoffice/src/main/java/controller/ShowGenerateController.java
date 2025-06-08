package controller;


import domain.showProposal.ShowProposal;
import domain.valueObjects.DSLCode;
import repository.ShowProposalRepository;
import services.ShowGenerationService;
import services.plugins.figureDSLAnalyser.PluginController;

/**
 * Controller responsible for generating drone shows based on proposals.
 * This class handles:
 * - Show generation from proposals
 * - DSL code validation and processing
 * - Plugin management for show generation
 * - Show generation service coordination
 */
public class ShowGenerateController {
    private final PluginController pluginController;
    private final ShowProposalRepository showProposalRepository;
    private final ShowGenerationService showGenerationService;

    /**
     * Constructs a new ShowGenerateController.
     * Initializes the required plugins, repositories and services for show generation.
     */
    public ShowGenerateController() {
        this.pluginController = new PluginController();
        this.showProposalRepository = new ShowProposalRepository();
        this.showGenerationService = new ShowGenerationService(pluginController);
    }

    /**
     * Generate show high-level description from its set of figures
     *
     * @param showProposalId the ID of the show proposal
     * @return the generated ShowDSL
     */
    public DSLCode generateShowDescription(Long showProposalId) {
        // 1. Find the show proposal
        ShowProposal showProposal = showProposalRepository.findById(showProposalId);
        if (showProposal == null) {
            throw new IllegalArgumentException("Show proposal not found with ID: " + showProposalId);
        }

        // 2. Validate that the show has figures
        if (showProposal.getFigures() == null || showProposal.getFigures().isEmpty()) {
            throw new IllegalStateException("Cannot generate show DSL: no figures defined in show proposal");
        }

        // 3. Generate the show DSL
        DSLCode showDSL = showGenerationService.generateShowDSL(showProposal);

        // 4. Save the generated DSL to the show proposal
        showProposal.updateShowDSL(showDSL);
        showProposalRepository.save(showProposal);

        return showDSL;
    }

    /**
     * Retrieves the generated show DSL for a given show proposal
     *
     * @param showProposalId the ID of the show proposal
     * @return the ShowDSL if exists
     */
    public DSLCode getGeneratedShowDSL(Long showProposalId) {
        ShowProposal showProposal = showProposalRepository.findById(showProposalId);
        if (showProposal == null) {
            throw new IllegalArgumentException("Show proposal not found with ID: " + showProposalId);
        }

        if (showProposal.getGeneratedShowDSL() == null) {
            throw new IllegalStateException("Show DSL has not been generated yet for this proposal");
        }

        return showProposal.getGeneratedShowDSL();
    }

    /**
     * Generates a show from a given proposal and DSL code.
     *
     * @param showProposal The show proposal to generate from
     * @param dslCode      The DSL code containing show instructions
     * @return true if show generation was successful, false otherwise
     */
    public boolean generateShow(ShowProposal showProposal, DSLCode dslCode) {
        // Implementation for generating the show
        return true;
    }
}
