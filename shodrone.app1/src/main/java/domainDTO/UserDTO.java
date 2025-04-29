package domainDTO;

import domain.users.Role;
import domain.valueObjects.Email;
import domain.valueObjects.Name;
import domain.valueObjects.Password;
import domain.valueObjects.PhoneNumber;


import java.util.HashSet;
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

    public UserDTO( Email email, Password password, Name name, PhoneNumber phoneNumber, boolean isActive) {
        this.email = email;
        this.password = password;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.isActive = isActive;
    }

    public void addRole(Role role) {
        roles.add(role);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Email getEmail() {
        return email;
    }

    public void setEmail(Email email) {
        this.email = email;
    }

    public Password getPassword() {
        return password;
    }

    public void setPassword(Password password) {
        this.password = password;
    }

    public Name getName() {
        return name;
    }

    public void setName(Name name) {
        this.name = name;
    }

    public PhoneNumber getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(PhoneNumber phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public Set<Role> getRoles() {
        return roles;
    }

    public void setRoles(Set<Role> roles) {
        this.roles = roles;
    }

    public boolean isActive() {
        return isActive;
    }
    public void setActive(boolean isActive) {
        this.isActive = isActive;
    }
}