package domain.representative;

import domain.valueObjects.Email;
import domain.valueObjects.Name;
import domain.valueObjects.PhoneNumber;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RepresentativeTest {

    @Test
    void disableEmployee() {
        Representative representative = new Representative(
            new Name("John", "Doe"),
            new Position("Manager"),
            new Email("john.doe@example.com"),
            new PhoneNumber("123456789")
        );

        assertTrue(representative.isActive());
        representative.disableEmployee();
        assertFalse(representative.isActive());
    }

    @Test
    void changeEmail() {
        Representative representative = new Representative(
            new Name("John", "Doe"),
            new Position("Manager"),
            new Email("john.doe@example.com"),
            new PhoneNumber("123456789")
        );

        boolean result = representative.changeEmail("new.email@example.com");
        assertTrue(result);
        assertEquals("new.email@example.com", representative.getEmail().toString());

        result = representative.changeEmail("invalid-email");
        assertFalse(result);
    }

    @Test
    void changePhoneNumber() {
        Representative representative = new Representative(
            new Name("John", "Doe"),
            new Position("Manager"),
            new Email("john.doe@example.com"),
            new PhoneNumber("123456789")
        );

        boolean result = representative.changePhoneNumber("987654321");
        assertTrue(result);
        assertEquals("+351 987654321", representative.getPhoneNumber().toString());

        result = representative.changePhoneNumber("invalid-phone");
        assertFalse(result);
    }

    @Test
    void getInternID() {
        Representative representative = new Representative(
            new Name("John", "Doe"),
            new Position("Manager"),
            new Email("john.doe@example.com"),
            new PhoneNumber("123456789")
        );

        assertNull(representative.getInternID()); // Assuming ID is null before persistence
    }

    @Test
    void getName() {
        Name name = new Name("John", "Doe");
        Representative representative = new Representative(
            name,
            new Position("Manager"),
            new Email("john.doe@example.com"),
            new PhoneNumber("123456789")
        );

        assertEquals(name, representative.getName());
    }

    @Test
    void getPosition() {
        Position position = new Position("Manager");
        Representative representative = new Representative(
            new Name("John", "Doe"),
            position,
            new Email("john.doe@example.com"),
            new PhoneNumber("123456789")
        );

        assertEquals(position, representative.getPosition());
    }

    @Test
    void getEmail() {
        Email email = new Email("john.doe@example.com");
        Representative representative = new Representative(
            new Name("John", "Doe"),
            new Position("Manager"),
            email,
            new PhoneNumber("123456789")
        );

        assertEquals(email, representative.getEmail());
    }

    @Test
    void getPhoneNumber() {
        PhoneNumber phoneNumber = new PhoneNumber("123456789");
        Representative representative = new Representative(
            new Name("John", "Doe"),
            new Position("Manager"),
            new Email("john.doe@example.com"),
            phoneNumber
        );

        assertEquals(phoneNumber, representative.getPhoneNumber());
    }

    @Test
    void isActive() {
        Representative representative = new Representative(
            new Name("John", "Doe"),
            new Position("Manager"),
            new Email("john.doe@example.com"),
            new PhoneNumber("123456789")
        );

        assertTrue(representative.isActive());
        representative.disableEmployee();
        assertFalse(representative.isActive());
    }
}