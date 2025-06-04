package domain.figureCategory;

import domain.valueObjects.Designation;
import jakarta.persistence.*;

/**
 * Entity representing a figure category.
 */
@Entity
public class Category {
    @Id
    @Column
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private Designation designation;
    @Column
    @Enumerated(EnumType.STRING)
    private Status active;

    /**
     * Default constructor for JPA.
     */
    public Category() {
    }

    /**
     * Constructs a Category with a designation.
     *
     * @param designation the category designation
     */
    public Category(Designation designation) {
        this.designation = designation;
        this.active = Status.ACTIVE;
    }

    /**
     * Disables the category (sets status to INACTIVE).
     */
    public void disableCategory() {
        this.active = Status.INACTIVE;
    }

    /**
     * Enables the category (sets status to ACTIVE).
     */
    public void enableCategory() {
        this.active = Status.ACTIVE;
    }

    /**
     * Sets the designation of the category.
     *
     * @param designation the new designation
     */
    public void changeDesignation(Designation designation) {
        this.designation = designation;
    }

    /**
     * Gets the status of the category.
     *
     * @return the status
     */
    public Status isActive() {
        return active;
    }

    /**
     * Gets the designation of the category.
     *
     * @return the designation
     */
    public Designation getDesignation() {
        return designation;
    }

    /**
     * Gets the ID of the category.
     *
     * @return the ID
     */
    public Long getId() {
        return id;
    }

    @Override
    public String toString() {
        return designation.getDesignation() + " - [" + active + "]";
    }
}
