package domain.droneModel;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * Value object representing a single wind tolerance level.
 */
@Embeddable
public class WindToleranceLevel {

    @Column(nullable = false)
    private double maxWindSpeed;

    @Column(nullable = false)
    private double tolerance;

    /**
     * Default constructor for JPA.
     */
    public WindToleranceLevel() {
    }

    /**
     * Constructs a WindToleranceLevel.
     *
     * @param maxWindSpeed the maximum wind speed for this level
     * @param tolerance    the tolerance value
     */
    public WindToleranceLevel(double maxWindSpeed, double tolerance) {
        this.maxWindSpeed = maxWindSpeed;
        this.tolerance = tolerance;
    }

    /**
     * Gets the maximum wind speed for this level.
     *
     * @return the max wind speed
     */
    public double getMaxWindSpeed() {
        return maxWindSpeed;
    }

    public void setMaxWindSpeed(double maxWindSpeed) {
        this.maxWindSpeed = maxWindSpeed;
    }

    /**
     * Gets the tolerance value.
     *
     * @return the tolerance
     */
    public double getTolerance() {
        return tolerance;
    }

    public void setTolerance(double tolerance) {
        this.tolerance = tolerance;
    }
}
