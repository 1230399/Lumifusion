package repository;

import domain.proposalTemplate.Document;
import persistenceFactory.JPAUtil;
import jakarta.persistence.EntityManager;
import repository.interfaces.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository implementation for managing show proposal templates (Document entities).
 * Provides CRUD operations and specialized queries for template management.
 * <p>
 * This repository handles:
 * - Basic CRUD operations for Document entities
 * - Ordered queries by name
 * - Language-specific template queries
 * - Name-based template lookup
 * <p>
 * All operations include proper transaction management and error handling.
 */
public class ShowProposalTemplateRepository implements Repository<Document, Long>, repository.interfaces.ShowProposalTemplateRepository {

    private final EntityManager entityManager = JPAUtil.getEntityManager();

    /**
     * Retrieves all templates ordered by name in ascending order.
     *
     * @return ordered list of all Document templates
     */
    @Override
    public List<Document> findAllOrderByNameAsc() {
        return entityManager.createQuery(
                        "SELECT d FROM Document d ORDER BY d.name ASC",
                        Document.class)
                .getResultList();
    }

    /**
     * Finds all templates for a specific language, ordered by name.
     *
     * @param language the target language to filter by
     * @return ordered list of Documents matching the language
     */
    @Override
    public List<Document> findByLanguageOrderByNameAsc(String language) {
        return entityManager.createQuery(
                        "SELECT d FROM Document d WHERE d.language = :language ORDER BY d.name ASC",
                        Document.class)
                .setParameter("language", language)
                .getResultList();
    }

    /**
     * Finds a template by its unique name.
     *
     * @param name the name of the template to find
     * @return Optional containing the Document if found, empty Optional otherwise
     */
    @Override
    public Optional<Document> findByName(String name) {
        try {
            Document document = entityManager.createQuery(
                            "SELECT d FROM Document d WHERE d.name = :name",
                            Document.class)
                    .setParameter("name", name)
                    .getSingleResult();
            return Optional.of(document);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    /**
     * Finds a template by its unique identifier.
     *
     * @param aLong the ID of the template to find
     * @return the matching Document or null if not found
     */
    @Override
    public Document findById(Long aLong) {
        return entityManager.find(Document.class, aLong);
    }

    /**
     * Retrieves all templates stored in the repository.
     *
     * @return list of all Document templates
     */
    @Override
    public List<Document> findAll() {
        return entityManager.createQuery("SELECT d FROM Document d", Document.class).getResultList();
    }

    /**
     * Saves a new template to the repository.
     * Handles transaction management and rollback on failure.
     *
     * @param entity the Document template to save
     * @throws RuntimeException if the save operation fails
     */
    @Override
    public void save(Document entity) {
        try {
            entityManager.getTransaction().begin();
            entityManager.persist(entity);
            entityManager.getTransaction().commit();
        } catch (Exception e) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            throw e;
        }
    }
}
