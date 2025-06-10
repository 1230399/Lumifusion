package domain.showProposal;

import domain.catalogue.Figure;
import domain.droneModel.DroneModel;
import jakarta.persistence.*;

import java.util.Objects;

/**
 * Entity representing the association between a figure, drone model, and its position in a show sequence.
 * This class manages the relationship between figures and drone models, including their sequence order.
 */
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

    /**
     * Default constructor required by JPA.
     */
    public AssociatedFigure() {
    }

    /**
     * Creates a new association between a drone model, type, figure, and its position in the sequence.
     *
     * @param droneModel    the drone model to be associated (cannot be null)
     * @param type          the type of the association (cannot be null)
     * @param figure        the figure to be associated (cannot be null)
     * @param indexPosition the position in the sequence (must be non-negative)
     * @throws IllegalArgumentException if any parameter is invalid
     */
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

    /**
     * Returns the drone model associated with this figure.
     *
     * @return the {@link DroneModel} instance
     */
    public DroneModel getDroneModel() {
        return droneModel;
    }

    /**
     * Returns the type of the association.
     *
     * @return the type as a String
     */
    public String getType() {
        return type;
    }

    /**
     * Returns the figure in this association.
     *
     * @return the {@link Figure} instance
     */
    public Figure getFigure() {
        return figure;
    }

    /**
     * Returns the position of this figure in the sequence.
     *
     * @return the index position as an integer
     */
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
