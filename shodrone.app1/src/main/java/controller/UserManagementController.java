package controller;


import domain.users.Role;
import domain.users.User;
import domainDTO.UserDTO;
import domainDTO.mapper.UserMapper;
import repository.UserRepository;

import java.util.List;

public class UserManagementController {
    private final UserRepository userRepository;

    public UserManagementController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<UserDTO> getAllUsers() {
        return UserMapper.toDTOSet(userRepository.findAll());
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


    private int countActiveAdmins() {
        int count = 0;
        for (User user : userRepository.findAll()) {
            if (user.isEnabled() && user.hasRole(Role.ADMIN)) {
                count++;
            }
        }
        return count;
    }
}