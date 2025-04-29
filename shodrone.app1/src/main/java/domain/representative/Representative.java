package domain.representative;

import domain.valueObjects.Email;
import domain.valueObjects.Name;
import domain.valueObjects.PhoneNumber;
import jakarta.persistence.*;
import utils.NotificationService;

@Entity
public class Representative {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long internID;
    @Column
    private Name name;
    @Column
    private Position position;
    @Column
    private Email email;
    @Column
    private PhoneNumber phoneNumber;
    @Column
    private boolean active;

    public Representative() {
    }

    public Representative(String firstName, String lastName, String position, String email, String phoneNumber) {
        try {
            this.name = new Name(firstName, lastName);
            this.position = new Position(position);
            this.email = new Email(email);
            this.phoneNumber = new PhoneNumber(phoneNumber);
            this.active = true;
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
        }
    }

    public void disableEmployee() {
        this.active = false;
    }

    public boolean changeEmail(String email) {
        try {
            this.email = new Email(email);
            return true;
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
            return false;
        }
    }

    public boolean changePhoneNumber(String phoneNumber) {
        try {
            this.phoneNumber = new PhoneNumber(phoneNumber);
            return true;
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
            return false;
        }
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

    public boolean isActive() {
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
