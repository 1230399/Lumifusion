package domain.showRequest;

/**
 * Enum representing the status of a show request.
 */
public enum Status {
    /**
     * The show request has not been approved.
     */
    NOT_APPROVED,
    /**
     * The simulation for the show request has been approved.
     */
    SIMULATION_APPROVED,
    /**
     * The simulation for the show request has failed.
     */
    SIMULATION_FAILED,
    /**
     * The show request has not yet been simulated.
     */
    NOT_SIMULATED,
    /**
     * The show request has been approved.
     */
    APPROVED,
}
