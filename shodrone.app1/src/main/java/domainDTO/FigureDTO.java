package domainDTO;

import domain.catalogue.*;
import domain.costumer.Customer;
import domain.figureCategory.Category;
import domain.valueObjects.Description;
import domain.valueObjects.Duration;

import java.util.List;

/**
 * Data Transfer Object for Figure entity.
 */
public class FigureDTO {
    public Long internID;
    public CatalogCode catalogCode;
    public Version version;
    public FigureStyle style;
    public FigureType type;
    public Description description;
    public Duration duration;
    public DSLCode dslCode;
    public DSLVersion dslVersion;
    public List<Category> category;
    public Customer customer;
    public Status status;

    /**
     * Constructs a FigureDTO.
     *
     * @param internID    the figure ID
     * @param catalogCode the catalog code
     * @param version     the version
     * @param style       the style
     * @param type        the type
     * @param description the description
     * @param duration    the duration
     * @param dslCode     the DSL code
     * @param dslVersion  the DSL version
     * @param category    the list of categories
     * @param customer    the customer
     * @param status      the status
     */
    public FigureDTO(Long internID, CatalogCode catalogCode, Version version, FigureStyle style, FigureType type, Description description, Duration duration, DSLCode dslCode, DSLVersion dslVersion, List<Category> category, Customer customer, Status status) {
        this.internID = internID;
        this.catalogCode = catalogCode;
        this.version = version;
        this.style = style;
        this.type = type;
        this.description = description;
        this.duration = duration;
        this.dslCode = dslCode;
        this.dslVersion = dslVersion;
        this.category = category;
        this.customer = customer;
        this.status = status;
    }
}