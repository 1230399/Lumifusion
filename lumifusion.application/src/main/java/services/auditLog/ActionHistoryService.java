package services.auditLog;

import controller.AuthController;
import domain.auditObject.AuditLog;
import persistenceFactory.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import utils.NotificationService;
import utils.UnauthorizedException;

import java.util.List;

/**
 * Service responsible for logging and retrieving user actions (audit logs) in the system.
 * <p>
 * This service records meaningful user interactions with the system for auditing purposes,
 * such as entity modifications, creations, deletions, or simulations. All logs include the
 * user's email, action performed, entity type affected, and a description of the operation.
 * </p>
 *
 * <p>
 * Audit logs are stored in the database using JPA. This class manages its own EntityManager
 * and transactions manually.
 * </p>
 *
 * <p>
 * Typical usage:
 * <pre>{@code
 * ActionHistoryService service = new ActionHistoryService();
 * service.logAction("CREATE", "Customer", "Registered new customer: ACME Inc.");
 * }</pre>
 * </p>
 */
public class ActionHistoryService {
    /**
     * Logs a new action performed by the currently authenticated user.
     * <p>
     * If the user is not authenticated, the action is still logged but with email "none".
     * This method handles its own transaction and ensures rollback on failure.
     * </p>
     *
     * @param action     the type of action performed (e.g., "CREATE", "UPDATE", "DELETE")
     * @param entityType the type of entity affected by the action (e.g., "Customer", "Drone")
     * @param details    a textual description of what happened
     */
    public void logAction(String action, String entityType, String details) {
        EntityManager entityManager = JPAUtil.getEntityManager();
        EntityTransaction tx = entityManager.getTransaction();

        String email;
        try {
            email = AuthController.getCurrentUser().getEmail().getEmail();
        } catch (UnauthorizedException a) {
            email = "none";
        }

        try {
            tx.begin();
            AuditLog log = new AuditLog(email, action, entityType, details);
            entityManager.persist(log);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            NotificationService.error("Error registering action: " + e.getMessage());
        } finally {
            entityManager.close();
        }
    }

    /**
     * Retrieves all audit logs stored in the system, ordered from most recent to oldest.
     *
     * @return a list of {@link AuditLog} entries sorted by timestamp descending
     */
    public List<AuditLog> findAll() {
        EntityManager entityManager = JPAUtil.getEntityManager();
        List<AuditLog> result = entityManager
                .createQuery("SELECT a FROM AuditLog a ORDER BY a.timestamp DESC", AuditLog.class)
                .getResultList();
        entityManager.close();
        return result;
    }
}
