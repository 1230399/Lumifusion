package domainDTO;

/**
 * Data Transfer Object for MaintenanceType entity.
 * This class is used to represent the maintenance type in a structured way.
 */
public class MaintenanceTypeDTO {
    public Long id;
    public String name;
    public String description;

    public MaintenanceTypeDTO(Long id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    @Override
    public String toString() {
        return name;
    }
}
