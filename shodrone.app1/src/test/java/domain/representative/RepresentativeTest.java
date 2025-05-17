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
                new Email("john.doe@example.com", false),
                new PhoneNumber("123456789")
        );

        assertSame(representative.isActive(), Status.ACTIVE);
        representative.disableEmployee();
        assertNotSame(representative.isActive(), Status.ACTIVE);
    }

    @Test
    void changeEmail() {
        Representative representative = new Representative(
                new Name("John", "Doe"),
                new Position("Manager"),
                new Email("john.doe@example.com", false),
                new PhoneNumber("123456789")
        );

        representative.changeEmail(new Email("new.email@example.com", false));
        assertEquals("new.email@example.com", representative.getEmail().toString());

        assertThrows(IllegalArgumentException.class, () -> {
            representative.changeEmail(new Email("invalid-email", false));
        });
    }

    @Test
    void changePhoneNumber() {
        Representative representative = new Representative(
                new Name("John", "Doe"),
                new Position("Manager"),
                new Email("john.doe@example.com", false),
                new PhoneNumber("123456789")
        );

        representative.changePhoneNumber(new PhoneNumber("987654321"));
        assertEquals("+351 987654321", representative.getPhoneNumber().toString());

        assertThrows(IllegalArgumentException.class, () -> {
            representative.changePhoneNumber(new PhoneNumber("invalid-phone"));
        });
    }

    @Test
    void getInternID() {
        Representative representative = new Representative(
                new Name("John", "Doe"),
                new Position("Manager"),
                new Email("john.doe@example.com", false),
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
                new Email("john.doe@example.com", false),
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
                new Email("john.doe@example.com", false),
                new PhoneNumber("123456789")
        );

        assertEquals(position, representative.getPosition());
    }

    @Test
    void getEmail() {
        Email email = new Email("john.doe@example.com", false);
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
                new Email("john.doe@example.com", false),
                phoneNumber
        );

        assertEquals(phoneNumber, representative.getPhoneNumber());
    }

    @Test
    void isActive() {
        Representative representative = new Representative(
                new Name("John", "Doe"),
                new Position("Manager"),
                new Email("john.doe@example.com", false),
                new PhoneNumber("123456789")
        );

        assertTrue(representative.isActive() == Status.ACTIVE);
        representative.disableEmployee();
        assertFalse(representative.isActive() == Status.ACTIVE);
    }
}