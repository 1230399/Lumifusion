package repository;

import domain.costumer.Customer;
import domain.representative.Representative;
import factory.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import repository.interfaces.Repository;
import utils.NotificationService;

import java.util.List;

/**
 * Repository for Customer entities, providing CRUD operations and queries by VAT and representative.
 */
public class CustomerRepository implements Repository<Customer, Long>, repository.interfaces.CustomerRepository {
    private final EntityManager entityManager = JPAUtil.getEntityManager();

    /**
     * Finds a Customer by its ID.
     *
     * @param id the customer ID
     * @return the Customer or null if not found
     */
    @Override
    public Customer findById(Long id) {
        return entityManager.find(Customer.class, id);
    }

    /**
     * Finds all Customer entities.
     *
     * @return list of all customers
     */
    @Override
    public List<Customer> findAll() {
        return entityManager.createQuery("SELECT c FROM Customer c", Customer.class)
                .getResultList();
    }

    /**
     * Saves or updates a Customer entity.
     *
     * @param entity the Customer to save
     */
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
        } catch (Exception e) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            NotificationService.error(e.getMessage());
        }
    }

    /**
     * Gets a representative by customer and representative ID.
     *
     * @param cId customer ID
     * @param rId representative ID
     * @return the Representative or null if not found
     */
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

    /**
     * Finds a Customer by VAT number.
     *
     * @param vatNumber the VAT number
     * @return the Customer or null if not found
     */
    @Override
    public Customer findByVatNumber(String vatNumber) {
        try {
            entityManager.getTransaction().begin();
            Customer c = entityManager.createQuery(
                            "SELECT c FROM Customer c WHERE c.vatNumber.vat = :vat",
                            Customer.class)
                    .setParameter("vat", vatNumber)
                    .getSingleResult();
            entityManager.getTransaction().commit();
            return c;
        } catch (NoResultException e) {
            NotificationService.error("Customer with VAT " + vatNumber + " not found");
            return null;
        } catch (Exception e) {
            if (entityManager.getTransaction().isActive())
                entityManager.getTransaction().rollback();
            NotificationService.error(e.getMessage());
            return null;
        }
    }

    /**
     * Updates a Customer entity.
     *
     * @param c the Customer to update
     */
    @Override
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
