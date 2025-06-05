package domain.showProposal;

import domain.catalogue.Figure;
import domain.droneModel.DroneModel;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
public class AssociatedFigure {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private DroneModel droneModel;

    @Column(nullable = false)
    private String type;

    @ManyToOne(optional = false)
    private Figure figure;

    @Column(nullable = false)
    private int indexPosition;

    public AssociatedFigure() {
    }

    public AssociatedFigure(DroneModel droneModel, String type, Figure figure, int indexPosition) {
        if (droneModel == null || type == null) {
            throw new IllegalArgumentException("Invalid drone model or type.");
        }
        if (figure == null) {
            throw new IllegalArgumentException("Invalid figure.");
        }
        if (indexPosition < 0) {
            throw new IllegalArgumentException("Invalid index position.");
        }
        this.droneModel = droneModel;
        this.type = type;
        this.figure = figure;
        this.indexPosition = indexPosition;
    }

    public DroneModel getDroneModel() {
        return droneModel;
    }

    public String getType() {
        return type;
    }

    public Figure getFigure() {
        return figure;
    }

    public int getIndexPosition() {
        return indexPosition;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AssociatedFigure that)) return false;
        return Objects.equals(droneModel, that.droneModel) &&
                Objects.equals(type, that.type) && Objects.equals(figure, that.figure) && (indexPosition == that.indexPosition);
    }

    @Override
    public int hashCode() {
        return Objects.hash(droneModel, type, figure, indexPosition);
    }
}
