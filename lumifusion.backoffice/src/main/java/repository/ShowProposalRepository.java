package repository;

import domain.showProposal.ShowProposal;
import domain.showRequest.ShowRequest;
import factory.JPAUtil;
import jakarta.persistence.EntityManager;
import repository.interfaces.Repository;

import java.util.List;

/**
 * Repository for managing Show Proposal persistence using JPA.
 * Provides CRUD operations and custom queries.
 */
public class ShowProposalRepository implements Repository<ShowProposal, Long>, repository.interfaces.ShowProposalRepository {

    private final EntityManager entityManager = JPAUtil.getEntityManager();


    @Override
    public ShowProposal findById(Long id) {
        return entityManager.find(ShowProposal.class, id);
    }

    @Override
    public List<ShowProposal> findAll() {
        String jpql = "SELECT sp FROM ShowProposal sp";
        return entityManager.createQuery(jpql, ShowProposal.class).getResultList();
    }

    @Override
    public void save(ShowProposal proposal) {
        try {
            entityManager.getTransaction().begin();
            entityManager.merge(proposal);
            entityManager.getTransaction().commit();
        } catch (Exception e) {
            entityManager.getTransaction().rollback();
            throw e;
        }
    }

    @Override
    public List<ShowProposal> findByCustomerId(Long customerId) {
        String jpql = "SELECT sp FROM ShowProposal sp WHERE sp.showRequest.customer.id = :customerId";
        return entityManager.createQuery(jpql, ShowProposal.class)
                .setParameter("customerId", customerId)
                .getResultList();
    }

    public boolean existsByShowRequest(ShowRequest request) {
        for (ShowProposal s : findAll()) {
            if (s.getShowRequest().equals(request)) {
                return true;
            }
        }
        return false;
    }
}