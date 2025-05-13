package repository;

import domain.droneModel.DroneModel;
import jakarta.persistence.EntityManager;
import repository.interfaces.Repository;

import java.util.List;

public class DroneModelRepository implements Repository<DroneModel, Long>, repository.interfaces.DroneModelRepository {
    private final EntityManager entityManager = JPAUtil.getEntityManager();


    @Override
    public DroneModel findById(Long id) {
        return entityManager.find(DroneModel.class, id);
    }

    @Override
    public List<DroneModel> findAll() {
        return entityManager.createQuery("SELECT d FROM DroneModel d", DroneModel.class).getResultList();
    }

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

    @Override
    public boolean existsByName(String modelName) {
        return entityManager.createQuery("SELECT COUNT(d) FROM DroneModel d WHERE d.name = :modelName", Long.class)
                .setParameter("modelName", modelName)
                .getSingleResult() > 0;
    }

    @Override
    public DroneModel findByName(String testModel) {
        return entityManager.createQuery("SELECT d FROM DroneModel d WHERE d.name = :modelName", DroneModel.class)
                .setParameter("modelName", testModel)
                .getSingleResult();
    }
}
