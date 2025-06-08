package repository;

import domain.valueObjects.DSLVersion;
import factory.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import repository.interfaces.Repository;
import services.plugins.figureDSLAnalyser.Plugin;

import java.util.List;

/**
 * Repository implementation for managing Plugin entities in the persistence layer.
 * Provides CRUD operations and specialized queries for Plugin management.
 * <p>
 * This repository handles:
 * - Basic CRUD operations for Plugin entities
 * - Version-based plugin queries
 * - Version range queries
 * - Existence checks
 * <p>
 * All operations include proper transaction management and error handling.
 */
public class PluginRepository implements Repository<Plugin, Long>, repository.interfaces.PluginRepository {

    private final EntityManager entityManager = JPAUtil.getEntityManager();

    /**
     * Finds a plugin by its DSL version.
     *
     * @param version the DSL version to search for
     * @return the matching Plugin or null if not found
     */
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

    /**
     * Checks if a plugin exists for the specified DSL version.
     *
     * @param version the DSL version to check
     * @return true if a plugin exists for the version, false otherwise
     */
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

    /**
     * Finds a plugin by its unique identifier.
     *
     * @param id the plugin's unique identifier
     * @return the matching Plugin or null if not found
     */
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

    /**
     * Retrieves all plugins stored in the repository.
     *
     * @return list of all plugins, empty list if none found or error occurs
     */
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

    /**
     * Saves or updates a plugin in the repository.
     * Handles both new plugins (persist) and existing plugins (merge).
     *
     * @param entity the plugin to save
     * @throws RuntimeException if the save operation fails
     */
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

    /**
     * Finds all plugins with versions within the specified range (inclusive).
     *
     * @param minVersion the minimum DSL version (inclusive)
     * @param maxVersion the maximum DSL version (inclusive)
     * @return list of matching plugins, empty list if none found or error occurs
     */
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