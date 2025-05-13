package repository;

import domain.droneModel.DroneType;
import jakarta.persistence.EntityManager;
import repository.interfaces.Repository;

import java.util.List;

public class DroneTypeRepository implements Repository<DroneType, Long>, repository.interfaces.DroneTypeRepository {
    private final EntityManager entityManager = JPAUtil.getEntityManager();


    @Override
    public DroneType findById(Long id) {
        return entityManager.find(DroneType.class, id);
    }

    @Override
    public List<DroneType> findAll() {
        return entityManager.createQuery("SELECT d FROM DroneType d", DroneType.class).getResultList();
    }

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

    @Override
    public DroneType findByName(String droneTypeName) {
        return entityManager.createQuery("SELECT d FROM DroneType d WHERE d.name = :name", DroneType.class)
                .setParameter("name", droneTypeName)
                .getSingleResult();
    }

    @Override
    public List<String> findAllNames() {
        return entityManager.createQuery("SELECT d.name FROM DroneType d", String.class).getResultList();
    }
}
