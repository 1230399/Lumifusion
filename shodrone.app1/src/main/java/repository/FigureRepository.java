package repository;

import domain.catalogue.Figure;
import domain.catalogue.FigureStyle;
import domain.catalogue.FigureType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import repository.interfaces.Repository;
import utils.NotificationService;

import java.util.List;
import java.util.Optional;

public class FigureRepository implements Repository<Figure, Long>, repository.interfaces.FigureRepository {
    private final EntityManager entityManager = JPAUtil.getEntityManager();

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
            //System.out.println("Successfully saved/updated customer with IID: " + entity.getInternID());
        } catch (Exception e) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            //System.err.println("Error persisting customer: " + e.getMessage());
            NotificationService.error(e.getMessage());
        }
    }

    @Override
    public Optional<Figure> findByCatalogCode(String catalogCode) {
        TypedQuery<Figure> query = entityManager.createQuery(
                "SELECT f FROM Figure f WHERE f.catalogCode.ccode = :code", Figure.class);
        query.setParameter("code", catalogCode);
        return query.getResultStream().findFirst();
    }

    @Override
    public Figure findById(Long aLong) {
        return entityManager.find(Figure.class, aLong);
    }

    @Override
    public List<Figure> findAll() {
        return entityManager.createQuery("SELECT f FROM Figure f", Figure.class).getResultList();
    }

    @Override
    public void deleteByCatalogCode(String catalogCode) {
        findByCatalogCode(catalogCode).ifPresent(entityManager::remove);
    }

    @Override
    public boolean existsByCatalogCode(String catalogCode) {
        TypedQuery<Long> query = entityManager.createQuery(
                "SELECT COUNT(f) FROM Figure f WHERE f.catalogCode.ccode = :code", Long.class);
        query.setParameter("code", catalogCode);
        return query.getSingleResult() > 0;
    }

    @Override
    public List<Figure> findByType(FigureType type) {
        TypedQuery<Figure> query = entityManager.createQuery(
                "SELECT f FROM Figure f WHERE f.type = :type", Figure.class);
        query.setParameter("type", type);
        return query.getResultList();
    }

    @Override
    public List<Figure> findByStyle(FigureStyle style) {
        TypedQuery<Figure> query = entityManager.createQuery(
                "SELECT f FROM Figure f WHERE f.style = :style", Figure.class);
        query.setParameter("style", style);
        return query.getResultList();
    }

    @Override
    public List<Figure> findByCustomerId(Long customerId) {
        TypedQuery<Figure> query = entityManager.createQuery(
                "SELECT f FROM Figure f WHERE f.customer.internID = :customerId", Figure.class);
        query.setParameter("customerId", customerId);
        return query.getResultList();
    }

    @Override
    public List<Figure> findPublicFigures() {
        return entityManager.createQuery(
                        "SELECT f FROM Figure f WHERE f.type = domain.catalogue.FigureType.PUBLIC", Figure.class)
                .getResultList();
    }
}
