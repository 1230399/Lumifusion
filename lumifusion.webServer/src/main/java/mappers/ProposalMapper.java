package mappers;

import domain.showProposal.ShowProposal;
import objects.Proposal;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ProposalMapper {
    public static Proposal mapProposal(ShowProposal proposal) {
        int generatedId = (int) (System.currentTimeMillis() % Integer.MAX_VALUE);
        // Ajuste para pegar video/report se existirem, senão "".
        String video = proposal.getVideo() != null ? proposal.getVideo().getUrl() : "";
        String report = proposal.getSimulationReport() != null ? proposal.getSimulationReport().getUrl() : "";
        return new Proposal(
                generatedId,
                proposal.getShowRequest().getShowRequestIdentifier().getId().toString(),
                proposal.getShowRequest().getDescription().getText(),
                proposal.getLocation().toString(),
                proposal.getSchedule().getDate().toString(),
                proposal.getPrice(),
                proposal.getDuration().getMinutes(),
                video,
                report
        );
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
