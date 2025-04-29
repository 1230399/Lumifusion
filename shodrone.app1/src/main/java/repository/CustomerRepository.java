package repository;

import domain.costumer.Customer;
import domain.representative.Representative;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import utils.NotificationService;

import java.util.List;

public class CustomerRepository implements Repository<Customer, Long> {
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

    public Representative getRepresentativeById(Long cId, Long rId) {
        List<Representative> representatives = findById(cId).getRepresentatives();
        for (Representative r : representatives) {
            if (rId == r.getInternID()) {
                return r;
            }
        }
        return null;
    }
}
