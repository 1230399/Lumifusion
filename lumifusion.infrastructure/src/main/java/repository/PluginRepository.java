package repository;

import domain.plugin.Plugin;
import domain.plugin.PluginType;
import persistenceFactory.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import repository.interfaces.Repository;
import utils.NotificationService;

import java.util.List;

/**
 * Repository for Plugin entities, providing CRUD operations and database queries.
 *
 * @author 1230744
 * @since 2025-06-09
 */
public class PluginRepository implements Repository<Plugin, Long> {
    private final EntityManager entityManager = JPAUtil.getEntityManager();

    /**
     * Finds a Plugin by its ID.
     *
     * @param id the plugin ID
     * @return the Plugin or null if not found
     */
    @Override
    public Plugin findById(Long id) {
        return entityManager.find(Plugin.class, id);
    }

    /**
     * Finds all Plugin entities.
     *
     * @return list of all plugins
     */
    @Override
    public List<Plugin> findAll() {
        return entityManager.createQuery("SELECT c FROM Plugin c", Plugin.class)
                .getResultList();
    }

    /**
     * Saves or updates a Plugin entity with transaction management.
     *
     * @param entity the Plugin to save
     */
    @Override
    public void save(Plugin entity) {
        try {
            entityManager.getTransaction().begin();
            if (entity.getId() == null) {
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

    public Plugin findByTypeAndVersion(PluginType type, String version) {
        try {
            Plugin plugin = entityManager.createQuery(
                            "SELECT p FROM Plugin p WHERE p.method = :type AND p.version = :version AND p.version IS NOT NULL",
                            Plugin.class)
                    .setParameter("type", type)
                    .setParameter("version", version)
                    .getSingleResult();
            return plugin;
        } catch (NoResultException e) {
            NotificationService.error("Plugin not found: " + type + " " + version);
            return null;
        }
    }

    public List<Plugin> findByType(PluginType pluginType) {
        try {
            return entityManager.createQuery(
                            "SELECT p FROM Plugin p WHERE p.method = :type",
                            Plugin.class)
                    .setParameter("type", pluginType)
                    .getResultList();
        } catch (Exception e) {
            NotificationService.error("Error finding plugins by type: " + e.getMessage());
            return null;
        }
    }
}
