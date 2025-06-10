package repository.interfaces;

import domain.figureCategory.Category;

import java.util.List;

/**
 * Repository interface for accessing and managing figure categories.
 */
public interface FigureCategoryRepository {

    /**
     * Retrieves a list of all active figure categories.
     *
     * @return a list of {@link Category} objects that are currently active.
     */
    List<Category> findActiveCategories();
}
