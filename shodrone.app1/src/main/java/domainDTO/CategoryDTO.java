package domainDTO;

public class CategoryDTO {
    public Long internID;
    public String designation;
    public String active;

    public CategoryDTO(Long id, String designation, String active) {
        this.internID = id;
        this.designation = designation;
        this.active = active;
    }
}
