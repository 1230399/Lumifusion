package repository;

import domain.droneLanguage.DroneLanguage;
import persistenceFactory.JPAUtil;
import jakarta.persistence.EntityManager;
import repository.interfaces.Repository;

import java.util.List;

/**
 * Repository for DroneLanguage entities, providing CRUD operations and queries by name.
 */
public class DroneLanguageRepository implements Repository<DroneLanguage, Long>, repository.interfaces.DroneLanguageRepository {
    private final EntityManager entityManager = JPAUtil.getEntityManager();

    /**
     * Finds a DroneLanguage by its ID.
     *
     * @param aLong the DroneLanguage ID
     * @return the DroneLanguage or null if not found
     */
    @Override
    public DroneLanguage findById(Long aLong) {
        return entityManager.find(DroneLanguage.class, aLong);
    }

    /**
     * Finds all DroneLanguage entities.
     *
     * @return list of all drone languages
     */
    @Override
    public List<DroneLanguage> findAll() {
        return entityManager.createQuery("from DroneLanguage", DroneLanguage.class).getResultList();
    }

    /**
     * Saves or updates a DroneLanguage entity.
     *
     * @param entity the DroneLanguage to save
     */
    @Override
    public void save(DroneLanguage entity) {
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
     * Finds a DroneLanguage by its name.
     *
     * @param languageName the language name
     * @return the DroneLanguage or null if not found
     */
    @Override
    public DroneLanguage findByName(String languageName) {
        return entityManager.createQuery("from DroneLanguage where languageName = :name", DroneLanguage.class)
                .setParameter("name", languageName)
                .getSingleResult();
    }
}
