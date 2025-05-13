package repository;

import domain.drone.Drone;
import domain.drone.DroneStatus;
import domain.drone.SerialNumber;
import domain.droneModel.DroneModel;
import jakarta.persistence.EntityManager;
import repository.interfaces.Repository;

import java.util.ArrayList;
import java.util.List;


public class DroneRepository implements Repository<Drone, Long>, repository.interfaces.DroneRepository {
    private final EntityManager entityManager = JPAUtil.getEntityManager();

    @Override
    public Drone findById(Long id) {
        return entityManager.find(Drone.class, id);
    }

    @Override
    public List<Drone> findAll() {
        return entityManager.createQuery("SELECT d FROM Drone d", Drone.class).getResultList();
    }

    @Override
    public void save(Drone entity) {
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
    public Drone findBySerialNumber(SerialNumber serialNumber) {
        return entityManager.createQuery("SELECT d FROM Drone d WHERE d.serialNumber = :serialNumber", Drone.class)
                .setParameter("serialNumber", serialNumber)
                .getSingleResult();
    }

    public void update(Drone drone) {
        try {
            entityManager.getTransaction().begin();
            entityManager.merge(drone);
            entityManager.getTransaction().commit();
        } catch (Exception e) {
            entityManager.getTransaction().rollback();
            throw e;
        }
    }

    @Override
    public List<Drone> findActiveByModel(DroneModel model) {
        List<Drone> drones = new ArrayList<>();

        for (Drone drone : findAll()) {
            if (drone.getDroneModel().equals(model) && drone.getDroneStatus().equals(DroneStatus.ACTIVE)) {
                drones.add(drone);
            }
        }
        return drones;
    }

    @Override
    public boolean existsBySerialNumber(String serialNumber) {
        try {
            findBySerialNumber(new SerialNumber(serialNumber));
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}

