package mappers;

import domainDTO.ShowProposalDTO;
import objects.Show;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ShowMapper {
    public static Show mapShow(ShowProposalDTO proposal) {
        return new Show(proposal.proposalDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + " at " + proposal.startTime.format(DateTimeFormatter.ofPattern("HH:mm")), proposal.requestDTO.description);
    }

    public static List<Show> toList(List<ShowProposalDTO> proposal) {
        if (proposal == null) {
            return new ArrayList<>();
        }
        return proposal.stream()
                .map(ShowMapper::mapShow)
                .collect(Collectors.toList());
    }
}
