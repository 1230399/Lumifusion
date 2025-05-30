package mappers;

import domain.showProposal.ShowProposal;
import objects.Proposal;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ProposalMapper {
    public static Proposal mapProposal(ShowProposal proposal) {
        int generatedId = (int) (System.currentTimeMillis() % Integer.MAX_VALUE);
        return new Proposal(generatedId, proposal.getShowRequest().getShowRequestIdentifier().getId().toString(), proposal.getShowRequest().getDescription().getText(), proposal.getLocation().toString(), proposal.getSchedule().getDate().toString(), proposal.getPrice(), proposal.getDuration().getMinutes());
    }

    public static List<Proposal> toList(List<ShowProposal> proposal) {
        if (proposal == null) {
            return new ArrayList<>();
        }

        return proposal.stream()
                .map(ProposalMapper::mapProposal)
                .collect(Collectors.toList());
    }
}
