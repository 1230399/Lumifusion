package repository;


import domain.users.User;
import domain.valueObjects.Email;
import persistenceFactory.JPAUtil;
import jakarta.persistence.EntityManager;
import repository.interfaces.Repository;
import utils.NotificationService;

import java.util.List;
import java.util.Optional;

/**
 * Repository for User entities, providing CRUD operations and queries by email.
 */
public class UserRepository implements Repository<User, Long> {

    private final EntityManager entityManager = JPAUtil.getEntityManager();

    /**
     * Saves or updates a User entity.
     *
     * @param entity the User to save
     */
    @Override
    public void save(User entity) {
        try {
            entityManager.getTransaction().begin();
            if (entity.getId() == null) {
                entityManager.persist(entity);
            } else {
                entityManager.merge(entity);
            }
            entityManager.getTransaction().commit();
        } catch (Exception e) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            throw e;
        } finally {
            entityManager.clear();
        }
    }

    /**
     * Finds a User by its ID.
     *
     * @param aLong the user ID
     * @return the User or null if not found
     */
    @Override
    public User findById(Long aLong) {
        return entityManager.find(User.class, aLong);
    }

    /**
     * Finds all User entities.
     *
     * @return list of all users
     */
    @Override
    public List<User> findAll() {
        return entityManager.createQuery("SELECT u FROM User u", User.class)
                .getResultList();

    }

    /**
     * Finds a User by email.
     *
     * @param email the email value object
     * @return an Optional containing the User if found, or empty
     */
    public Optional<User> findByEmail(Email email) {
        try {
            return entityManager.createQuery("SELECT u FROM User u WHERE u.email = :email", User.class)
                    .setParameter("email", email)
                    .getResultList()
                    .stream()
                    .findFirst();
        } catch (Exception e) {
            entityManager.clear();
            NotificationService.error("Error finding user by email: " + e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Updates a User entity.
     *
     * @param user the User to update
     * @return the updated User
     */
    public User update(User user) {
        try {
            entityManager.getTransaction().begin();
            user = entityManager.merge(user);
            entityManager.getTransaction().commit();
            return user;
        } catch (Exception e) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            throw e;
        } finally {
            entityManager.clear();
        }
    }

    /**
     * Deletes a User entity.
     *
     * @param user the User to delete
     * @return true if deleted, false otherwise
     */
    public boolean delete(User user) {
        try {
            entityManager.getTransaction().begin();
            entityManager.remove(user);
            entityManager.getTransaction().commit();
            return true;
        } catch (Exception e) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            return false;
        } finally {
            entityManager.clear();
        }
    }

    /**
     * Checks if a User exists by email.
     *
     * @param email the email value object
     * @return true if exists, false otherwise
     */
    public boolean exists(Email email) {
        return findByEmail(email).isPresent();
    }
}
