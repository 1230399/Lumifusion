package domain.catalogue;

import domain.figureCategory.Category;
import domain.valueObjects.DSLCode;
import domain.valueObjects.DSLVersion;
import domain.valueObjects.Description;
import domain.valueObjects.Duration;
import jakarta.persistence.*;

import java.util.List;

/**
 * Represents a Figure entity with various attributes and methods to manage its state and details.
 * This class is designed to handle operations specific to figures, including setting properties,
 * activating or deactivating the figure, and retrieving its associated information.
 * It also includes JPA annotations for persistence capabilities.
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
     * @param type        the figure type
     * @param description the description
     * @param duration    the duration
     * @param dslCode     the DSL code
     * @param dslVersion  the DSL version
     * @param category    the list of categories
     * @throws IllegalArgumentException if type/customer combination is invalid
     */
    public Figure(CatalogCode catalogCode, Version version, FigureType type, Description description, Duration duration, DSLCode dslCode, DSLVersion dslVersion, List<Category> category) {
        if (type == FigureType.EXCLUSIVE) {
            this.catalogCode = catalogCode;
            this.version = version;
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

    /**
         * Changes the version of the figure.
         *
         * @param version the new version to set for the figure
         */
    public void changeVersion(Version version) {
        this.version = version;
    }

    /**
         * Changes the figure type.
         *
         * @param type the new figure type to set
         */
    public void changeType(FigureType type) {
        this.type = type;
    }

    /**
     * Updates the description of the figure.
     *
     * @param description the new description to set
     */
    public void changeDescription(Description description) {
        this.description = description;
    }

    public void changeDuration(Duration duration) {
        this.duration = duration;
    }

    /**
     * Updates the DSL code for the figure.
     *
     * @param dslCode the new DSL code to set
     */
    public void changeDSLCode(DSLCode dslCode) {
        this.dslCode = dslCode;
    }

    /**
     * Changes the DSL version for the figure.
     *
     * @param dslVersion the new DSL version to set
     */
    public void changeDSLVersion(DSLVersion dslVersion) {
        this.dslVersion = dslVersion;
    }

    /**
     * Updates the list of categories for the figure.
     *
     * @param category the new list of categories to set
     */
    public void changeCategories(List<Category> category) {
        this.category = category;
    }
}

