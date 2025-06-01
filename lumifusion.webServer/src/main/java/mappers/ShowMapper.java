package mappers;

import domainDTO.ShowProposalDTO;
import objects.Show;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ShowMapper {
    public static Show mapShow(ShowProposalDTO proposal) {
        return new Show(proposal.proposalDate.toString() + " at " + proposal.startTime.toString(), proposal.requestDTO.description);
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
