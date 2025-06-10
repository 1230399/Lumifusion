package domain.users;

import domain.valueObjects.Email;
import domain.valueObjects.Name;
import domain.valueObjects.Password;
import domain.valueObjects.PhoneNumber;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

/**
 * Entity representing a user in the system.
 * This class encapsulates all user-related information including personal details,
 * authentication credentials, roles, and account status.
 * <p>
 * Users can have multiple roles and their account can be enabled or disabled.
 * The email address serves as the username for authentication purposes.
 * Passwords are stored in hashed form for security.
 * <p>
 * This is a JPA entity that maps to the "users" table in the database.
 */
@Entity
@Table(name = "users")
public class User {
    /**
     * Unique identifier for the user
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * User's email address, used as username for authentication.
     * Must be unique in the system.
     */
    @Column
    private Email email;

    /**
     * User's password, stored in hashed form.
     * Never stored or transmitted in plain text.
     */
    @Column
    private Password password;

    /**
     * User's full name, combining first and last name.
     * Used for display and identification purposes.
     */
    @Column
    private Name name;

    /**
     * User's contact phone number.
     * Used for system notifications and contact purposes.
     */
    @Column
    private PhoneNumber phoneNumber;

    /**
     * Set of roles assigned to the user.
     * Roles determine the user's permissions in the system.
     * Loaded eagerly to ensure roles are always available.
     */
    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "role")
    private Set<Role> roles = new HashSet<>();

    /**
     * Flag indicating whether the user account is active.
     * Disabled accounts cannot log in or perform operations.
     */
    @Column(nullable = false)
    private boolean enabled = true;

    /**
     * Constructs a new User with all required fields.
     * The user account is enabled by default and starts with no roles assigned.
     *
     * @param email       the user's email address
     * @param password    the user's password
     * @param name        the user's full name
     * @param phoneNumber the user's phone number
     */
    public User(Email email, Password password, Name name, PhoneNumber phoneNumber) {
        if (email == null || password == null || name == null || phoneNumber == null) {
            throw new IllegalArgumentException("All fields are required.");
        }
        this.email = email;
        this.password = password;
        this.name = name;
        this.phoneNumber = phoneNumber;
    }

    /**
     * Default constructor for JPA.
     */
    public User() {

    }

    /**
     * Add a role to the user.
     *
     * @param role the role to add
     */
    public void addRole(Role role) {
        this.roles.add(role);
    }

    /**
     * Remove a role from the user.
     *
     * @param role the role to remove
     */
    public void removeRole(Role role) {
        this.roles.remove(role);
    }

    /**
     * Check if the user has a specific role.
     *
     * @param role the role to check
     * @return true if the user has the role
     */
    public boolean hasRole(Role role) {
        return this.roles.contains(role);
    }

    /**
     * Enable the user account.
     */
    public void enable() {
        this.enabled = true;
    }

    /**
     * Disable the user account.
     */
    public void disable() {
        this.enabled = false;
    }

    /**
     * Check if the user is active.
     *
     * @return true if the user is enabled
     */
    public boolean isActive() {
        return this.enabled;
    }

    public Long getId() {
        return id;
    }


    public Email getEmail() {
        return email;
    }

    public void changeEmail(Email email) {
        this.email = email;
    }

    public Password getPassword() {
        return password;
    }


    public Name getName() {
        return name;
    }


    public PhoneNumber getPhoneNumber() {
        return phoneNumber;
    }


    public Set<Role> getRoles() {
        return roles;
    }


    public boolean isEnabled() {
        return enabled;
    }


    public void changePhoneNumber(PhoneNumber phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return email.equals(user.email);
    }

    @Override
    public int hashCode() {
        return email.hashCode();
    }


}