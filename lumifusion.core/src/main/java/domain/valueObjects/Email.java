package domain.valueObjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Value object representing an email address in the system.
 * This class encapsulates email validation and domain-specific rules.
 * <p>
 * Features:
 * - Email format validation
 * - Optional domain enforcement for staff emails
 * - Special handling for customer emails (no domain requirements)
 * - Company domain validation (@shodrone.com)
 * <p>
 * This is a JPA embeddable value object that can be embedded in other entities.
 */
@Embeddable
public class Email {
    /**
     * The local part of the email address
     */
    @Column
    private String email;

    /**
     * The domain part of the email address
     */
    @Column
    private String domain;

    /**
     * The company's official email domain
     */
    private static final String COMPANY_DOMAIN = "shodrone.com";


    /**
     * Constructs an Email with validation and optional domain check.
     *
     * @param email         The complete email address
     * @param requireDomain Whether to enforce company domain rules
     * @throws IllegalArgumentException if email format is invalid or domain rules are violated
     */
    public Email(String email, boolean fromDomain) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be null or empty.");
        }

        if (!isValidEmailFormat(email)) {
            throw new IllegalArgumentException("Invalid email format.");
        }

        String extractedDomain = extractDomain(email);
        if (fromDomain && !COMPANY_DOMAIN.equals(extractedDomain)) {
            throw new IllegalArgumentException("Email must use the company domain: " + COMPANY_DOMAIN + ".");
        }

        this.email = email;
        this.domain = extractedDomain;
    }

    /**
     * Protected constructor for JPA.
     */
    protected Email() {
        this.email = null;
        this.domain = null;
    }

    /**
     * Constructs an Email with validation.
     *
     * @param email the email address
     */
    public Email(String email) {
        this(email, false);
    }

    /**
     * Validates if the provided email string matches a basic email format.
     * The format requires one or more alphanumeric characters (including '+', '_', '.', and '-'),
     * followed by an '@' symbol and one or more characters for the domain part.
     *
     * @param email the email address to validate
     * @return true if the email matches the expected format, false otherwise
     */
    private boolean isValidEmailFormat(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }

    /**
     * Extracts the domain part from the given email address.
     * <p>
     * For example, given "user@example.com", this method returns "example.com".
     * </p>
     *
     * @param email the email address from which to extract the domain
     * @return the domain part of the email address
     * @throws StringIndexOutOfBoundsException if the email does not contain '@'
     */
    private String extractDomain(String email) {
        return email.substring(email.indexOf('@') + 1);
    }

    /**
     * Gets the email address.
     *
     * @return the email
     */
    public String getEmail() {
        return email;
    }

    /**
     * Gets the domain part of the email.
     *
     * @return the domain
     */
    public String getDomain() {
        return domain;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Email emailObj = (Email) o;
        return Objects.equals(email, emailObj.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(email);
    }

    @Override
    public String toString() {
        return email;
    }
}