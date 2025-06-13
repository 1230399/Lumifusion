package domain.showProposal;

public enum ProposalStatus {
    /**
     * The show proposal has not been approved.
     */
    NOT_APPROVED,
    /**
     * The simulation for the show proposal has been approved.
     */
    SIMULATION_APPROVED,
    /**
     * The simulation for the show proposal has failed.
     */
    SIMULATION_FAILED,
    /**
     * The show proposal is waiting for simulation.
     */
    WAITING_SIMULATION,
    /**
     * The show proposal has not yet been simulated.
     */
    NOT_SIMULATED,
    /**
     * The show proposal has been approved.
     */
    APPROVED,
    /**
     * The show proposal has been sent to the customer.
     */
    SENT,
    /**
     * The show proposal has been customer approved.
     */
    CUSTOMER_APPROVED,
}
