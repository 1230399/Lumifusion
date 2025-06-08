package mappers;

import domainDTO.ShowProposalDTO;
import objects.Show;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ShowMapper class responsible for mapping between ShowProposalDTO and Show objects.
 * This class provides utility methods to convert domain DTOs to presentation objects.
 */
public class ShowMapper {
    /**
     * Maps a ShowProposalDTO to a Show object.
     * Formats the date and time according to specified patterns.
     *
     * @param proposal The ShowProposalDTO to be mapped
     * @return A new Show object with formatted date/time and location
     */
    public static Show mapShow(ShowProposalDTO proposal) {
        return new Show(proposal.proposalDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + " at " + proposal.startTime.format(DateTimeFormatter.ofPattern("HH:mm")), proposal.requestDTO.description);
    }

    /**
     * Converts a list of ShowProposalDTO objects to a list of Show objects.
     * Handles null input by returning an empty list.
     *
     * @param proposal List of ShowProposalDTO objects to be converted
     * @return List of Show objects, or empty list if input is null
     */
    public static List<Show> toList(List<ShowProposalDTO> proposal) {
        if (proposal == null) {
            return new ArrayList<>();
        }
        return proposal.stream()
                .map(ShowMapper::mapShow)
                .collect(Collectors.toList());
    }
}
