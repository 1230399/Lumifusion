package controllers;



import domain._Users_.Role;
import domain._Users_.User;
import dto.UserDTO;
import mapper.UserMapper;
import repositories.Interfaces.UserRepository;
import services.AuthenticationService;
import services.AuthorizationService;

import java.util.List;

public class UserManagementController {
    private final UserRepository userRepository;
    private final AuthenticationService authenticationService;
    private final AuthorizationService authorizationService;

    public UserManagementController(UserRepository userRepository,
                                  AuthenticationService authenticationService,
                                  AuthorizationService authorizationService) {
        this.userRepository = userRepository;
        this.authenticationService = authenticationService;
        this.authorizationService = authorizationService;
    }


    public boolean isAuthorizedForUserManagement() {
        User currentUser = authenticationService.getCurrentUser();
        return currentUser == null || authorizationService.hasPermission(currentUser, "USER_MANAGEMENT");
    }


    public List<UserDTO> getAllUsers() {
        if (isAuthorizedForUserManagement()) {
            throw new SecurityException("Not authorized to list users");
        }

        return UserMapper.toDTOSet(userRepository.findAll());
    }


    public User getUserById(Long userId) {
        if (isAuthorizedForUserManagement()) {
            throw new SecurityException("Not authorized to view user details");
        }


        for (User user : userRepository.findAll()) {
            if (user.getId().equals(userId)) {
                return user;
            }
        }
        return null;
    }


    public boolean enableUser(Long userId) {
        if (isAuthorizedForUserManagement()) {
            throw new SecurityException("Not authorized to enable users");
        }

        User user = getUserById(userId);
        if (user != null) {
            user.enable();
            userRepository.update(user);
            return true;
        }
        return false;
    }


    public boolean disableUser(Long userId) {
        if (isAuthorizedForUserManagement()) {
            throw new SecurityException("Not authorized to disable users");
        }

        User currentUser = authenticationService.getCurrentUser();

        if (currentUser.getId().equals(userId)) {
            throw new IllegalArgumentException("You cannot disable your own account");
        }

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