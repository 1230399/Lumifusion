package domain.drone;

import domain.droneModel.DroneModel;
import jakarta.persistence.*;
import utils.NotificationService;

import java.time.LocalDateTime;

/**
 * Entity representing a physical drone in the inventory.
 */
@Entity
public class Drone {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Embedded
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

    /**
     * Default constructor required by JPA.
     */
    public Drone() {
        this.droneStatus = DroneStatus.ACTIVE;
        this.acquisitionDate = LocalDateTime.now();
    }

    /**
     * Create a new drone.
     *
     * @param serialNumber Serial number of the drone
     * @param droneModel   The model of this drone
     */
    public Drone(SerialNumber serialNumber, DroneModel droneModel) {
        try {
            if (serialNumber == null || droneModel == null) {
                throw new IllegalArgumentException("Serial number and drone model must be provided.");
            }
            this.serialNumber = serialNumber;
            this.droneModel = droneModel;
            this.droneStatus = DroneStatus.ACTIVE;
        }catch (Exception e) {
            NotificationService.error("Error creating drone " + e.getMessage());
        }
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
    public void sendToMaintenance() {
        this.droneStatus = DroneStatus.MAINTENANCE;
        this.maintenanceDate = LocalDateTime.now();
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

    public void setId(Long id) {
        this.id = id;
    }

    public SerialNumber getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(SerialNumber serialNumber) {
        this.serialNumber = serialNumber;
    }

    public DroneStatus getDroneStatus() {
        return droneStatus;
    }

    public void setDroneStatus(DroneStatus droneStatus) {
        this.droneStatus = droneStatus;
    }

    public DroneModel getDroneModel() {
        return droneModel;
    }

    public void setDroneModel(DroneModel droneModel) {
        this.droneModel = droneModel;
    }

    public String getRemovalReason() {
        if (removalReason == null) {
            return null;
        }
        return removalReason.getRemovalValue();
    }

    public void setRemovalReason(RemovalReason removalReason) {
        this.removalReason = removalReason;
    }

    public LocalDateTime getRemovalDate() {
        return removalDate;
    }

    public void setRemovalDate(LocalDateTime removalDate) {
        this.removalDate = removalDate;
    }

    public LocalDateTime getMaintenanceDate() {
        return maintenanceDate;
    }

    public void setMaintenanceDate(LocalDateTime maintenanceDate) {
        this.maintenanceDate = maintenanceDate;
    }

    public LocalDateTime getAcquisitionDate() {
        return acquisitionDate;
    }

    public void setAcquisitionDate(LocalDateTime acquisitionDate) {
        this.acquisitionDate = acquisitionDate;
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