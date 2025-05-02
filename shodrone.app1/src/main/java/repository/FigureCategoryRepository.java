package repository;

import domain.figureCategory.Category;
import domain.costumer.Customer;
import domain.representative.Representative;
import jakarta.persistence.EntityManager;
import utils.NotificationService;

import java.util.List;
import java.util.Optional;

public class FigureCategoryRepository implements Repository<Category, Long> {
    private final EntityManager entityManager = JPAUtil.getEntityManager();

    @Override
    public Category findById(Long id) {
        return entityManager.find(Category.class, id);
    }

    @Override
    public List<Category> findAll() {
        return entityManager.createQuery("SELECT c FROM Category c", Category.class)
                .getResultList();
    }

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
}
