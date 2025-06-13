import controller.ShowProposalController;
import domainDTO.ShowProposalDTO;

import java.util.List;

public class TestProcessor {
    static String proposalsToSimulate() {
        try {
            List<ShowProposalDTO> showsTosimulate = new ShowProposalController().getProposalsToSimulate();

            if (showsTosimulate.isEmpty()) {
                return "No hay proposals to simulate";
            }

            ShowProposalDTO showProposal = showsTosimulate.get(0);
            return showProposal.showProposalIdentifier + " - " + showProposal.showProposalId;
        } catch (Exception e) {
            e.printStackTrace();
            return "Erro ao buscar propostas: " + e.getMessage();
        }
    }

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
