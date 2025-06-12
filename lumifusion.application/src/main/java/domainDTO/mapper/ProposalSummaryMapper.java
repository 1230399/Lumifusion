package domainDTO.mapper;

import domain.valueObjects.StringProposal;
import domainDTO.ProposalSummaryDTO;

import java.util.ArrayList;
import java.util.List;

public abstract class ProposalSummaryMapper {

    /**
     * Converts a {@link StringProposal} domain object to a {@link ProposalSummaryDTO}.
     *
     * @param domain the {@link StringProposal} domain object to convert
     * @return the corresponding {@link ProposalSummaryDTO}, or {@code null} if the input is {@code null}
     */
    public static ProposalSummaryDTO toDTO(StringProposal domain, String id) {
        if (domain == null) {
            return null;
        }

        return new ProposalSummaryDTO(
                domain.getContent(), id
        );
    }
}
