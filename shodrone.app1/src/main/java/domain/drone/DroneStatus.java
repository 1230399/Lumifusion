package domain.drone;

import jakarta.persistence.*;

/**
 * Enum representing the status of a drone
 */
public enum DroneStatus {
    ACTIVE,
    BROKEN,
    MAINTENANCE,
    REMOVED
}