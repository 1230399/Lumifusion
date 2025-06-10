package repository.interfaces;

import domain.showRequest.ShowRequest;

import java.util.List;

/**
 * Repository interface for accessing and managing {@link ShowRequest} entities.
 */
public interface ShowRequestRepository {

    /**
     * Retrieves a list of {@link ShowRequest} instances associated with a specific customer.
     *
     * @param customerId the ID of the customer whose show requests are to be retrieved
     * @return a list of {@link ShowRequest} objects linked to the specified customer
     */
    List<ShowRequest> findByCustomerId(Long customerId);

    /**
     * Retrieves the next available order number for a show request in a given year.
     * This is typically used to maintain sequential numbering within a calendar year.
     *
     * @param year the year for which the next order number is to be generated
     * @return the next order number for the specified year
     */
    int getNextOrderNumberForYear(int year);
}
