package mappers;

import domainDTO.DroneModelDTO;
import domainDTO.FigureDTO;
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

        List<String> droneModelDescriptions = proposal.droneModelDTOS.stream()
                .map(drone -> drone.modelName) // também atributo público
                .toList();


        return new Proposal(
                generatedId,
                proposal.requestDTO.showRequestIdentifier,
                proposal.requestDTO.description,
                proposal.latitude + ", " + proposal.longitude,
                proposal.proposalDate.toString() + " at " + proposal.startTime.toString(),
                proposal.price,
                proposal.duration,
                video,
                report,
                proposal.numberOfDrones,
                figuresDescriptions,
                droneModelDescriptions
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
