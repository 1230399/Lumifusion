package domain.valueObjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public class Email {
    @Column
    private final String email;
    @Column
    private final String domain;
    private static final String COMPANY_DOMAIN = "shodrone.com";

    protected Email() {
        this.email = null;
        this.domain = null;
    }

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

    public Email(String email) {
        this(email, false);
    }

    private boolean isValidEmailFormat(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }

    private String extractDomain(String email) {
        return email.substring(email.indexOf('@') + 1);
    }

    public String getEmail() {
        return email;
    }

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