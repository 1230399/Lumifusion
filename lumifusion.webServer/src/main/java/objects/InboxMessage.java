package objects;

/**
 * InboxMessage class representing a message in the user's inbox.
 * This class encapsulates the basic structure of a message with a subject and body.
 */
public class InboxMessage {
    /**
     * The subject line of the message
     */
    public String subject;
    /**
     * The main content/body of the message
     */
    public String body;

    /**
     * Constructs a new InboxMessage with the specified subject and body.
     *
     * @param subject The subject line of the message
     * @param body    The main content of the message
     */
    public InboxMessage(String subject, String body) {
        this.subject = subject;
        this.body = body;
    }
}