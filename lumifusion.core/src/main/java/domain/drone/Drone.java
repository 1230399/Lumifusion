package domain.drone;

import domain.droneModel.DroneModel;
import domain.maintenance.MaintenanceType;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Entity representing a physical drone in the inventory.
 * <p>
 * This class represents a physical drone asset within the LumiFusion system. Each drone has a unique
 * serial number, is associated with a specific drone model, and can transition through various states
 * during its lifecycle (active, broken, maintenance, or removed).
 * <p>
 * The drone entity tracks important dates such as:
 * - Acquisition date (when the drone was added to inventory)
 * - Maintenance date (when the drone was last sent for maintenance)
 * - Removal date (if/when the drone was removed from service)
 *
 * @see DroneModel Associated model containing technical specifications
 * @see DroneStatus Current operational status of the drone
 * @see MaintenanceType Type of maintenance when drone is under maintenance
 */
@Entity
public class Drone {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private SerialNumber serialNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DroneStatus droneStatus;

    @ManyToOne
    @JoinColumn(nullable = false)
    private DroneModel droneModel;

    @Column
    private RemovalReason removalReason;

    @Column
    private LocalDateTime removalDate;

    @Column
    private LocalDateTime maintenanceDate;

    @Column(nullable = false)
    private LocalDateTime acquisitionDate;

    @ManyToOne
    private MaintenanceType maintenanceType;


    /**
     * Create a new drone.
     *
     * @param serialNumber Serial number of the drone
     * @param droneModel   The model of this drone
     */
    public Drone(SerialNumber serialNumber, DroneModel droneModel) {
        if (serialNumber == null || droneModel == null) {
            throw new IllegalArgumentException("Serial number and drone model must be provided.");
        }
        this.droneStatus = DroneStatus.ACTIVE;
        this.serialNumber = serialNumber;
        this.droneModel = droneModel;
        this.acquisitionDate = LocalDateTime.now();
    }

    /**
     * Default constructor required by JPA.
     */
    public Drone() {
    }

    /**
     * Mark a drone as broken.
     */
    public void markAsBroken() {
        this.droneStatus = DroneStatus.BROKEN;
    }

    /**
     * Send drone to maintenance.
     */
    public void sendToMaintenance(MaintenanceType mnt) {
        this.droneStatus = DroneStatus.MAINTENANCE;
        this.maintenanceDate = LocalDateTime.now();
        maintenanceType = mnt;
    }

    /**
     * Restores from maintenance.
     */
    public void restoreFromMaintenance() {
        if (this.droneStatus.equals(DroneStatus.MAINTENANCE)) {
            this.droneStatus = DroneStatus.ACTIVE;
            maintenanceType = null;
        } else {
            throw new IllegalStateException("Drone is not in maintenance.");
        }
    }

    /**
     * Mark drone as active after maintenance.
     */
    public void markAsActive() {
        this.droneStatus = DroneStatus.ACTIVE;
    }

    /**
     * Remove drone from inventory.
     *
     * @param reason Reason for removal
     */
    public void removeDrone(String reason) {
        this.droneStatus = DroneStatus.REMOVED;
        this.removalReason = new RemovalReason(reason);
        this.removalDate = LocalDateTime.now();
    }

    // Getters and setters
    public Long getId() {
        return id;
    }

    public SerialNumber getSerialNumber() {
        return serialNumber;
    }

    public DroneStatus getDroneStatus() {
        return droneStatus;
    }

    public void changeDroneStatus(DroneStatus droneStatus) {
        this.droneStatus = droneStatus;
    }

    public DroneModel getDroneModel() {
        return droneModel;
    }

    public void changeDroneModel(DroneModel droneModel) {
        this.droneModel = droneModel;
    }

    public String getRemovalReason() {
        if (removalReason == null) {
            return null;
        }
        return removalReason.getRemovalValue();
    }

    public MaintenanceType getMaintenanceType() {
        return maintenanceType;
    }

    public void addRemovalReason(RemovalReason removalReason) {
        this.removalReason = removalReason;
    }

    public LocalDateTime getRemovalDate() {
        return removalDate;
    }

    public void changeRemovalDate(LocalDateTime removalDate) {
        this.removalDate = removalDate;
    }

    public LocalDateTime getMaintenanceDate() {
        return maintenanceDate;
    }


    public LocalDateTime getAcquisitionDate() {
        return acquisitionDate;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Drone drone = (Drone) o;
        return serialNumber.equals(drone.serialNumber);
    }

    @Override
    public int hashCode() {
        return serialNumber.hashCode();
    }
}