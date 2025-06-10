package domain.auditObject;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Represents an audit log entry that records a specific action performed by a user
 * within the system.
 *
 * <p>
 * Each {@code AuditLog} contains metadata about the action, including:
 * <ul>
 *     <li>The email of the user who performed the action</li>
 *     <li>The type of action (e.g., "CREATE", "UPDATE")</li>
 *     <li>The type of entity affected</li>
 *     <li>Additional details about the operation</li>
 *     <li>A timestamp of when the action occurred</li>
 * </ul>
 * </p>
 *
 * <p>
 * This entity is mapped to a database table using JPA and is typically persisted
 * by services that track and monitor user activity for security, traceability,
 * and auditing purposes.
 * </p>
 */
@Entity
public class AuditLog {

    /**
     * Primary key identifier for the audit log entry.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    /**
     * Email of the user who performed the action.
     */
    @Column(nullable = false)
    private String userEmail;

    /**
     * Type of action performed (e.g., "CREATE", "UPDATE", "DELETE").
     */
    @Column(nullable = false)
    private String action;

    /**
     * Type of entity affected by the action (e.g., "Customer", "Drone").
     */
    @Column(nullable = false)
    private String entityType;

    /**
     * Detailed description of the action performed.
     */
    @Column(columnDefinition = "TEXT", nullable = false)
    private String details;

    /**
     * Timestamp when the action occurred.
     */
    @Column(nullable = false)
    private LocalDateTime timestamp;

    /**
     * Default no-argument constructor required by JPA.
     */
    public AuditLog() {
    }

    /**
     * Constructs a new {@code AuditLog} entry with the given parameters.
     * The {@code timestamp} is automatically set to the current date and time.
     *
     * @param userEmail  the email of the user who performed the action
     * @param action     the type of action (e.g., "CREATE", "DELETE")
     * @param entityType the type of entity affected (e.g., "Customer")
     * @param details    additional descriptive details about the action
     */
    public AuditLog(String userEmail, String action, String entityType, String details) {
        this.userEmail = userEmail;
        this.action = action;
        this.entityType = entityType;
        this.details = details;
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Returns the timestamp of when the action occurred.
     *
     * @return the {@code LocalDateTime} of the audit entry
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /**
     * Returns a formatted string representation of the audit log entry.
     * Format: [timestamp] userEmail → action entityType: details
     *
     * @return a human-readable string describing the audit log
     */
    @Override
    public String toString() {
        return "[" + timestamp + "] " + userEmail + " → " + action + " " + entityType + ": " + details;
    }
}
