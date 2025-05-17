package domainDTO;

import domain.users.Role;

import java.util.ArrayList;
import java.util.List;

/**
 * Data Transfer Object for User entity.
 */
public class UserDTO {
    public Long id;
    public String email;
    public String password;
    public String name;
    public String phoneNumber;
    public List<Role> roles = new ArrayList<>();
    public boolean isActive;

    /**
     * Constructs a UserDTO.
     *
     * @param email       the email
     * @param password    the password
     * @param name        the name
     * @param phoneNumber the phone number
     * @param isActive    whether the user is active
     */
    public UserDTO(Long id, String email, String password, String name, String phoneNumber, boolean isActive, List<Role> roles) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.isActive = isActive;
        this.roles = roles;
    }
}