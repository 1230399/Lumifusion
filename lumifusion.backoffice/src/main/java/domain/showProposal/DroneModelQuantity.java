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

    @ManyToOne
    private ShowProposal showProposal;

    public DroneModelQuantity() {}

    public DroneModelQuantity(DroneModel droneModel, int quantity, ShowProposal showProposal) {
        if (droneModel == null || quantity <= 0 || showProposal == null) {
            throw new IllegalArgumentException("Invalid drone model, quantity or proposal");
        }
        this.droneModel = droneModel;
        this.quantity = quantity;
        this.showProposal = showProposal;
    }

    public DroneModel getDroneModel() {
        return droneModel;
    }

    public int getQuantity() {
        return quantity;
    }

    public ShowProposal getShowProposal() {
        return showProposal;
    }

    public void setQuantity(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");
        this.quantity = quantity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DroneModelQuantity that)) return false;
        return Objects.equals(droneModel, that.droneModel) &&
                Objects.equals(showProposal, that.showProposal);
    }

    @Override
    public int hashCode() {
        return Objects.hash(droneModel, showProposal);
    }
}
