package domain.droneModel;

import jakarta.persistence.*;
import utils.NotificationService;

/**
 * Entity representing a type of drone.
 */
@Entity
public class DroneType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false)
    private String description;

    /**
     * Default constructor required by JPA.
     */
    public DroneType() {
    }

    /**
     * Constructs a DroneType with name and description.
     *
     * @param name        the type name
     * @param description the description
     */
    public DroneType(String name, String description) {
        try {
            if (name == null || name.isEmpty()) {
                throw new IllegalArgumentException("Name cannot be null or empty");
            }
            this.name = name;
            this.description = description;
        }catch (Exception e) {
            NotificationService.error("Error creating representative "+ e.getMessage());
        }
    }

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DroneType droneType = (DroneType) o;
        return name.equals(droneType.name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }
}
