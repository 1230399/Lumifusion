package domainDTO;

public class MaintenaceTypeDTO {
    public Long id;
    public String name;
    public String description;

    public MaintenaceTypeDTO(Long id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    @Override
    public String toString() {
        return name;
    }
}
