package domainDTO;

/**
 * Data Transfer Object for Category entity.
 */
public class CategoryDTO {
    public Long internID;
    public String designation;
    public String active;

    /**
     * Constructs a CategoryDTO.
     *
     * @param id          the category ID
     * @param designation the designation
     * @param active      the status (active/inactive)
     */
    public CategoryDTO(Long id, String designation, String active) {
        this.internID = id;
        this.designation = designation;
        this.active = active;
    }
}
