package repository.interfaces;

import domain.catalogue.Figure;
import domain.catalogue.FigureStyle;
import domain.catalogue.FigureType;
import domain.figureCategory.Category;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Figure-specific queries.
 */
public interface FigureRepository {
    /**
     * Finds a figure by its catalog code.
     *
     * @param catalogCode the catalog code
     * @return an Optional containing the Figure if found, or empty
     */
    Optional<Figure> findByCatalogCode(String catalogCode);

    /**
     * Deletes a figure by its catalog code.
     *
     * @param catalogCode the catalog code
     */
    void deleteByCatalogCode(String catalogCode);

    /**
     * Checks if a figure exists by catalog code.
     *
     * @param catalogCode the catalog code
     * @return true if exists, false otherwise
     */
    boolean existsByCatalogCode(String catalogCode);

    /**
     * Finds figures by type.
     *
     * @param type the figure type
     * @return list of figures of the given type
     */
    List<Figure> findByType(FigureType type);

    /**
     * Finds figures by style.
     *
     * @param style the figure style
     * @return list of figures of the given style
     */
    List<Figure> findByStyle(FigureStyle style);

    /**
     * Finds figures by customer ID.
     *
     * @param customerId the customer ID
     * @return list of figures for the customer
     */
    List<Figure> findByCustomerId(Long customerId);

    /**
     * Finds all public figures.
     *
     * @return list of public figures
     */
    List<Figure> findPublicFigures();

    /**
     * Finds all the figures with a given category.
     *
     * @return list of figures
     */
    List<Figure> getFiguresByCategory(Category category);
}
