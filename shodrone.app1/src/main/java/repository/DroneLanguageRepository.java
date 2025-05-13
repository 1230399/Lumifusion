package repository;

import domain.droneLanguage.DroneLanguage;
import jakarta.persistence.EntityManager;
import repository.interfaces.Repository;

import java.util.List;

public class DroneLanguageRepository implements Repository<DroneLanguage, Long> {
    private final EntityManager entityManager = JPAUtil.getEntityManager();

    @Override
    public DroneLanguage findById(Long aLong) {
        return entityManager.find(DroneLanguage.class, aLong);
    }

    @Override
    public List<DroneLanguage> findAll() {
        return entityManager.createQuery("from DroneLanguage", DroneLanguage.class).getResultList();
    }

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

    public DroneLanguage findByName(String languageName) {
        return entityManager.createQuery("from DroneLanguage where languageName = :name", DroneLanguage.class)
                .setParameter("name", languageName)
                .getSingleResult();
    }
}
