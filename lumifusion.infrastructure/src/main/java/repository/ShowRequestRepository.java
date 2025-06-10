package repository;

import domain.showRequest.ShowRequest;
import persistenceFactory.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import repository.interfaces.Repository;
import utils.NotificationService;

import java.util.List;

/**
 * Repository for managing ShowRequest persistence using JPA.
 * Provides CRUD operations and custom queries.
 */
public class ShowRequestRepository implements Repository<ShowRequest, Long>, repository.interfaces.ShowRequestRepository {

    private final EntityManager entityManager = JPAUtil.getEntityManager();

    /**
     * Retrieves a {@link ShowRequest} entity by its unique identifier.
     *
     * @param id the unique identifier of the {@link ShowRequest} to retrieve
     * @return the {@link ShowRequest} entity if found, or {@code null} if not found or an error occurs
     */
    @Override
    public ShowRequest findById(Long id) {
        try {
            return entityManager.find(ShowRequest.class, id);
        } catch (Exception e) {
            NotificationService.error("Error finding ShowRequest by id: " + e.getMessage());
            return null;
        }
    }

    /**
     * Retrieves all {@link ShowRequest} entities from the database.
     *
     * @return a list of all {@link ShowRequest} instances; returns an empty list if an error occurs.
     */
    @Override
    public List<ShowRequest> findAll() {
        try {
            TypedQuery<ShowRequest> query = entityManager.createQuery(
                    "SELECT s FROM ShowRequest s", ShowRequest.class);
            return query.getResultList();
        } catch (Exception e) {
            NotificationService.error("Error finding all ShowRequests: " + e.getMessage());
            return List.of();
        }
    }

    /**
     * Finds all ShowRequests belonging to a specific customer.
     *
     * @param customerId the ID of the customer
     * @return list of ShowRequests for the customer
     */
    @Override
    public List<ShowRequest> findByCustomerId(Long customerId) {
        try {
            TypedQuery<ShowRequest> query = entityManager.createQuery(
                    "SELECT sr FROM ShowRequest sr WHERE sr.customer.id = :customerId", ShowRequest.class);
            query.setParameter("customerId", customerId);
            return query.getResultList();
        } catch (Exception e) {
            NotificationService.error("Error finding ShowRequests by customerId: " + e.getMessage());
            return List.of();
        }
    }


    /**
     * Gets the next order number for a show request in the given year.
     *
     * @param year the year
     * @return the next order number (count + 1)
     */
    @Override
    public int getNextOrderNumberForYear(int year) {
        try {
            TypedQuery<Long> query = entityManager.createQuery(
                    "SELECT COUNT(sr) FROM ShowRequest sr WHERE FUNCTION('YEAR', sr.schedule.date) = :year", Long.class);
            query.setParameter("year", year);
            Long count = query.getSingleResult();
            return count.intValue() + 1;
        } catch (Exception e) {
            NotificationService.error("Erro ao contar ShowRequests do ano: " + e.getMessage());
            return 1;
        }
    }

    /**
     * Saves a {@link ShowRequest} entity to the database.
     * <p>
     * If the entity's ID is {@code null}, it will be persisted as a new record.
     * Otherwise, the existing entity will be merged (updated).
     * The operation is performed within a transaction.
     * </p>
     * <p>
     * If an exception occurs during the transaction, the transaction is rolled back,
     * and an error notification is shown via {@link NotificationService}.
     * </p>
     *
     * @param entity the {@link ShowRequest} entity to save
     */
    @Override
    public void save(ShowRequest entity) {
        try {
            entityManager.getTransaction().begin();
            if (entity.getId() == null) {
                entityManager.persist(entity);
            } else {
                entityManager.merge(entity);
            }
            entityManager.getTransaction().commit();
        } catch (Exception e) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            NotificationService.error("Error saving ShowRequest: " + e.getMessage());
        } finally {
            entityManager.clear();
        }
    }
}