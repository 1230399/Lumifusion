package domainDTO;

/**
 * Data Transfer Object (DTO) that represents a textual summary of a proposal associated with a show.
 */
public class ProposalSummaryDTO {
    public String text;
    public String showID;

    /**
     * Builds an instance of {@code ProposalSummaryDTO} with the given text and show ID.
     *
     * @param text   the textual summary of the proposal.
     * @param showID the identifier of the related show.
     */
    public ProposalSummaryDTO(String text, String showID) {
        this.text = text;
        this.showID = showID;
    }
}