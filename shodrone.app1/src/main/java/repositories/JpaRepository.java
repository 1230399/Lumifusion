package repositories;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.transaction.Transactional;

import java.io.Serializable;
import java.lang.reflect.ParameterizedType;

@Transactional
public abstract class JpaRepository<T, ID extends Serializable> {

    private EntityManagerFactory emFactory;

    protected abstract String persistenceUnitName();

    protected EntityManager entityManager() {
        if (emFactory == null || !emFactory.isOpen()) {
            emFactory = Persistence.createEntityManagerFactory(persistenceUnitName());
        }
        return emFactory.createEntityManager();
    }

    protected Class<T> entityClass() {
        @SuppressWarnings("unchecked")
        Class<T> result = (Class<T>) ((ParameterizedType) getClass()
                .getGenericSuperclass()).getActualTypeArguments()[0];
        return result;
    }

    public T add(T entity) {
        EntityManager em = entityManager();
        try {
            em.getTransaction().begin();
            em.persist(entity);
            em.getTransaction().commit();
            return entity;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public T update(T entity) {
        EntityManager em = entityManager();
        T result;
        try {
            em.getTransaction().begin();
            result = em.merge(entity);
            em.getTransaction().commit();
            return result;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

}