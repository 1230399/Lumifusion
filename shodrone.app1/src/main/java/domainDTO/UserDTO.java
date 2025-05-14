package domainDTO;

import domain.users.Role;
import domain.valueObjects.Email;
import domain.valueObjects.Name;
import domain.valueObjects.Password;
import domain.valueObjects.PhoneNumber;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Data Transfer Object for User entity.
 */
public class UserDTO {
    public Long id;
    public Email email;
    public Password password;
    public Name name;
    public PhoneNumber phoneNumber;
    public Set<Role> roles = new HashSet<>();
    public boolean isActive;

    /**
     * Default constructor.
     */
    public UserDTO() {
    }

    /**
     * Constructs a UserDTO.
     *
     * @param email       the email
     * @param password    the password
     * @param name        the name
     * @param phoneNumber the phone number
     * @param isActive    whether the user is active
     */
    public UserDTO(Email email, Password password, Name name, PhoneNumber phoneNumber, boolean isActive) {
        this.email = email;
        this.password = password;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.isActive = isActive;
    }

    /**
     * Gets whether the user is active (for JavaFX PropertyValueFactory).
     *
     * @return true if active
     */
    public boolean isIsActive() {
        return isActive;
    }

    /**
     * Gets the email as a string.
     *
     * @return the email
     */
    public String getEmail() {
        return email.getEmail();
    }

    /**
     * Gets the phone number as a string.
     *
     * @return the phone number
     */
    public String getPhoneNumber() {
        return phoneNumber.toString();
    }

    /**
     * Gets the roles as a list.
     *
     * @return the list of roles
     */
    public List<Role> getRoles() {
        return roles.stream().toList();
    }

    /**
     * Gets the full name as a string.
     *
     * @return the name
     */
    public String getName() {
        return name != null ? name.getFullName() : "";
    }

    /**
     * Gets the user ID.
     *
     * @return the ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the user ID.
     *
     * @param id the ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Sets the roles.
     *
     * @param roles the set of roles
     */
    public void setRoles(Set<Role> roles) {
        this.roles = roles;
    }
}