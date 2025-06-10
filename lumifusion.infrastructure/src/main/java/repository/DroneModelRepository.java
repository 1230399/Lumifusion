package repository;

import domain.droneModel.DroneModel;
import jakarta.persistence.EntityManager;
import persistenceFactory.JPAUtil;
import repository.interfaces.Repository;

import java.util.List;

/**
 * Repository for DroneModel entities, providing CRUD operations and queries by name.
 */
public class DroneModelRepository implements Repository<DroneModel, Long>, repository.interfaces.DroneModelRepository {
    private final EntityManager entityManager = JPAUtil.getEntityManager();

    /**
     * Finds a DroneModel by its ID.
     *
     * @param id the DroneModel ID
     * @return the DroneModel or null if not found
     */
    @Override
    public DroneModel findById(Long id) {
        return entityManager.find(DroneModel.class, id);
    }

    /**
     * Finds all DroneModel entities.
     *
     * @return list of all drone models
     */
    @Override
    public List<DroneModel> findAll() {
        return entityManager.createQuery("SELECT d FROM DroneModel d", DroneModel.class).getResultList();
    }

    /**
     * Saves or updates a DroneModel entity.
     *
     * @param entity the DroneModel to save
     */
    @Override
    public void save(DroneModel entity) {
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
     * Checks if a DroneModel exists by name.
     *
     * @param modelName the model name
     * @return true if exists, false otherwise
     */
    @Override
    public boolean existsByName(String modelName) {
        return entityManager.createQuery("SELECT COUNT(d) FROM DroneModel d WHERE d.name.name = :modelName", Long.class)
                .setParameter("modelName", modelName)
                .getSingleResult() > 0;
    }

    /**
     * Finds a DroneModel by its name.
     *
     * @param testModel the model name
     * @return the DroneModel or null if not found
     */
    @Override
    public DroneModel findByName(String testModel) {
        return entityManager.createQuery("SELECT d FROM DroneModel d WHERE d.name = :modelName", DroneModel.class)
                .setParameter("modelName", testModel)
                .getSingleResult();
    }
}
