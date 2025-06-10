package repository;

import domain.figureCategory.Category;
import jakarta.persistence.EntityManager;
import persistenceFactory.JPAUtil;
import repository.interfaces.Repository;
import utils.NotificationService;

import java.util.List;

/**
 * Repository for Category entities, providing CRUD operations.
 */
public class FigureCategoryRepository implements Repository<Category, Long>, repository.interfaces.FigureCategoryRepository {
    private final EntityManager entityManager = JPAUtil.getEntityManager();

    /**
     * Finds a Category by its ID.
     *
     * @param id the category ID
     * @return the Category or null if not found
     */
    @Override
    public Category findById(Long id) {
        return entityManager.find(Category.class, id);
    }

    /**
     * Finds all Category entities.
     *
     * @return list of all categories
     */
    @Override
    public List<Category> findAll() {
        return entityManager.createQuery("SELECT c FROM Category c", Category.class)
                .getResultList();
    }

    /**
     * Saves or updates a Category entity.
     *
     * @param entity the Category to save
     */
    @Override
    public void save(Category entity) {
        try {
            entityManager.getTransaction().begin();
            if (entity.getId() == null) {
                entityManager.persist(entity);
            } else {
                entityManager.merge(entity);
            }
            entityManager.getTransaction().commit();
            entityManager.clear(); // Clear the persistence context
            //System.out.println("Successfully saved/updated customer with IID: " + entity.getInternID());
        } catch (Exception e) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            //System.err.println("Error persisting customer: " + e.getMessage());
            NotificationService.error(e.getMessage());
        }
    }

    /**
     * Find the active categories in the database
     *
     * @return the list of categories
     */
    @Override
    public List<Category> findActiveCategories() {
        return entityManager.createQuery(
                        "SELECT f FROM Category f WHERE f.active = domain.figureCategory.Status.ACTIVE", Category.class)
                .getResultList();
    }
}
