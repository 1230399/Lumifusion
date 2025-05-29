package repository;

import domain.proposalTemplate.Document;
import domain.proposalTemplate.TemplateStatus;
import factory.JPAUtil;
import jakarta.persistence.EntityManager;
import repository.interfaces.Repository;

import java.util.List;
import java.util.Optional;

public class ShowProposalTemplateRepository implements Repository<Document, Long>, repository.interfaces.ShowProposalTemplateRepository {
    private final EntityManager entityManager = JPAUtil.getEntityManager();

    @Override
    public List<Document> findByStatusOrderByNameAsc(TemplateStatus status) {
        return entityManager.createQuery(
                        "SELECT d FROM Document d WHERE d.status = :status ORDER BY d.name ASC",
                        Document.class)
                .setParameter("status", status)
                .getResultList();
    }

    @Override
    public List<Document> findByLanguageAndStatusOrderByNameAsc(String language, TemplateStatus status) {
        return entityManager.createQuery(
                        "SELECT d FROM Document d WHERE d.language = :language AND d.status = :status ORDER BY d.name ASC",
                        Document.class)
                .setParameter("language", language)
                .setParameter("status", status)
                .getResultList();
    }

    @Override
    public Optional<Document> findByNameAndStatus(String name, TemplateStatus status) {
        try {
            Document document = entityManager.createQuery(
                            "SELECT d FROM Document d WHERE d.name = :name AND d.status = :status",
                            Document.class)
                    .setParameter("name", name)
                    .setParameter("status", status)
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
