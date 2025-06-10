package repository;

import domain.droneModel.DroneType;
import persistenceFactory.JPAUtil;
import jakarta.persistence.EntityManager;
import repository.interfaces.Repository;

import java.util.List;

/**
 * Repository for DroneType entities, providing CRUD operations and queries by name.
 */
public class DroneTypeRepository implements Repository<DroneType, Long>, repository.interfaces.DroneTypeRepository {
    private final EntityManager entityManager = JPAUtil.getEntityManager();

    /**
     * Finds a DroneType by its ID.
     *
     * @param id the DroneType ID
     * @return the DroneType or null if not found
     */
    @Override
    public DroneType findById(Long id) {
        return entityManager.find(DroneType.class, id);
    }

    /**
     * Finds all DroneType entities.
     *
     * @return list of all drone types
     */
    @Override
    public List<DroneType> findAll() {
        return entityManager.createQuery("SELECT d FROM DroneType d", DroneType.class).getResultList();
    }

    /**
     * Saves or updates a DroneType entity.
     *
     * @param entity the DroneType to save
     */
    @Override
    public void save(DroneType entity) {
        try {
            entityManager.getTransaction().begin();
            entityManager.persist(entity);
            entityManager.getTransaction().commit();
        } catch (Exception e) {
            entityManager.getTransaction().rollback();
            throw e;
        }
    }

    /**
     * Finds a DroneType by its name.
     *
     * @param droneTypeName the type name
     * @return the DroneType or null if not found
     */
    @Override
    public DroneType findByName(String droneTypeName) {
        return entityManager.createQuery("SELECT d FROM DroneType d WHERE d.name = :name", DroneType.class)
                .setParameter("name", droneTypeName)
                .getSingleResult();
    }

    /**
     * Gets all drone type names.
     *
     * @return list of all drone type names
     */
    @Override
    public List<String> findAllNames() {
        return entityManager.createQuery("SELECT d.name FROM DroneType d", String.class).getResultList();
    }
}
