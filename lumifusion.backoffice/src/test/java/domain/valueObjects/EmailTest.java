package domain.valueObjects;

import org.junit.Test;

import static org.junit.Assert.*;

public class EmailTest {


    @Test
    public void ensure_valid_email_is_accepted() {
        Email email = new Email("john@example.com");
        assertEquals("john@example.com", email.getEmail());
    }

    @Test
    public void ensure_invalid_email_format_throws_exception() {
        assertThrows(IllegalArgumentException.class, () -> new Email("invalid-email"));
    }

    @Test
    public void ensure_null_or_empty_email_throws_exception() {
        assertThrows(IllegalArgumentException.class, () -> new Email(null));
        assertThrows(IllegalArgumentException.class, () -> new Email(""));
    }

    @Test
    public void ensure_domain_validation_fails_if_not_company_domain() {
        assertThrows(IllegalArgumentException.class, () -> new Email("john@gmail.com", true));
    }

    @Test
    public void ensure_company_domain_email_is_accepted() {
        Email email = new Email("john@shodrone.com", true);
        assertEquals("shodrone.com", email.getDomain());
    }

    @Test
    public void ensure_equals_compares_by_value() {
        Email e1 = new Email("john@shodrone.com");
        Email e2 = new Email("john@shodrone.com");
        assertEquals(e1, e2);
    }

    @Test
    public void ensure_equals_compares_by_domain() {
        Email e1 = new Email("john@shodrone.com");
        Email e2 = new Email("john@shodrone.com");
        assertEquals(e1, e2);
    }

    @Test
    public void ensure_hash_compares_by_value_and_domain() {
        Email e1 = new Email("john@shodrone.com");
        Email e2 = new Email("john@shodrone.com");
        assertEquals(e1.hashCode(), e2.hashCode());
    }


    @Test
    public void test_valid_email_with_subdomain() {
        String emailWithSubdomain = "user@sub.example.com";
        Email email = new Email(emailWithSubdomain, false);

        assertEquals(emailWithSubdomain, email.getEmail());
        assertEquals("sub.example.com", email.getDomain());
    }

    @Test
    public void test_valid_email_with_plus_symbol() {
        String emailWithPlus = "user+tag@example.com";
        Email email = new Email(emailWithPlus, false);

        assertEquals(emailWithPlus, email.getEmail());
        assertEquals("example.com", email.getDomain());
    }

    @Test
    public void test_valid_email_with_numbers() {
        String emailWithNumbers = "user123@example.com";
        Email email = new Email(emailWithNumbers, false);

        assertEquals(emailWithNumbers, email.getEmail());
        assertEquals("example.com", email.getDomain());
    }

    @Test
    public void test_valid_email_with_dots_in_local_part() {
        String emailWithDots = "user.name@example.com";
        Email email = new Email(emailWithDots, false);

        assertEquals(emailWithDots, email.getEmail());
        assertEquals("example.com", email.getDomain());
    }

    /**
     * Tests creating an email with a company domain is working.
     */
    @Test
    public void test_creating_email_with_domain() {
        String email = "user1@shodrone.com";
        Email email1 = new Email(email, true);
        assertEquals(email, email1.getEmail());
        assertEquals("shodrone.com", email1.getDomain());
    }

    /**
     * Tests that creating an email with a non-company domain fails when domain restriction is enforced.
     * Verifies that attempting to create an Email instance with a non-company domain
     * (e.g., gmail.com) throws an IllegalArgumentException when the fromDomain flag is true.
     */
    @Test
    public void test_creating_email_with_domain_fail() {

        String nonCompanyEmail = "user@gmail.com";
        boolean fromDomain = true;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Email(nonCompanyEmail, fromDomain)
        );

        assertTrue(exception.getMessage().contains("Email must use the company domain"));

    }
}