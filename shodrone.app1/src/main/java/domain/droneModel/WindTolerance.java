package domain.droneModel;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embeddable;
import utils.NotificationService;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Value object representing wind tolerance settings for a drone model.
 */
@Embeddable
public class WindTolerance {

    @ElementCollection
    private List<WindToleranceLevel> levels = new ArrayList<>();

    /**
     * Default constructor for JPA.
     */
    public WindTolerance() {
    }

    /**
     * Constructs a WindTolerance with a list of levels.
     *
     * @param levels the wind tolerance levels
     */
    public WindTolerance(List<WindToleranceLevel> levels) {
        try {
            if (levels == null || levels.size() < 3) {
                throw new IllegalArgumentException("Wind tolerance levels cannot be null, empty or less than 3");
            }
            // Ordenar os níveis por limite de vento crescente
            levels.sort(Comparator.comparingDouble(WindToleranceLevel::getMaxWindSpeed));
            this.levels = levels;
        }catch (Exception e) {
            NotificationService.error("Error creating wind tolerance "+ e.getMessage());
        }
    }

    /**
     * Calculates the tolerance for a given wind speed.
     *
     * @param windSpeedMps wind speed in meters per second
     * @return the tolerance, or -1 if not safe to fly
     */
    public double calculateTolerance(double windSpeedMps) {
        for (WindToleranceLevel level : levels) {
            if (windSpeedMps <= level.getMaxWindSpeed()) {
                return level.getTolerance();
            }
        }
        return -1; // Não é seguro voar
    }

    /**
     * Gets the maximum safe wind speed.
     *
     * @return the maximum safe wind speed
     */
    public double getMaxSafeWindSpeed() {
        if (levels.isEmpty()) return 0;
        return levels.get(levels.size() - 1).getMaxWindSpeed();
    }

    /**
     * Gets the wind tolerance levels.
     *
     * @return the list of levels
     */
    public List<WindToleranceLevel> getLevels() {
        return levels;
    }

    /**
     * Sets the wind tolerance levels.
     *
     * @param levels the list of levels
     */
    public void setLevels(List<WindToleranceLevel> levels) {
        levels.sort(Comparator.comparingDouble(WindToleranceLevel::getMaxWindSpeed));
        this.levels = levels;
    }
}
