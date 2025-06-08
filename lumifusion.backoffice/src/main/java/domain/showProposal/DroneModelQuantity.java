package domain.showProposal;

import domain.droneModel.DroneModel;
import jakarta.persistence.*;

import java.util.Objects;

/**
 * Entity representing the association between a drone model and its quantity in a show proposal.
 * This class manages the relationship between drone models and their required quantities.
 */
@Entity
public class DroneModelQuantity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private DroneModel droneModel;

    @Column(nullable = false)
    private int quantity;

    /**
     * Default constructor required by JPA.
     */
    public DroneModelQuantity() {
    }

    /**
     * Constructs a new DroneModelQuantity with the specified drone model and quantity.
     *
     * @param droneModel the drone model to be associated (cannot be null)
     * @param quantity   the quantity of drones of this model (must be greater than 0)
     * @throws IllegalArgumentException if droneModel is null or quantity is not positive
     */
    public DroneModelQuantity(DroneModel droneModel, int quantity) {
        if (droneModel == null || quantity <= 0) {
            throw new IllegalArgumentException("Invalid drone model, quantity or proposal");
        }
        this.droneModel = droneModel;
        this.quantity = quantity;
    }

    /**
     * Returns the drone model associated with this quantity.
     *
     * @return the {@link DroneModel} instance
     */
    public DroneModel getDroneModel() {
        return droneModel;
    }

    /**
     * Returns the quantity of drones for this model.
     *
     * @return the quantity as an integer
     */
    public int getQuantity() {
        return quantity;
    }

    /**
     * Updates the quantity of drones for this model.
     *
     * @param quantity the new quantity to set (must be greater than 0)
     * @throws IllegalArgumentException if quantity is not positive
     */
    public void setQuantity(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");
        this.quantity = quantity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DroneModelQuantity that)) return false;
        return Objects.equals(droneModel, that.droneModel) && Objects.equals(quantity, that.quantity);
    }

    @Override
    public int hashCode() {
        return Objects.hash(droneModel, id);
    }
}
