package repository;

import domain.proposalTemplate.Document;
import factory.JPAUtil;
import jakarta.persistence.EntityManager;
import repository.interfaces.Repository;

import java.util.List;
import java.util.Optional;

public class ShowProposalTemplateRepository implements Repository<Document, Long>, repository.interfaces.ShowProposalTemplateRepository {
    private final EntityManager entityManager = JPAUtil.getEntityManager();

    @Override
    public List<Document> findAllOrderByNameAsc() {
        return entityManager.createQuery(
                        "SELECT d FROM Document d ORDER BY d.name ASC",
                        Document.class)
                .getResultList();
    }

    @Override
    public List<Document> findByLanguageOrderByNameAsc(String language) {
        return entityManager.createQuery(
                        "SELECT d FROM Document d WHERE d.language = :language ORDER BY d.name ASC",
                        Document.class)
                .setParameter("language", language)
                .getResultList();
    }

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

    @Override
    public Document findById(Long aLong) {
        return entityManager.find(Document.class, aLong);
    }

    @Override
    public List<Document> findAll() {
        return entityManager.createQuery("SELECT d FROM Document d", Document.class).getResultList();
    }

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
