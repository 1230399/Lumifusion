package domain.droneModel;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class WindToleranceLevel {

    @Column(name = "max_wind_speed", nullable = false)
    private double maxWindSpeed;

    @Column(name = "tolerance", nullable = false)
    private double tolerance;

    public WindToleranceLevel() {
    }

    public WindToleranceLevel(double maxWindSpeed, double tolerance) {
        this.maxWindSpeed = maxWindSpeed;
        this.tolerance = tolerance;
    }

    public double getMaxWindSpeed() {
        return maxWindSpeed;
    }

    public void setMaxWindSpeed(double maxWindSpeed) {
        this.maxWindSpeed = maxWindSpeed;
    }

    public double getTolerance() {
        return tolerance;
    }

    public void setTolerance(double tolerance) {
        this.tolerance = tolerance;
    }
}
