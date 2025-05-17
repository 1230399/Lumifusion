package domain.valueObjects;

import org.junit.Test;

import static org.junit.Assert.*;

public class EmailTest {


    // Creating an Email object with a valid email address
    @Test
    public void test_valid_email_creation() {
        String validEmail = "user@example.com";
        Email email = new Email(validEmail, false);
        Email email1 = new Email();

        assertEquals(validEmail, email.getEmail());
        assertEquals("example.com", email.getDomain());
        assertNull(email1.toString());
    }

    // Creating an Email object with a valid company domain email when fromDomain is true
    @Test
    public void test_valid_company_domain_email() {
        String companyEmail = "user@shodrone.com";
        Email email = new Email(companyEmail, true);

        assertEquals(companyEmail, email.getEmail());
        assertEquals("shodrone.com", email.getDomain());
    }

    // Creating an Email with null value throws IllegalArgumentException
    @Test
    public void test_null_email_throws_exception() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Email(null, false)
        );

        assertEquals("Email cannot be null or empty.", exception.getMessage());
    }

    // Creating an Email with empty string throws IllegalArgumentException
    @Test
    public void test_empty_email_throws_exception() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Email("  ", false)
        );

        assertEquals("Email cannot be null or empty.", exception.getMessage());
    }

    // Creating an Email with invalid format throws IllegalArgumentException
    @Test
    public void test_invalid_email_format_throws_exception() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Email("invalid-email", false)
        );

        assertEquals("Invalid email format.", exception.getMessage());
    }

    @Test
    public void test_non_company_domain_email_throws_exception() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Email("user@otherdomain.com", true)
        );

        assertEquals("Email must use the company domain: shodrone.com.", exception.getMessage());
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
         *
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