package domain.droneModel;

import jakarta.persistence.*;
import java.util.*;

@Embeddable
public class WindTolerance {

    @ElementCollection
    @CollectionTable(name = "wind_tolerance_levels", joinColumns = @JoinColumn(name = "drone_model_id"))
    private List<WindToleranceLevel> levels = new ArrayList<>();

    public WindTolerance() {
    }

    public WindTolerance(List<WindToleranceLevel> levels) {
        // Ordenar os níveis por limite de vento crescente
        levels.sort(Comparator.comparingDouble(WindToleranceLevel::getMaxWindSpeed));
        this.levels = levels;
    }


    public double calculateTolerance(double windSpeedMps) {
        for (WindToleranceLevel level : levels) {
            if (windSpeedMps <= level.getMaxWindSpeed()) {
                return level.getTolerance();
            }
        }
        return -1; // Não é seguro voar
    }

    public double getMaxSafeWindSpeed() {
        if (levels.isEmpty()) return 0;
        return levels.get(levels.size() - 1).getMaxWindSpeed();
    }

    public List<WindToleranceLevel> getLevels() {
        return levels;
    }

    public void setLevels(List<WindToleranceLevel> levels) {
        levels.sort(Comparator.comparingDouble(WindToleranceLevel::getMaxWindSpeed));
        this.levels = levels;
    }
}
