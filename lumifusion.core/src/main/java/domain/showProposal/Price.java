package domain.showProposal;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * Represents the price value object for a show proposal.
 * This class is embeddable in JPA entities and ensures price values are non-negative.
 */
@Embeddable
public class Price {
    @Column
    private double price;

    /**
     * Default constructor for JPA.
     */
    public Price() {
    }

    /**
     * Creates a new Price instance with the specified amount.
     *
     * @param price the price value to set
     * @throws IllegalArgumentException if the price is negative
     */
    public Price(double price) {
        if (price < 0.0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        this.price = price;
    }

    /**
     * Returns the price value.
     *
     * @return the price as a double
     */
    public double getPrice() {
        return price;
    }

    /**
     * Returns a string representation of the Price.
     *
     * @return string in the format "Price = [value]"
     */
    @Override
    public String toString() {
        return "Price" +
                " = " + price;
    }

    /**
     * Checks if this Price is equal to another object.
     * Two Price objects are considered equal if they have the same price value.
     *
     * @param o the object to compare with
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Price price1 = (Price) o;
        return Double.compare(price1.price, price) == 0;
    }

    /**
     * Returns the hash code for this Price.
     *
     * @return hash code based on the price value
     */
    @Override
    public int hashCode() {
        return Double.hashCode(price);
    }

}
