package controller;


import domain.users.Role;
import domain.users.User;
import domain.valueObjects.Email;
import domain.valueObjects.PhoneNumber;
import domainDTO.UserDTO;
import domainDTO.mapper.UserMapper;
import factory.DomainFactory;
import repository.UserRepository;
import utils.NotificationService;

import java.util.List;

public class UserManagementController {
    private final UserRepository userRepository;

    public UserManagementController() {
        this.userRepository = new UserRepository();
    }

    public List<UserDTO> getAllUsers() {
        return UserMapper.toDTOSet(userRepository.findAll());
    }

    public boolean createUser(String password, String email, String name, String surname, String phoneNumber, List<Role> roles) {
        try {
            if (userRepository.exists(new Email(email))) {
                NotificationService.error("Email already exists! " + email);
                return false;
            }
            User user = DomainFactory.createUser(password, email, name, surname, phoneNumber);
            if (user != null) {
                for (Role role : roles) {
                    user.addRole(role);
                }

                userRepository.add(user);
                return true;
            }
            return false;
        } catch (Exception e) {
            System.err.println("Error creating user: " + e.getMessage());
            return false;
        }

    }

    public User getUserById(Long userId) {
        for (User user : userRepository.findAll()) {
            if (user.getId().equals(userId)) {
                return user;
            }
        }
        return null;
    }

    public boolean enableUser(Long userId) {
        User user = getUserById(userId);
        if (user != null) {
            user.enable();
            userRepository.update(user);
            return true;
        }
        return false;
    }

    public boolean disableUser(Long userId) {
        User user = getUserById(userId);
        if (user != null) {
            if (user.hasRole(Role.ADMIN) && countActiveAdmins() <= 1) {
                throw new IllegalArgumentException("Cannot disable the last active administrator");
            }

            user.disable();
            userRepository.update(user);
            return true;
        }
        return false;
    }

    public boolean changeEmail(Long userId, String newEmail) {
        User user = getUserById(userId);
        if (user != null) {
            if (user.hasRole(Role.ADMIN) && countActiveAdmins() <= 1) {
                throw new IllegalArgumentException("Cannot disable the last active administrator");
            }

            user.setEmail(new Email(newEmail));
            userRepository.update(user);
            return true;
        }
        return false;
    }

    public boolean changePhone(Long userId, String newPhone) {
        User user = getUserById(userId);
        if (user != null) {
            if (user.hasRole(Role.ADMIN) && countActiveAdmins() <= 1) {
                throw new IllegalArgumentException("Cannot disable the last active administrator");
            }

            user.setPhoneNumber(new PhoneNumber(newPhone));
            userRepository.update(user);
            return true;
        }
        return false;
    }

    private int countActiveAdmins() {
        int count = 0;
        for (User user : userRepository.findAll()) {
            if (user.isEnabled() && user.hasRole(Role.ADMIN)) {
                count++;
            }
        }
        return count;
    }

    public List<UserDTO> filterByStatus(boolean b) {
        if (b){
            return getAllUsers().stream()
                    .filter(user -> user.isActive)
                    .toList();
        }
        else{
            return getAllUsers().stream()
                    .filter(user -> !user.isActive)
                    .toList();
        }
    }

    public List<UserDTO> filterByName(String nameFilter) {
        return getAllUsers().stream()
                        .filter(user -> user.name.getFullName().toLowerCase().contains(nameFilter))
                        .toList();
    }

    public List<UserDTO> filterByEmail(String emailFilter) {
        return getAllUsers().stream()
                        .filter(user -> user.email.getEmail().toLowerCase().contains(emailFilter))
                        .toList();
    }


    public List<UserDTO> filterByRole(Role selectedRole) {
        return getAllUsers().stream()
                .filter(userDTO -> userDTO.roles.contains(selectedRole)).toList();
    }

    public void deleteUser(String email) {
        userRepository.findByEmail(new Email(email)).ifPresent(userRepository::delete);
    }
}