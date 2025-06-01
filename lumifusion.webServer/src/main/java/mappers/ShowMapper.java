package mappers;

import domain.showProposal.ShowProposal;
import objects.Show;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ShowMapper {
    public static Show mapShow(ShowProposal proposal) {
        return new Show(proposal.getSchedule().getDate().toString(), proposal.getShowRequest().getDescription().getText());
    }

    public static List<Show> toList(List<ShowProposal> proposal) {
        if (proposal == null) {
            return new ArrayList<>();
        }
        return proposal.stream()
                .map(ShowMapper::mapShow)
                .collect(Collectors.toList());
    }
}
