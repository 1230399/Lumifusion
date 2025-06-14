package mappers;

import domainDTO.ShowProposalDTO;
import objects.Proposal;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ProposalMapper class responsible for mapping between ShowProposalDTO and Proposal objects.
 * This class provides utility methods to convert domain DTOs to presentation objects,
 * handling all the necessary transformations and data formatting.
 */
public class ProposalMapper {
    /**
     * Maps a ShowProposalDTO to a Proposal object.
     * Generates a unique ID for the proposal and handles optional fields like video URL and report.
     * Also formats location coordinates and extracts figure and drone model descriptions.
     *
     * @param proposal The ShowProposalDTO to be mapped
     * @return A new Proposal object with all fields populated from the DTO
     */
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
                proposal.showProposalIdentifier,
                proposal.requestDTO.description,
                proposal.latitude + ", " + proposal.longitude,
                proposal.proposalDate.toString() + " at " + proposal.startTime.toString(),
                proposal.price,
                proposal.duration,
                video,
                report,
                proposal.numberOfDrones,
                droneModelDescriptions,
                figuresDescriptions,
                proposal.proposalText
        );
    }

    /**
     * Converts a list of ShowProposalDTO objects to a list of Proposal objects.
     * Handles null input by returning an empty list.
     *
     * @param proposal List of ShowProposalDTO objects to be converted
     * @return List of Proposal objects, or empty list if input is null
     */
    public static List<Proposal> toList(List<ShowProposalDTO> proposal) {
        if (proposal == null) {
            return new ArrayList<>();
        }
        return proposal.stream()
                .map(ProposalMapper::mapProposal)
                .collect(Collectors.toList());
    }
}
