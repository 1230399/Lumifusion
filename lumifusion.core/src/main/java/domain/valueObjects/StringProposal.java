package domain.valueObjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Value object representing the textual content of a proposal.
 * This class encapsulates the raw proposal string used in the system,
 * typically representing a filled template.
 * <p>
 * Features:
 * - Basic content validation
 * - JPA embeddable for entity integration
 */
@Embeddable
public class StringProposal {

    @Column(name = "proposal_text", columnDefinition = "TEXT")
    private String proposal;

    /**
     * Constructs a new StringProposal value object.
     *
     * @param proposal the raw proposal content
     * @throws IllegalArgumentException if the proposal is null or empty
     */
    public StringProposal(String proposal) {
        if (proposal == null || proposal.trim().isEmpty()) {
            throw new IllegalArgumentException("Proposal content cannot be null or empty.");
        }
        this.proposal = proposal;
    }

    /**
     * Protected constructor for JPA.
     */
    protected StringProposal() {
        // For JPA only
    }

    /**
     * Returns the proposal content.
     *
     * @return the proposal text
     */
    public String getContent() {
        return proposal;
    }


    @Override
    public String toString() {
        return proposal;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof StringProposal)) return false;
        StringProposal that = (StringProposal) o;
        return Objects.equals(proposal, that.proposal);
    }

    @Override
    public int hashCode() {
        return Objects.hash(proposal);
    }
}
