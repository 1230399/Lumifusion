package domain.showProposal;

import domain.droneModel.DroneModel;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
public class DroneTypeModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private DroneModel droneModel;

    @Column(nullable = false)
    private String type;

    public DroneTypeModel() {
    }

    public DroneTypeModel(DroneModel droneModel, String type) {
        if (droneModel == null || type == null) {
            throw new IllegalArgumentException("Invalid drone model or type.");
        }
        this.droneModel = droneModel;
        this.type = type;
    }

    public DroneModel getDroneModel() {
        return droneModel;
    }

    public String getType() {
        return type;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DroneTypeModel that)) return false;
        return Objects.equals(droneModel, that.droneModel) &&
                Objects.equals(type, that.type);
    }

    @Override
    public int hashCode() {
        return Objects.hash(droneModel, type);
    }
}
