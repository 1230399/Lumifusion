package repository;

import domain.showProposal.ProposalStatus;
import domain.showProposal.ShowProposal;
import domain.users.Role;
import domain.users.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import persistenceFactory.JPAUtil;
import repository.interfaces.Repository;
import utils.NotificationService;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository for managing Show Proposal persistence using JPA.
 * Provides CRUD operations and custom queries.
 */
public class ShowProposalRepository implements Repository<ShowProposal, Long>, repository.interfaces.ShowProposalRepository {

    private final EntityManager entityManager = JPAUtil.getEntityManager();

    /**
     * Finds a ShowProposal by its ID.
     *
     * @param id the ID of the ShowProposal
     * @return the ShowProposal if found, null otherwise
     */
    @Override
    public ShowProposal findById(Long id) {
        return entityManager.find(ShowProposal.class, id);
    }

    /**
     * Retrieves all ShowProposals from the database.
     *
     * @return list of all ShowProposals
     */
    @Override
    public List<ShowProposal> findAll() {
        String jpql = "SELECT sp FROM ShowProposal sp";
        return entityManager.createQuery(jpql, ShowProposal.class).getResultList();
    }

    /**
     * Saves or updates a ShowProposal in the database.
     *
     * @param proposal the ShowProposal to save
     * @throws RuntimeException if there is an error during persistence
     */
    @Override
    public void save(ShowProposal proposal) {
        try {
            entityManager.getTransaction().begin();
            if (proposal.getId() == null) {
                entityManager.persist(proposal);
            } else {
                entityManager.merge(proposal);
            }
            entityManager.getTransaction().commit();
            entityManager.clear(); // Clear the persistence context
        } catch (Exception e) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            NotificationService.error(e.getMessage());
        }
    }

    /**
     * Finds all ShowProposals associated with a specific customer.
     *
     * @param customerId the ID of the customer
     * @return list of ShowProposals for the customer
     */
    @Override
    public List<ShowProposal> findByCustomerId(Long customerId) {
        String jpql = "SELECT sp FROM ShowProposal sp WHERE sp.showRequest.customer.id = :customerId";
        return entityManager.createQuery(jpql, ShowProposal.class)
                .setParameter("customerId", customerId)
                .getResultList();
    }

    /**
     * Retrieves a list of {@link ShowProposal} entities associated with a specific customer
     * that are currently waiting for an answer (i.e., have the status {@code ProposalStatus.SENT}).
     *
     * @param customerId the unique identifier of the customer whose show proposals are to be retrieved
     * @return a list of {@link ShowProposal} entities for the given customer that are waiting for an answer
     */
    @Override
    public List<ShowProposal> findByCustomerIdAndWaitingForAnswer(Long customerId) {
        String jpql = "SELECT sp FROM ShowProposal sp " +
                "WHERE sp.showRequest.customer.id = :customerId " +
                "AND sp.status = :status";

        return entityManager.createQuery(jpql, ShowProposal.class)
                .setParameter("customerId", customerId)
                .setParameter("status", ProposalStatus.SENT)
                .getResultList();
    }

    /**
     * Retrieves a list of {@link ShowProposal} entities that are in production (i.e., have the status {@code APPROVED})
     * for a specific customer.
     *
     * @param customerId the unique identifier of the customer whose show proposals are to be retrieved
     * @return a list of {@link ShowProposal} objects associated with the given customer and in production status
     */
    @Override
    public List<ShowProposal> findByCustomerIdInProduction(Long customerId) {
        String jpql = "SELECT sp FROM ShowProposal sp " +
                "WHERE sp.showRequest.customer.id = :customerId " +
                "AND sp.status = :status";

        return entityManager.createQuery(jpql, ShowProposal.class)
                .setParameter("customerId", customerId)
                .setParameter("status", ProposalStatus.APPROVED)
                .getResultList();
    }


    /**
     * Retrieves all ShowProposals with APPROVED status.
     *
     * @return list of approved ShowProposals
     */
    @Override
    public List<ShowProposal> findAllApproved() {
        String jpql = "SELECT sp FROM ShowProposal sp WHERE sp.status = :status";
        return entityManager.createQuery(jpql, ShowProposal.class)
                .setParameter("status", ProposalStatus.APPROVED)
                .getResultList();
    }

    /**
     * Retrieves ShowProposals with APPROVED status for a specific date range.
     *
     * @param startDate the start date of the range
     * @param endDate   the end date of the range
     * @return list of approved ShowProposals within the date range
     */
    @Override
    public List<ShowProposal> findApprovedByDateRange(LocalDate startDate, LocalDate endDate) {
        String jpql = "SELECT sp FROM ShowProposal sp " +
                "WHERE sp.status = :status " +
                "AND sp.schedule.date >= :startDate " +
                "AND sp.schedule.date <= :endDate";

        return entityManager.createQuery(jpql, ShowProposal.class)
                .setParameter("status", ProposalStatus.APPROVED)
                .setParameter("startDate", startDate)
                .setParameter("endDate", endDate)
                .getResultList();
    }

    /**
     * Retrieves ShowProposals with APPROVED status for a specific month and year.
     *
     * @param year  the year
     * @param month the month (1-12)
     * @return list of approved ShowProposals for the specified month
     */
    @Override
    public List<ShowProposal> findApprovedByMonth(int year, int month) {
        String jpql = "SELECT sp FROM ShowProposal sp " +
                "WHERE sp.status = :status " +
                "AND FUNCTION('YEAR', sp.schedule.date) = :year " +
                "AND FUNCTION('MONTH', sp.schedule.date) = :month";

        return entityManager.createQuery(jpql, ShowProposal.class)
                .setParameter("status", ProposalStatus.APPROVED)
                .setParameter("year", year)
                .setParameter("month", month)
                .getResultList();
    }

    /**
     * Retrieves the next available order number for show proposals scheduled in the specified year.
     * <p>
     * This method counts the number of {@code ShowProposal} entities with a schedule date in the given year,
     * and returns the next order number by incrementing the count by one.
     * </p>
     * If an error occurs during the query, an error notification is sent and {@code 1} is returned as a fallback.
     *
     * @param year the year for which to determine the next order number
     * @return the next order number for the specified year, or {@code 1} if an error occurs
     */
    @Override
    public int getNextOrderNumberForYear(int year) {
        try {
            TypedQuery<Long> query = entityManager.createQuery(
                    "SELECT COUNT(sp) FROM ShowProposal sp WHERE FUNCTION('YEAR', sp.schedule.date) = :year", Long.class);
            query.setParameter("year", year);
            Long count = query.getSingleResult();
            return count.intValue() + 1;
        } catch (Exception e) {
            NotificationService.error("Error counting proposals: " + e.getMessage());
            return 1;
        }
    }

    /**
     * Retrieves all approved {@link ShowProposal} instances associated with the given user ID.
     * <p>
     * - If the user has the {@link Role#ADMIN} role, all approved proposals are returned.<br>
     * - If the user is not an admin, only the proposals related to that user's customer ID are returned.<br>
     * - If the user is not found, an error notification is triggered and {@code null} is returned.<br>
     * - In case of any unexpected exception, an error notification is shown and {@code null} is returned.
     * </p>
     *
     * @param currentUserId the ID of the user whose proposals should be retrieved.
     * @return a list of approved {@link ShowProposal} entities, or {@code null} if an error occurs or the user is not found.
     */
    @Override
    public List<ShowProposal> findApprovedByUserId(Long currentUserId) {
        UserRepository userRepository = new UserRepository();
        try {
            User user = userRepository.findById(currentUserId);
            if (user == null) {
                NotificationService.error("User not found!");
                return null;
            }
            if (user.hasRole(Role.ADMIN)) {
                return findAllApproved();
            }
            String jpql = "SELECT sp FROM ShowProposal sp " +
                    "WHERE sp.status = :status " +
                    "AND sp.showRequest.customer.id = :customerId";
            return entityManager.createQuery(jpql, ShowProposal.class)
                    .setParameter("status", ProposalStatus.APPROVED)
                    .setParameter("customerId", user.getId())
                    .getResultList();

        } catch (Exception e) {
            NotificationService.error("Error Finding Proposals: " + e.getMessage());
            return null;
        }
    }

    /**
     * Retrieves all {@link ShowProposal} entities that are waiting for simulation.
     *
     * @return a list of {@link ShowProposal} instances with status {@code WAITING_SIMULATION}.
     */
    @Override
    public List<ShowProposal> findAllWaitingSimulation() {
        String jpql = "SELECT sp FROM ShowProposal sp WHERE sp.status = :status";
        return entityManager.createQuery(jpql, ShowProposal.class)
                .setParameter("status", ProposalStatus.WAITING_SIMULATION)
                .getResultList();
    }
}