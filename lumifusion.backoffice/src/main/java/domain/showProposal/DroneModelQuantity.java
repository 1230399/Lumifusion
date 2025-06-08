package domain.showProposal;

import domain.droneModel.DroneModel;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
public class DroneModelQuantity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private DroneModel droneModel;

    @Column(nullable = false)
    private int quantity;

    public DroneModelQuantity() {
    }

    /**
     * Constructs a new DroneModelQuantity with the specified drone model and quantity.
     *
     * @param droneModel the drone model (cannot be null)
     * @param quantity   the quantity of drones (must be > 0)
     * @throws IllegalArgumentException if droneModel is null or quantity is not positive
     */
    public DroneModelQuantity(DroneModel droneModel, int quantity) {
        if (droneModel == null || quantity <= 0) {
            throw new IllegalArgumentException("Invalid drone model, quantity or proposal");
        }
        this.droneModel = droneModel;
        this.quantity = quantity;
    }

    public DroneModel getDroneModel() {
        return droneModel;
    }

    public int getQuantity() {
        return quantity;
    }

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
