package domainDTO;

import domain.users.Role;
import domain.valueObjects.Email;
import domain.valueObjects.Name;
import domain.valueObjects.Password;
import domain.valueObjects.PhoneNumber;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class UserDTO {
    public Long id;
    public Email email;
    public Password password;
    public Name name;
    public PhoneNumber phoneNumber;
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


    // Getters obrigatórios para o JavaFX PropertyValueFactory
    public boolean isIsActive() {
        return isActive;
    }

    public String getEmail() {
        return email.getEmail();
    }

    public String getPhoneNumber() {
        return phoneNumber.toString();
    }

    public List<Role> getRoles() {
        return roles.stream().toList();
    }

    public String getName() {
        return name != null ? name.getFullName() : "";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setRoles(Set<Role> roles) {
        this.roles = roles;
    }
}