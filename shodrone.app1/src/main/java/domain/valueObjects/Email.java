package domain.valueObjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Value object representing an email address.
 */
@Embeddable
public class Email {
    @Column
    private final String email;
    @Column
    private final String domain;
    private static final String COMPANY_DOMAIN = "shodrone.com";

    /**
     * Protected constructor for JPA.
     */
    protected Email() {
        this.email = null;
        this.domain = null;
    }

    /**
     * Constructs an Email with validation and optional domain check.
     *
     * @param email      the email address
     * @param fromDomain if true, must be a company email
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
     * Constructs an Email with validation.
     *
     * @param email the email address
     */
    public Email(String email) {
        this(email, false);
    }

    private boolean isValidEmailFormat(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }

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