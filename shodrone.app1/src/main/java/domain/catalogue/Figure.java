package domain.catalogue;

import domain.costumer.Customer;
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
    @ManyToOne
    private Customer customer;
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
     * @param customer    the customer (required for EXCLUSIVE, must be null for PUBLIC)
     * @throws IllegalArgumentException if type/customer combination is invalid
     */
    public Figure(CatalogCode catalogCode, Version version, FigureStyle style, FigureType type, Description description, Duration duration, DSLCode dslCode, DSLVersion dslVersion, List<Category> category, Customer customer) {
        if (type == FigureType.EXCLUSIVE && customer != null) {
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
            status = Status.ACTIVATED;

        } else if (type == FigureType.PUBLIC && customer == null) {
            this.catalogCode = catalogCode;
            this.version = version;
            this.style = style;
            this.type = type;
            this.description = description;
            this.duration = duration;
            this.dslCode = dslCode;
            this.dslVersion = dslVersion;
            this.category = category;
            this.customer = null;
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
     * Gets the status of the figure.
     *
     * @return the status
     */
    public Status getStatus() {
        return status;
    }

    /**
     * Gets the customer associated with the figure.
     *
     * @return the customer
     */
    public Customer getCustomer() {
        return customer;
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
}
