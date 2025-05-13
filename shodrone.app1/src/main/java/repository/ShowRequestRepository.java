package repository;

import domain.showRequest.ShowRequest;
import jakarta.persistence.EntityManager;
import repository.interfaces.Repository;
import utils.NotificationService;

import java.util.List;

public class ShowRequestRepository implements Repository<ShowRequest, Long> {

    private final EntityManager entityManager = JPAUtil.getEntityManager();

    @Override
    public ShowRequest findById(Long id) {
        return entityManager.find(ShowRequest.class, id);
    }

    @Override
    public List<ShowRequest> findAll() {
        return entityManager.createQuery("SELECT s FROM ShowRequest s", ShowRequest.class).getResultList();
    }

    public List<ShowRequest> findByCustomerId(Long customerId) {
        return entityManager.createQuery(
                        "SELECT sr FROM ShowRequest sr WHERE sr.customer.id = :customerId", ShowRequest.class)
                .setParameter("customerId", customerId)
                .getResultList();
    }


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
