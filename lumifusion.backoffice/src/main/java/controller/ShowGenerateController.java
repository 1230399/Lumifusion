package controller;


import domain.showProposal.ShowProposal;
import domain.valueObjects.DSLCode;
import repository.ShowProposalRepository;
import services.ShowGenerationService;
import services.plugins.figureDSLAnalyser.PluginController;

public class ShowGenerateController {


    private final PluginController pluginController;
    private final ShowProposalRepository showProposalRepository;
    private final ShowGenerationService showGenerationService;

    public ShowGenerateController() {
        this.pluginController = new PluginController();
        this.showProposalRepository = new ShowProposalRepository();
        this.showGenerationService = new ShowGenerationService(pluginController);
    }


    /**
     * US348 - Generate show high-level description from its set of figures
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

}
