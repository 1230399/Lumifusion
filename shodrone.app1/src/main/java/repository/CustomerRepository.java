package repository;

import domain.costumer.Customer;
import domain.representative.Representative;
import jakarta.persistence.EntityManager;
import repository.interfaces.Repository;
import utils.NotificationService;

import java.util.List;
import java.util.Optional;

public class CustomerRepository implements Repository<Customer, Long>, repository.interfaces.CustomerRepository {
    private final EntityManager entityManager = JPAUtil.getEntityManager();

    @Override
    public Customer findById(Long id) {
        return entityManager.find(Customer.class, id);
    }

    @Override
    public List<Customer> findAll() {
        return entityManager.createQuery("SELECT c FROM Customer c", Customer.class)
                .getResultList();
    }

    @Override
    public void save(Customer entity) {
        try {
            entityManager.getTransaction().begin();
            if (entity.getInternID() == null) {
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

    @Override
    public Representative getRepresentativeById(Long cId, Long rId) {
        List<Representative> representatives = findById(cId).getRepresentatives();
        for (Representative r : representatives) {
            if (rId == r.getInternID()) {
                return r;
            }
        }
        return null;
    }

    @Override
    public Customer findByVatNumber(String vatNumber) {
        try {
            entityManager.getTransaction().begin();
            return entityManager.find(Customer.class, Long.parseLong(vatNumber));
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
        }
        return null;
    }

    public void update(Customer c) {
        try {
            entityManager.getTransaction().begin();
            entityManager.merge(c);
            entityManager.getTransaction().commit();
            entityManager.clear();
        } catch (Exception e) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            NotificationService.error(e.getMessage());
        }
    }
}
