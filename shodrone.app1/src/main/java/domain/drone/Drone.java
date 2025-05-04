package domain.drone;

import domain.droneModel.DroneModel;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Drone entity represents a physical drone in the inventory
 */
@Entity
@Table(name = "drones")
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
    @JoinColumn(name = "drone_model_id", nullable = false)
    private DroneModel droneModel;

    @Column(name = "removal_reason")
    private String removalReason;

    @Column(name = "removal_date")
    private LocalDateTime removalDate;

    @Column(name = "maintenance_date")
    private LocalDateTime maintenanceDate;

    @Column(name = "acquisition_date", nullable = false)
    private LocalDateTime acquisitionDate;

    // Default constructor required by JPA
    public Drone() {
        this.droneStatus = DroneStatus.ACTIVE;
        this.acquisitionDate = LocalDateTime.now();
    }

    /**
     * Create a new drone
     *
     * @param serialNumber Serial number of the drone
     * @param droneModel   The model of this drone
     */
    public Drone(SerialNumber serialNumber, DroneModel droneModel) {
        this();
        this.serialNumber = serialNumber;
        this.droneModel = droneModel;
    }

    /**
     * Mark a drone as broken
     */
    public void markAsBroken() {
        this.droneStatus = DroneStatus.BROKEN;
    }

    /**
     * Send drone to maintenance
     */
    public void sendToMaintenance() {
        this.droneStatus = DroneStatus.MAINTENANCE;
        this.maintenanceDate = LocalDateTime.now();
    }

    /**
     * Mark drone as active after maintenance
     */
    public void markAsActive() {
        this.droneStatus = DroneStatus.ACTIVE;
    }

    /**
     * Remove drone from inventory
     *
     * @param reason Reason for removal
     */
    public void removeDrone(String reason) {
        this.droneStatus = DroneStatus.REMOVED;
        this.removalReason = reason;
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
        return removalReason;
    }

    public void setRemovalReason(String removalReason) {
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