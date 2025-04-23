package domain.representative;

import domain.valueObjects.Email;
import domain.valueObjects.Name;
import domain.valueObjects.PhoneNumber;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import utils.NotificationService;

@Entity
public class Representative {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long internID;

    private Name name;
    private Position position;
    private Email email;
    private PhoneNumber phoneNumber;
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

}
