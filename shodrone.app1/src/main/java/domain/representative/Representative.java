package domain.representative;

import domain.valueObjects.Email;
import domain.valueObjects.Name;
import domain.valueObjects.PhoneNumber;
import jakarta.persistence.*;
import utils.NotificationService;

/**
 * Entity representing a customer representative.
 */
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

    /**
     * Default constructor for JPA.
     */
    public Representative() {
    }

    /**
     * Constructs a Representative with all fields.
     *
     * @param name        the name
     * @param position    the position
     * @param email       the email
     * @param phoneNumber the phone number
     */
    public Representative(Name name, Position position, Email email, PhoneNumber phoneNumber) {
        try {
            if (name == null || position == null || email == null || phoneNumber == null) {
                throw new IllegalArgumentException("All fields are required.");
            }
            this.name = name;
            this.position = position;
            this.email = email;
            this.phoneNumber = phoneNumber;
            this.active = Status.ACTIVE;
        }catch (Exception e) {
            NotificationService.error("Error creating representative "+ e.getMessage());
        }
    }

    /**
     * Disables (dismisses) the representative.
     */
    public void disableEmployee() {
        this.active = Status.DISSMISSED;
    }

    /**
     * Changes the email of the representative.
     *
     * @param email the new email
     */
    public void changeEmail(Email email) {
        this.email = email;
    }

    /**
     * Changes the phone number of the representative.
     *
     * @param phoneNumber the new phone number
     */
    public void changePhoneNumber(PhoneNumber phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    /**
     * Gets the internal ID.
     *
     * @return the internal ID
     */
    public Long getInternID() {
        return internID;
    }

    /**
     * Gets the email.
     *
     * @return the email
     */
    public Email getEmail() {
        return email;
    }

    /**
     * Gets the name.
     *
     * @return the name
     */
    public Name getName() {
        return name;
    }

    /**
     * Gets the position.
     *
     * @return the position
     */
    public Position getPosition() {
        return position;
    }

    /**
     * Gets the phone number.
     *
     * @return the phone number
     */
    public PhoneNumber getPhoneNumber() {
        return phoneNumber;
    }

    /**
     * Gets the status of the representative.
     *
     * @return the status
     */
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
