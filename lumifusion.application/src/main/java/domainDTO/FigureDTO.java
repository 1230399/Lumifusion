package domainDTO;

import java.util.List;

/**
 * Data Transfer Object for Figure entity.
 */
public class FigureDTO {
    public Long internID;
    public String catalogCode;
    public String version;
    public String type;
    public String description;
    public double duration;
    public String dslCode;
    public String dslVersion;
    public List<CategoryDTO> category;
    public String status;

    /**
     * Constructs a FigureDTO.
     *
     * @param internID    the figure ID
     * @param catalogCode the catalog code
     * @param version     the version
     * @param type        the type
     * @param description the description
     * @param duration    the duration
     * @param dslCode     the DSL code
     * @param dslVersion  the DSL version
     * @param category    the list of categories
     * @param status      the status
     */
    public FigureDTO(Long internID, String catalogCode, String version, String type, String description, double duration, String dslCode, String dslVersion, List<CategoryDTO> category, String status) {
        this.internID = internID;
        this.catalogCode = catalogCode;
        this.version = version;
        this.type = type;
        this.description = description;
        this.duration = duration;
        this.dslCode = dslCode;
        this.dslVersion = dslVersion;
        this.category = category;
        this.status = status;
    }
}