package dto;

import domain.Email;
import domain.Name;
import domain.Password;
import domain.PhoneNumber;
import domain._Users_.Role;
import lombok.Setter;


import java.util.HashSet;
import java.util.Set;

public class UserDTO {
    @Setter
    public Long id;
    public Email email;
    public Password password;
    public Name name;
    public PhoneNumber phoneNumber;
    @Setter
    public Set<Role> roles = new HashSet<>();
    public boolean isActive;

    public UserDTO() {
    }

    public UserDTO(Email email, Password password, Name name, PhoneNumber phoneNumber, boolean isActive) {
        this.email = email;
        this.password = password;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.isActive = isActive;
    }

    public void addRole(Role role) {
        roles.add(role);
    }

}