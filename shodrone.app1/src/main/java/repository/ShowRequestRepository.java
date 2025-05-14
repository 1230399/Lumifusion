package repository;

import domain.showRequest.ShowRequest;
import jakarta.persistence.EntityManager;
import repository.interfaces.Repository;
import utils.NotificationService;

import java.util.List;

/**
 * Repository for ShowRequest entities, providing CRUD operations and queries by customer.
 */
public class ShowRequestRepository implements Repository<ShowRequest, Long> {

    private final EntityManager entityManager = JPAUtil.getEntityManager();

    /**
     * Finds a ShowRequest by its ID.
     *
     * @param id the ShowRequest ID
     * @return the ShowRequest or null if not found
     */
    @Override
    public ShowRequest findById(Long id) {
        return entityManager.find(ShowRequest.class, id);
    }

    /**
     * Finds all ShowRequest entities.
     *
     * @return list of all ShowRequests
     */
    @Override
    public List<ShowRequest> findAll() {
        return entityManager.createQuery("SELECT s FROM ShowRequest s", ShowRequest.class).getResultList();
    }

    /**
     * Finds all ShowRequests for a given customer ID.
     *
     * @param customerId the customer ID
     * @return list of ShowRequests for the customer
     */
    public List<ShowRequest> findByCustomerId(Long customerId) {
        return entityManager.createQuery(
                        "SELECT sr FROM ShowRequest sr WHERE sr.customer.id = :customerId", ShowRequest.class)
                .setParameter("customerId", customerId)
                .getResultList();
    }

    /**
     * Saves or updates a ShowRequest entity.
     *
     * @param entity the ShowRequest to save
     */
    @Override
    public void save(ShowRequest entity) {
        try {
            entityManager.getTransaction().begin();
            if (entity.identity() != null && entityManager.contains(entity)) {
                entityManager.merge(entity);
            } else {
                entityManager.persist(entity);
            }
            entityManager.getTransaction().commit();
            entityManager.clear();
        } catch (Exception e) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            NotificationService.error("Error saving ShowRequest: " + e.getMessage());
        }
    }
}