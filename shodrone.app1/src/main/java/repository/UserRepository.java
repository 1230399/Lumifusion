package repository;


import domain.users.User;
import domain.valueObjects.Email;
import jakarta.persistence.EntityManager;
import repository.interfaces.Repository;
import utils.NotificationService;

import java.util.List;
import java.util.Optional;

/**
 * The interface User repository.
 */
public class UserRepository implements Repository<User, Long> {

    private final EntityManager entityManager = JPAUtil.getEntityManager();


    @Override
    public void save(User entity) {
        add(entity);
    }

    @Override
    public User findById(Long aLong) {
        return entityManager.find(User.class, aLong);
    }

    @Override
    public List<User> findAll() {
        return entityManager.createQuery("SELECT u FROM User u", User.class)
                .getResultList();

    }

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

    public User add(User entity) {
        try {
            entityManager.getTransaction().begin();
            if (entity.getId() == null) {
                entityManager.persist(entity);
            } else {
                entity = entityManager.merge(entity);
            }
            entityManager.getTransaction().commit();
            return entity;
        } catch (Exception e) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            throw e;
        } finally {
            entityManager.clear();
        }
    }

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

    public boolean exists(Email email) {
        return findByEmail(email).isPresent();
    }
}
