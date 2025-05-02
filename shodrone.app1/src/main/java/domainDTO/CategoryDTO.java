package domainDTO;

import domain.figureCategory.Designation;

public class CategoryDTO {
    public Long internID;
    public Designation designation;
    public boolean active;

    public CategoryDTO(Long id, String designation, boolean active) {
        this.internID = id;
        this.designation = new Designation(designation);
        this.active = active;
    }
}
