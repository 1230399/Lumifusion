package repository;

import domain.showProposal.ProposalStatus;
import domain.showProposal.ShowProposal;
import factory.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import repository.interfaces.Repository;
import utils.NotificationService;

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

    @Override
    public List<ShowProposal> findByCustomerIdAndWaitingForAnswer(Long customerId) {
        String jpql = "SELECT sp FROM ShowProposal sp " +
                "WHERE sp.showRequest.customer.id = :customerId " +
                "AND sp.status = :status";

        return entityManager.createQuery(jpql, ShowProposal.class)
                .setParameter("customerId", customerId)
                .setParameter("status", ProposalStatus.SIMULATION_APPROVED)
                .getResultList();
    }

    @Override
    public List<ShowProposal> findByCustomerIdInProduction(Long customerId) {
        String jpql = "SELECT sp FROM ShowProposal sp " +
                "WHERE sp.showRequest.customer.id = :customerId " +
                "AND sp.status = :status";

        return entityManager.createQuery(jpql, ShowProposal.class)
                .setParameter("customerId", customerId)
                .setParameter("status", ProposalStatus.APPROVED)
                .getResultList();
    }

    public int getNextOrderNumberForYear(int year) {
        try {
            TypedQuery<Long> query = entityManager.createQuery(
                    "SELECT COUNT(sp) FROM ShowProposal sp WHERE FUNCTION('YEAR', sp.schedule.date) = :year", Long.class);
            query.setParameter("year", year);
            Long count = query.getSingleResult();
            return count.intValue() + 1;
        } catch (Exception e) {
            NotificationService.error("Erro ao contar ShowRequests do ano: " + e.getMessage());
            return 1;
        }
    }
}