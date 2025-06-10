package repository;

import domain.catalogue.Figure;
import domain.catalogue.FigureType;
import domain.figureCategory.Category;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import persistenceFactory.JPAUtil;
import repository.interfaces.Repository;
import utils.NotificationService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Figure entities, providing CRUD operations and queries by catalog code, type, style, and customer.
 */
public class FigureRepository implements Repository<Figure, Long>, repository.interfaces.FigureRepository {
    private final EntityManager entityManager = JPAUtil.getEntityManager();

    /**
     * Saves or updates a Figure entity.
     *
     * @param figure the Figure to save
     */
    @Override
    public void save(Figure figure) {
        try {
            entityManager.getTransaction().begin();
            if (figure.getInternID() == null) {
                entityManager.persist(figure);
            } else {
                entityManager.merge(figure);
            }
            entityManager.getTransaction().commit();
            entityManager.clear(); // Clear the persistence context
            //System.out.println("Successfully saved/updated customer with IID: " + figure.getInternID());
        } catch (Exception e) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            //e.printStackTrace();
            NotificationService.error(e.getMessage());
        }
    }

    /**
     * Finds a Figure by its catalog code.
     *
     * @param catalogCode the catalog code
     * @return an Optional containing the Figure if found, or empty
     */
    @Override
    public Optional<Figure> findByCatalogCode(String catalogCode) {
        TypedQuery<Figure> query = entityManager.createQuery(
                "SELECT f FROM Figure f WHERE f.catalogCode.ccode = :code", Figure.class);
        query.setParameter("code", catalogCode);
        return query.getResultStream().findFirst();
    }

    /**
     * Finds a figure by its catalog code.
     *
     * @param code the catalog code string
     * @return the Figure or null if not found
     */
    @Override
    public Figure findByCode(String code) {
        try {
            // Query all figures and filter manually instead of using direct path
            TypedQuery<Figure> query = entityManager.createQuery(
                    "SELECT f FROM Figure f", Figure.class);
            List<Figure> allFigures = query.getResultList();

            // Filter manually based on code
            return allFigures.stream()
                    .filter(f -> f.getCatalogCode() != null &&
                            f.getCatalogCode().toString().equals(code))
                    .findFirst()
                    .orElse(null);
        } catch (Exception e) {
            NotificationService.error("Error finding Figure by code: " + e.getMessage());
            return null;
        }
    }

    /**
     * Finds a Figure by its ID.
     *
     * @param aLong the Figure ID
     * @return the Figure or null if not found
     */
    @Override
    public Figure findById(Long aLong) {
        return entityManager.find(Figure.class, aLong);
    }

    /**
     * Finds all Figure entities.
     *
     * @return list of all figures
     */
    @Override
    public List<Figure> findAll() {
        return entityManager.createQuery("SELECT f FROM Figure f", Figure.class).getResultList();
    }

    /**
     * Deletes a Figure by its catalog code.
     *
     * @param catalogCode the catalog code
     */
    @Override
    public void deleteByCatalogCode(String catalogCode) {
        findByCatalogCode(catalogCode).ifPresent(entityManager::remove);
    }

    /**
     * Checks if a Figure exists by catalog code.
     *
     * @param catalogCode the catalog code
     * @return true if exists, false otherwise
     */
    @Override
    public boolean existsByCatalogCode(String catalogCode) {
        TypedQuery<Long> query = entityManager.createQuery(
                "SELECT COUNT(f) FROM Figure f WHERE f.catalogCode.ccode = :code", Long.class);
        query.setParameter("code", catalogCode);
        return query.getSingleResult() > 0;
    }

    /**
     * Finds figures by type.
     *
     * @param type the figure type
     * @return list of figures of the given type
     */
    @Override
    public List<Figure> findByType(FigureType type) {
        TypedQuery<Figure> query = entityManager.createQuery(
                "SELECT f FROM Figure f WHERE f.type = :type", Figure.class);
        query.setParameter("type", type);
        return query.getResultList();
    }

    /**
     * Finds all public figures activated.
     *
     * @return list of public figures
     */
    @Override
    public List<Figure> findActivePublicFigures() {
        return entityManager.createQuery(
                        "SELECT f FROM Figure f WHERE f.type = domain.catalogue.FigureType.PUBLIC AND f.status = domain.catalogue.Status.ACTIVATED", Figure.class)
                .getResultList();
    }

    /**
     * Finds all activated figures.
     *
     * @return list of active figures
     */
    @Override
    public List<Figure> findActiveFigures() {
        return entityManager.createQuery(
                        "SELECT f FROM Figure f WHERE f.status = domain.catalogue.Status.ACTIVATED", Figure.class)
                .getResultList();
    }

    /**
     * Finds all figures that have the given category.
     *
     * @param category the category to search by
     * @return list of matching figures
     */
    @Override
    public List<Figure> getFiguresByCategory(Category category) {
        return entityManager.createQuery(
                        "SELECT f FROM Figure f WHERE :category MEMBER OF f.category", Figure.class)
                .setParameter("category", category)
                .getResultList();
    }

    /**
     * Finds multiple Figures by its ID.
     *
     * @param multipleIds the Figures IDs
     * @return the Figure or null if not found
     */
    @Override
    public List<Figure> findByMultipleIds(List<Long> multipleIds) {
        List<Figure> figures = new ArrayList<>();
        for (Long id : multipleIds) {
            figures.add(findById(id));
        }
        return figures;
    }
}
