package domain.showRequest;

/**
 * Enum representing the status of a show request.
 */
public enum Status {
    /**
     * The show request has not been approved.
     */
    WITHOUT_PROPOSAL,
    /**
     * The simulation for the show request has been approved.
     */
    WITH_PROPOSAL,
}
