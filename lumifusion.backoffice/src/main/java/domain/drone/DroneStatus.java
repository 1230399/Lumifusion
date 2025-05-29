package domain.drone;

/**
 * Enum representing the status of a drone.
 */
public enum DroneStatus {
    /**
     * Drone is active and available.
     */
    ACTIVE,
    /**
     * Drone is broken.
     */
    BROKEN,
    /**
     * Drone is in maintenance.
     */
    MAINTENANCE,
    /**
     * Drone has been removed from inventory.
     */
    REMOVED
}