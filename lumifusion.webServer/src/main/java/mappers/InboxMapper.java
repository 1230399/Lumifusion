package mappers;

import domainDTO.ProposalSummaryDTO;
import domainDTO.ShowProposalDTO;
import objects.InboxMessage;
import objects.Proposal;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * {@code InboxMapper} is a utility class responsible for mapping domain-level DTOs,
 * specifically {@link ProposalSummaryDTO} objects, to presentation-level {@link InboxMessage} objects.
 * <p>
 * It provides methods for converting individual DTOs and collections into corresponding UI-facing models,
 * simplifying how proposal data is displayed in the inbox or messaging interfaces.
 */
public class InboxMapper {

    /**
     * Maps a {@link ProposalSummaryDTO} to an {@link InboxMessage}.
     * <p>
     * Constructs the message by prefixing the proposal's {@code showID} with a label and
     * using the proposal's text as the message body.
     *
     * @param proposal the {@link ProposalSummaryDTO} to be mapped
     * @return a new {@link InboxMessage} object representing the proposal, or {@code null} if input is {@code null}
     */
    public static InboxMessage mapProposal(ProposalSummaryDTO proposal) {
        if (proposal == null) {
            return null;
        }

        return new InboxMessage(proposal.showID + " | Sent to you", proposal.text);
    }

    /**
     * Converts a list of {@link ProposalSummaryDTO} objects to a list of {@link InboxMessage} objects.
     * <p>
     * If the input list is {@code null}, an empty list is returned.
     *
     * @param proposal the list of {@link ProposalSummaryDTO} objects to convert
     * @return a list of {@link InboxMessage} objects, or an empty list if input is {@code null}
     */
    public static List<InboxMessage> toList(List<ProposalSummaryDTO> proposal) {
        if (proposal == null) {
            return new ArrayList<>();
        }
        return proposal.stream()
                .map(InboxMapper::mapProposal)
                .collect(Collectors.toList());
    }
}
