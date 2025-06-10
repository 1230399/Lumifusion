package domain.drone;

/**
 * Enum representing the operational status of a drone.
 * <p>
 * This enum defines the possible states a drone can be in throughout its lifecycle.
 * State transitions are governed by business rules:
 * - New drones start in ACTIVE state
 * - BROKEN drones can transition to MAINTENANCE or REMOVED
 * - MAINTENANCE drones can return to ACTIVE or be marked as REMOVED
 * - REMOVED is a terminal state; drones cannot be reactivated once removed
 * <p>
 * The status affects what operations can be performed with the drone and its
 * availability for drone shows and maintenance operations.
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