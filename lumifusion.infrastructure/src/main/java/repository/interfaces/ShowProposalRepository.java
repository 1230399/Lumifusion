package repository.interfaces;


import domain.showProposal.ShowProposal;

import java.time.LocalDate;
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

    /**
     * Retrieves all {@link ShowProposal} instances that have been approved.
     *
     * @return a list of approved {@link ShowProposal} objects
     */
    List<ShowProposal> findAllApproved();

    /**
     * Retrieves all approved {@link ShowProposal} instances within a given date range.
     *
     * @param startDate the start date (inclusive)
     * @param endDate   the end date (inclusive)
     * @return a list of approved {@link ShowProposal} objects within the specified date range
     */
    List<ShowProposal> findApprovedByDateRange(LocalDate startDate, LocalDate endDate);

    /**
     * Retrieves all approved {@link ShowProposal} instances within a specific month and year.
     *
     * @param year  the year to filter by
     * @param month the month to filter by (1–12)
     * @return a list of approved {@link ShowProposal} objects for the given month and year
     */
    List<ShowProposal> findApprovedByMonth(int year, int month);

    /**
     * Returns the next available order number for proposals in the specified year.
     *
     * @param year the year for which the next order number is needed
     * @return the next sequential order number for the year
     */
    int getNextOrderNumberForYear(int year);

    /**
     * Retrieves all approved {@link ShowProposal} instances submitted by a specific user.
     *
     * @param currentUserId the ID of the user
     * @return a list of approved {@link ShowProposal} objects linked to the given user
     */
    List<ShowProposal> findApprovedByUserId(Long currentUserId);

    /**
     * Retrieves all {@link ShowProposal} entities that are currently waiting for simulation.
     *
     * @return a list of {@link ShowProposal} instances with status {@code WAITING_SIMULATION}.
     */
    List<ShowProposal> findAllWaitingSimulation();
}
