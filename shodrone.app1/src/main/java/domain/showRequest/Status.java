package domain.showRequest;

/**
 * Enum representing the status of a show request.
 */
public enum Status {
    /**
     * Show request is not approved.
     */
    NOT_APPROVED,
    /**
     * Simulation was approved.
     */
    SIMULATION_APPROVED,
    /**
     * Simulation failed.
     */
    SIMULATION_FAILED,
    /**
     * Not yet simulated.
     */
    NOT_SIMULATED,
    /**
     * Show request is approved.
     */
    APPROVED,
}
