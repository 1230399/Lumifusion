package domain.maintenance;

import domain.valueObjects.Description;
import domain.valueObjects.Designation;
import jakarta.persistence.*;

import java.util.Objects;

/**
 * Entity representing a type of maintenance that can be performed on drones.
 * Each maintenance type has an abbreviation and a description.
 */
@Entity
public class MaintenanceType {
    @Id
    @Column
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column
    private Designation abbreviation;
    @Column
    private Description description;

    /**
     * Default constructor required by JPA.
     */
    public MaintenanceType() {
    }

    /**
     * Creates a new maintenance type with the specified abbreviation and description.
     *
     * @param abbreviation the designation/abbreviation for this maintenance type (cannot be null)
     * @param description  detailed description of the maintenance type (cannot be null)
     * @throws IllegalArgumentException if abbreviation or description is null
     */
    public MaintenanceType(Designation abbreviation, Description description) {
        if (abbreviation == null) {
            throw new IllegalArgumentException("Abbreviation cannot be empty");
        }
        if (description == null) {
            throw new IllegalArgumentException("Description cannot be null");
        }
        this.abbreviation = abbreviation;
        this.description = description;
    }

    /**
     * Returns the unique identifier of this maintenance type.
     *
     * @return the ID as a Long
     */
    public Long getId() {
        return id;
    }

    /**
     * Returns the abbreviation/designation of this maintenance type.
     *
     * @return the {@link Designation} instance
     */
    public Designation getAbbreviation() {
        return abbreviation;
    }

    /**
     * Returns the description of this maintenance type.
     *
     * @return the {@link Description} instance
     */
    public Description getDescription() {
        return description;
    }

    /**
     * Updates the abbreviation of this maintenance type.
     *
     * @param newAbbreviation the new designation to set (cannot be null)
     * @throws IllegalArgumentException if newAbbreviation is null
     */
    public void changeAbbreviation(Designation newAbbreviation) {
        if (newAbbreviation == null) {
            throw new IllegalArgumentException("New Abbreviation cannot be null.");
        }
        this.abbreviation = newAbbreviation;
    }

    /**
     * Updates the description of this maintenance type.
     *
     * @param newDescription the new description to set (cannot be null)
     * @throws IllegalArgumentException if newDescription is null
     */
    public void changeDescription(Description newDescription) {
        if (newDescription == null) {
            throw new IllegalArgumentException("New Description cannot be null.");
        }
        this.description = newDescription;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MaintenanceType)) return false;
        MaintenanceType that = (MaintenanceType) o;
        return Objects.equals(description, that.description) &&
                Objects.equals(abbreviation, that.abbreviation);
    }

    @Override
    public int hashCode() {
        return Objects.hash(description, abbreviation);
    }

    @Override
    public String toString() {
        return "MaintenanceType{" +
                "name='" + abbreviation + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}
