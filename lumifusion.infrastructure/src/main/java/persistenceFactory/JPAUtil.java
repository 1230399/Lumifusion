package persistenceFactory;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Utility class for obtaining JPA EntityManager instances.
 */
public class JPAUtil {

    private static final EntityManagerFactory FACTORY = Persistence.createEntityManagerFactory("lumifusion");

    /**
     * Gets a new EntityManager instance.
     *
     * @return the EntityManager
     */
    public static EntityManager getEntityManager() {
        return FACTORY.createEntityManager();
    }
}