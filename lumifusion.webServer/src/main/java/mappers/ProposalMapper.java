package mappers;

import domainDTO.ShowProposalDTO;
import objects.Proposal;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ProposalMapper {
    public static Proposal mapProposal(ShowProposalDTO proposal) {
        int generatedId = (int) (System.currentTimeMillis() % Integer.MAX_VALUE);
        String video = proposal.videoUrl != null ? proposal.videoUrl : "";
        String report = proposal.reportId != null ? proposal.reportId : "";
        List<String> figuresDescriptions = proposal.figures.stream()
                .map(figure -> figure.description) // atributo público
                .toList();

        List<String> droneModelDescriptions = proposal.modelQuantities.entrySet().stream()
                .map(entry -> entry.getKey().modelName)
                .toList();

        return new Proposal(
                generatedId,
                proposal.showProposalId,
                proposal.requestDTO.showRequestIdentifier,
                proposal.requestDTO.description,
                proposal.latitude + ", " + proposal.longitude,
                proposal.proposalDate.toString() + " at " + proposal.startTime.toString(),
                proposal.price,
                proposal.duration,
                video,
                report,
                proposal.numberOfDrones,
                droneModelDescriptions,
                figuresDescriptions
        );
    }

    public static List<Proposal> toList(List<ShowProposalDTO> proposal) {
        if (proposal == null) {
            return new ArrayList<>();
        }
        return proposal.stream()
                .map(ProposalMapper::mapProposal)
                .collect(Collectors.toList());
    }
}
