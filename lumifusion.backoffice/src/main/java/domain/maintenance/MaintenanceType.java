package domain.maintenance;

import domain.valueObjects.Description;
import domain.valueObjects.Designation;
import jakarta.persistence.*;

import java.util.Objects;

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

    public MaintenanceType() {
    }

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

    public Long getId() {
        return id;
    }

    public Designation getAbbreviation() {
        return abbreviation;
    }

    public Description getDescription() {
        return description;
    }

    public void changeAbbreviation(Designation newAbbreviation) {
        if (newAbbreviation == null) {
            throw new IllegalArgumentException("New Abbreviation cannot be null.");
        }
        this.abbreviation = newAbbreviation;
    }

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
