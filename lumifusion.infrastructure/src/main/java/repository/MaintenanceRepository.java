package repository;

import domain.maintenance.MaintenanceType;
import jakarta.persistence.EntityManager;
import persistenceFactory.JPAUtil;
import repository.interfaces.Repository;
import utils.NotificationService;

import java.util.List;

/**
 * Repository for MaintenanceType entities, providing CRUD operations.
 */
public class MaintenanceRepository implements Repository<MaintenanceType, Long> {
    private final EntityManager entityManager = JPAUtil.getEntityManager();

    /**
     * Finds a MaintenanceType by its ID.
     *
     * @param id the MaintenanceType ID
     * @return the MaintenanceType or null if not found
     */
    @Override
    public MaintenanceType findById(Long id) {
        return entityManager.find(MaintenanceType.class, id);
    }

    /**
     * Finds all MaintenanceType entities.
     *
     * @return list of all MaintenanceTypes
     */
    @Override
    public List<MaintenanceType> findAll() {
        return entityManager.createQuery("SELECT c FROM MaintenanceType c", MaintenanceType.class)
                .getResultList();
    }

    /**
     * Saves or updates a MaintenanceType entity.
     *
     * @param entity the MaintenanceType to save
     */
    @Override
    public void save(MaintenanceType entity) {
        try {
            entityManager.getTransaction().begin();
            if (entity.getId() == null) {
                entityManager.persist(entity);
            } else {
                entityManager.merge(entity);
            }
            entityManager.getTransaction().commit();
            entityManager.clear(); // Clear the persistence context
            //System.out.println("Successfully saved/updated customer with IID: " + entity.getInternID());
        } catch (Exception e) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            //System.err.println("Error persisting customer: " + e.getMessage());
            NotificationService.error(e.getMessage());
        }
    }

}
