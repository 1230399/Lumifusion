package domain.catalogue;

import domain.figureCategory.Category;
import domain.valueObjects.Description;
import domain.valueObjects.Duration;
import jakarta.persistence.*;

import java.util.List;

/**
 * Entity representing a Figure in the catalogue.
 */
@Entity
public class Figure {
    @Id
    @Column
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long internID;
    @Column(nullable = false)
    private CatalogCode catalogCode;
    @Column(nullable = false)
    private Version version;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private FigureStyle style;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private FigureType type;
    @Column(nullable = false)
    private Description description;
    @Column(nullable = false)
    private Duration duration;
    @Column(nullable = false)
    private DSLCode dslCode;
    @Column(nullable = false)
    private DSLVersion dslVersion;
    @Column(nullable = false)
    @ManyToMany
    private List<Category> category;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Status status;

    /**
     * Constructs a Figure with all required fields.
     *
     * @param catalogCode the catalog code
     * @param version     the version
     * @param style       the figure style
     * @param type        the figure type
     * @param description the description
     * @param duration    the duration
     * @param dslCode     the DSL code
     * @param dslVersion  the DSL version
     * @param category    the list of categories
     * @throws IllegalArgumentException if type/customer combination is invalid
     */
    public Figure(CatalogCode catalogCode, Version version, FigureStyle style, FigureType type, Description description, Duration duration, DSLCode dslCode, DSLVersion dslVersion, List<Category> category) {
        if (type == FigureType.EXCLUSIVE) {
            this.catalogCode = catalogCode;
            this.version = version;
            this.style = style;
            this.type = type;
            this.description = description;
            this.duration = duration;
            this.dslCode = dslCode;
            this.dslVersion = dslVersion;
            this.category = category;
            status = Status.ACTIVATED;

        } else if (type == FigureType.PUBLIC) {
            this.catalogCode = catalogCode;
            this.version = version;
            this.style = style;
            this.type = type;
            this.description = description;
            this.duration = duration;
            this.dslCode = dslCode;
            this.dslVersion = dslVersion;
            this.category = category;
            status = Status.ACTIVATED;
        } else {
            throw new IllegalArgumentException("Figure requires customer or type EXCLUSIVE");
        }
    }

    /**
     * Default constructor for JPA.
     */
    public Figure() {
    }

    /**
     * Decommissions (deactivates) this figure.
     */
    public void decommissionFigure() {
        status = Status.DEACTIVATED;
    }

    /**
     * Activate this figure.
     */
    public void activateFigure() {
        status = Status.ACTIVATED;
    }

    /**
     * Gets the status of the figure.
     *
     * @return the status
     */
    public Status getStatus() {
        return status;
    }

    /**
     * Gets the list of categories for the figure.
     *
     * @return the list of categories
     */
    public List<Category> getCategory() {
        return category;
    }

    /**
     * Gets the DSL version.
     *
     * @return the DSL version
     */
    public DSLVersion getDslVersion() {
        return dslVersion;
    }

    /**
     * Gets the DSL code.
     *
     * @return the DSL code
     */
    public DSLCode getDslCode() {
        return dslCode;
    }

    /**
     * Gets the duration.
     *
     * @return the duration
     */
    public Duration getDuration() {
        return duration;
    }

    /**
     * Gets the description.
     *
     * @return the description
     */
    public Description getDescription() {
        return description;
    }

    /**
     * Gets the figure type.
     *
     * @return the figure type
     */
    public FigureType getType() {
        return type;
    }

    /**
     * Gets the figure style.
     *
     * @return the figure style
     */
    public FigureStyle getStyle() {
        return style;
    }

    /**
     * Gets the version.
     *
     * @return the version
     */
    public Version getVersion() {
        return version;
    }

    /**
     * Gets the catalog code.
     *
     * @return the catalog code
     */
    public CatalogCode getCatalogCode() {
        return catalogCode;
    }

    /**
     * Gets the internal ID.
     *
     * @return the internal ID
     */
    public Long getInternID() {
        return internID;
    }

    public void setInternID(Long internID) {
        this.internID = internID;
    }

    public void setCatalogCode(CatalogCode catalogCode) {
        this.catalogCode = catalogCode;
    }

    public void setVersion(Version version) {
        this.version = version;
    }

    public void setStyle(FigureStyle style) {
        this.style = style;
    }

    public void setType(FigureType type) {
        this.type = type;
    }

    public void setDescription(Description description) {
        this.description = description;
    }

    public void setDuration(Duration duration) {
        this.duration = duration;
    }

    public void setDslCode(DSLCode dslCode) {
        this.dslCode = dslCode;
    }

    public void setDslVersion(DSLVersion dslVersion) {
        this.dslVersion = dslVersion;
    }

    public void setCategory(List<Category> category) {
        this.category = category;
    }

    public void setStatus(Status status) {
        this.status = status;
    }
}

