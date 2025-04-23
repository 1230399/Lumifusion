package domain.representative;

import domain.valueObjects.Email;
import domain.valueObjects.Name;
import domain.valueObjects.PhoneNumber;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long internID;

    private Name name;
    private Position position;
    private Email email;
    private PhoneNumber phoneNumber;

    public Employee() {
    }

    public Employee(String firstName, String lastName, String position, String email, int phoneNumber) {
        this.name = new Name(firstName, lastName);
        this.position = new Position(position);
        this.email = new Email(email);
        this.phoneNumber = new PhoneNumber(phoneNumber);
    }
}
