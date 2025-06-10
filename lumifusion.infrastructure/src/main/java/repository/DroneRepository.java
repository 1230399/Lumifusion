package repository;

import domain.drone.Drone;
import domain.drone.DroneStatus;
import domain.drone.SerialNumber;
import domain.droneModel.DroneModel;
import persistenceFactory.JPAUtil;
import jakarta.persistence.EntityManager;
import repository.interfaces.Repository;

import java.util.ArrayList;
import java.util.List;

/**
 * Repository for Drone entities, providing CRUD operations and queries by serial number and model.
 */
public class DroneRepository implements Repository<Drone, Long>, repository.interfaces.DroneRepository {
    private final EntityManager entityManager = JPAUtil.getEntityManager();

    /**
     * Finds a Drone by its ID.
     *
     * @param id the drone ID
     * @return the Drone or null if not found
     */
    @Override
    public Drone findById(Long id) {
        return entityManager.find(Drone.class, id);
    }

    /**
     * Finds all Drone entities.
     *
     * @return list of all drones
     */
    @Override
    public List<Drone> findAll() {
        return entityManager.createQuery("SELECT d FROM Drone d", Drone.class).getResultList();
    }

    /**
     * Saves or updates a Drone entity.
     *
     * @param entity the Drone to save
     */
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

    /**
     * Finds a Drone by its serial number.
     *
     * @param serialNumber the serial number
     * @return the Drone or null if not found
     */
    @Override
    public Drone findBySerialNumber(SerialNumber serialNumber) {
        return entityManager.createQuery("SELECT d FROM Drone d WHERE d.serialNumber = :serialNumber", Drone.class)
                .setParameter("serialNumber", serialNumber)
                .getSingleResult();
    }

    /**
     * Updates a Drone entity.
     *
     * @param drone the Drone to update
     */
    @Override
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

    /**
     * Finds all active drones for a given model.
     *
     * @param model the drone model
     * @return list of active drones for the model
     */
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

    /**
     * Checks if a Drone exists by serial number.
     *
     * @param serialNumber the serial number value object
     * @return true if exists, false otherwise
     */
    @Override
    public boolean existsBySerialNumber(SerialNumber serialNumber) {
        try {
            findBySerialNumber(serialNumber);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Finds all maintenance drones.
     *
     * @return list of maintenance drones for the model
     */
    @Override
    public List<Drone> getAllInMaintenance() {
        return entityManager.createQuery("SELECT d FROM Drone d WHERE d.droneStatus = :status", Drone.class)
                .setParameter("status", DroneStatus.MAINTENANCE)
                .getResultList();
    }
}

