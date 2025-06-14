import controller.ShowProposalController;
import domainDTO.ShowProposalDTO;

import java.util.List;

/**
 * Utility class for processing simulation proposals.
 * <p>
 * Provides static methods for retrieving proposals that are waiting for simulation and for updating
 * the result of a simulation.
 */
public class TestProcessor {
    /**
     * Retrieves the next proposal waiting to be simulated.
     *
     * @return String with the proposal identifier and ID, or a message if no proposals are available,
     *         or an error message if an exception occurs.
     */
    static String proposalsToSimulate() {
        try {
            List<ShowProposalDTO> showsTosimulate = new ShowProposalController().getProposalsToSimulate();

            if (showsTosimulate.isEmpty()) {
                return "No proposals to simulate";
            }

            ShowProposalDTO showProposal = showsTosimulate.get(0);
            return showProposal.showProposalIdentifier + " - " + showProposal.showProposalId;
        } catch (Exception e) {
            e.printStackTrace();
            return "Error fetching proposals: " + e.getMessage();
        }
    }

    /**
     * Sets the result of a simulation for a given proposal.
     *
     * @param showProposalId the ID of the proposal as a String
     * @param result         the result of the simulation (true if approved, false otherwise)
     */
    static void setResult(String showProposalId, boolean result) {
        try {
            Long id = Long.parseLong(showProposalId);
            ShowProposalController showProposalController = new ShowProposalController();
            showProposalController.simulationApproved(id, result);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}