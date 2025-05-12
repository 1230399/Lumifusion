package domainDTO;

import domain.figureCategory.Designation;
import domain.figureCategory.Status;

public class CategoryDTO {
    public Long internID;
    public Designation designation;
    public Status active;

    public CategoryDTO(Long id, String designation, Status active) {
        this.internID = id;
        this.designation = new Designation(designation);
        this.active = active;
    }
}
