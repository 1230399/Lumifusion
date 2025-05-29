package repository.interfaces;

import java.util.List;

/**
 * Generic repository interface for CRUD operations.
 *
 * @param <T>  Entity type
 * @param <ID> ID type
 */
public interface Repository<T, ID> {
    /**
     * Finds an entity by its ID.
     *
     * @param id the ID
     * @return the entity or null if not found
     */
    T findById(ID id);

    /**
     * Finds all entities.
     *
     * @return list of all entities
     */
    List<T> findAll();

    /**
     * Saves or updates an entity.
     *
     * @param entity the entity to save
     */
    void save(T entity);
}