package domain.representative;

import domain.valueObjects.Email;
import domain.valueObjects.Name;
import domain.valueObjects.PhoneNumber;
import jakarta.persistence.*;

@Entity
public class Representative {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long internID;
    @Column(nullable = false)
    private Name name;
    @Column(nullable = false)
    private Position position;
    @Column(nullable = false)
    private Email email;
    @Column(nullable = false)
    private PhoneNumber phoneNumber;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Status active;

    public Representative() {
    }

    public Representative(Name name, Position position, Email email, PhoneNumber phoneNumber) {
        this.name = name;
        this.position = position;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.active = Status.ACTIVE;
    }

    public void disableEmployee() {
        this.active = Status.DISSMISSED;
    }

    public void changeEmail(Email email) {
        this.email = email;
    }

    public void changePhoneNumber(PhoneNumber phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public Long getInternID() {
        return internID;
    }

    public Email getEmail() {
        return email;
    }

    public Name getName() {
        return name;
    }

    public Position getPosition() {
        return position;
    }

    public PhoneNumber getPhoneNumber() {
        return phoneNumber;
    }

    public Status isActive() {
        return active;
    }

    @Override
    public String toString() {
        return "Representative{" +
                "internID=" + internID +
                ", name=" + name +
                ", position=" + position +
                ", email=" + email +
                ", phoneNumber=" + phoneNumber +
                ", active=" + active +
                '}';
    }
}
