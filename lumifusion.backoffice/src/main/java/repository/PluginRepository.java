package repository;

import domain.valueObjects.DSLVersion;
import factory.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import repository.interfaces.Repository;
import services.plugins.figureDSLAnalyser.Plugin;

import java.util.List;

public class PluginRepository implements Repository<Plugin, Long>, repository.interfaces.PluginRepository {
    private final EntityManager entityManager = JPAUtil.getEntityManager();

    @Override
    public Plugin findByDslVersion(DSLVersion version) {
        try {
            TypedQuery<Plugin> query = entityManager.createQuery(
                    "SELECT p FROM Plugin p WHERE p.dslVersion = :version", Plugin.class);
            query.setParameter("version", version);
            return query.getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    public boolean existsByDslVersion(DSLVersion version) {
        try {
            TypedQuery<Long> query = entityManager.createQuery(
                    "SELECT COUNT(p) FROM Plugin p WHERE p.dslVersion = :version", Long.class);
            query.setParameter("version", version);
            return query.getSingleResult() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public Plugin findById(Long id) {
        if (id == null) {
            return null;
        }
        try {
            return entityManager.find(Plugin.class, id);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public List<Plugin> findAll() {
        try {
            TypedQuery<Plugin> query = entityManager.createQuery(
                    "SELECT p FROM Plugin p", Plugin.class);
            List<Plugin> results = query.getResultList();
            return results;
        } catch (Exception e) {
            System.err.println("Error fetching plugins: " + e.getMessage());
            return List.of();
        }
    }

    @Override
    public void save(Plugin entity) {
        if (entity == null) {
            return;
        }

        try {
            entityManager.getTransaction().begin();

            if (entity.getId() == null) {
                // Novo plugin - persist
                entityManager.persist(entity);
            } else {
                // Plugin existente - merge
                entityManager.merge(entity);
            }

            entityManager.getTransaction().commit();
        } catch (Exception e) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            throw new RuntimeException("Erro ao salvar plugin: " + e.getMessage(), e);
        }
    }


    public List<Plugin> findByVersionRange(DSLVersion minVersion, DSLVersion maxVersion) {
        try {
            TypedQuery<Plugin> query = entityManager.createQuery(
                    "SELECT p FROM Plugin p WHERE p.dslVersion >= :minVersion AND p.dslVersion <= :maxVersion",
                    Plugin.class);
            query.setParameter("minVersion", minVersion);
            query.setParameter("maxVersion", maxVersion);
            return query.getResultList();
        } catch (Exception e) {
            return List.of();
        }
    }

}