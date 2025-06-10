package repository.interfaces;


import domain.showProposal.ShowProposal;

import java.util.List;

/**
 * Repository interface for accessing and managing {@link ShowProposal} entities.
 */
public interface ShowProposalRepository {

    /**
     * Retrieves a list of {@link ShowProposal} instances associated with a specific customer.
     *
     * @param customerId the ID of the customer whose show requests are to be retrieved
     * @return a list of {@link ShowProposal} objects linked to the specified customer
     */
    List<ShowProposal> findByCustomerId(Long customerId);

    /**
     * Retrieves a list of {@link ShowProposal} instances associated with a specific customer and waiting for approval.
     *
     * @param customerId the ID of the customer whose show requests are to be retrieved
     * @return a list of {@link ShowProposal} objects linked to the specified customer
     */
    List<ShowProposal> findByCustomerIdAndWaitingForAnswer(Long customerId);

    /**
     * Retrieves a list of {@link ShowProposal} instances associated with a specific customer and fully approved.
     *
     * @param customerId the ID of the customer whose show requests are to be retrieved
     * @return a list of {@link ShowProposal} objects linked to the specified customer
     */
    List<ShowProposal> findByCustomerIdInProduction(Long customerId);

}
