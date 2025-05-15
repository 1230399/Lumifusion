package repository;

import domain.showRequest.ShowRequest;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import repository.interfaces.Repository;
import utils.NotificationService;

import java.util.List;

/**
 * Repository for ShowRequest entities, providing CRUD operations and queries by customer.
 */
public class ShowRequestRepository implements Repository<ShowRequest, Long> {

    private final EntityManager entityManager = JPAUtil.getEntityManager();

    @Override
    public ShowRequest findById(Long id) {
        try {
            return entityManager.find(ShowRequest.class, id);
        } catch (Exception e) {
            NotificationService.error("Error finding ShowRequest by id: " + e.getMessage());
            return null;
        }
    }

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
     * Finds all ShowRequests for a given customer ID.
     *
     * @param customerId the customer ID
     * @return list of ShowRequests for the customer
     */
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