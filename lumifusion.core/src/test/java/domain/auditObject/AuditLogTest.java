package domain.auditObject;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class AuditLogTest {


    @Test
    void ensureAuditLogObjectAreCorrectlyCreated() {
        String userEmail = "test@example.com";
        String action = "CREATE";
        String entityType = "User";
        String details = "Created new user account";

        AuditLog auditLog = new AuditLog(userEmail, action, entityType, details);

        assertNotNull(auditLog);
    }

    @Test
    void ensureTimestampIsWithinExpectedRange() {
        LocalDateTime expectedTime = LocalDateTime.of(2024, 1, 1, 12, 0);
        AuditLog auditLog = new AuditLog("test@example.com", "UPDATE", "Product", "Updated price");
        LocalDateTime testTime = LocalDateTime.of(2027, 1, 1, 13, 0);

        assertTrue(auditLog.getTimestamp().isAfter(expectedTime));
        assertTrue(auditLog.getTimestamp().isBefore(testTime));
    }

    @Test
    void ensureToStringReturnsCorrectFormat() {
        AuditLog auditLog = new AuditLog("user@test.com", "DELETE", "Document", "Deleted document #123");
        LocalDateTime timestamp = auditLog.getTimestamp();
        String expected = "[" + timestamp + "] user@test.com → DELETE Document: Deleted document #123";

        assertEquals(expected, auditLog.toString());
    }

    @Test
    void ensureToStringHandlesEmptyDetails() {
        AuditLog auditLog = new AuditLog("admin@test.com", "READ", "Report", "");
        LocalDateTime timestamp = auditLog.getTimestamp();
        String expected = "[" + timestamp + "] admin@test.com → READ Report: ";

        assertEquals(expected, auditLog.toString());
    }

}