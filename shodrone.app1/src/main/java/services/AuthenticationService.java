package services;

import domain.users.Role;
import domain.users.User;
import domain.valueObjects.Email;
import domain.valueObjects.Password;
import repository.UserRepository;
import utils.NotificationService;
import utils.UnauthorizedException;

import java.util.Optional;

/**
 * Authentication service that doesn't depend on EAPLI framework
 */
public class AuthenticationService {

    private final UserRepository userRepository;
    private User currentUser = null;

    public AuthenticationService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Authenticate a user with email and password
     *
     * @param email    user email
     * @param password user password
     * @return true if authentication was successful
     */
    public boolean authenticate(Email email, Password password) {
        Optional<User> userOptional = userRepository.findByEmail(email);

        if (userOptional.isPresent()) {
            User user = userOptional.get();

            if (!user.isActive()) {
                NotificationService.info("User is not active");
                return false; // User account is disabled
            }

            if (user.getPassword().matches(password.getValue())) {
                this.currentUser = user;
                return true;
            }else {
                NotificationService.info("Wrong password");
            }
        }
        NotificationService.info("User not found");

        return false;
    }

    /**
     * Check if user is authenticated
     *
     * @return true if user is authenticated
     */
    public boolean isAuthenticated() {
        return currentUser != null && currentUser.isActive();
    }

    /**
     * Get the currently authenticated user
     *
     * @return the authenticated user or null if no user is authenticated
     */
    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * Logout the current user
     */
    public void logout() {
        this.currentUser = null;
    }

    /**
     * Check if the current user has a specific role
     *
     * @param role the role to check
     * @return true if the user has the role
     * @throws UnauthorizedException if no user is authenticated
     */
    public boolean hasRole(Role role) throws UnauthorizedException {
        if (!isAuthenticated()) {
            throw new UnauthorizedException("No user is authenticated");
        }

        return currentUser.hasRole(role);
    }

    /**
     * Ensure the current user has the required role
     *
     * @param role the required role
     * @throws UnauthorizedException if the user doesn't have the required role
     */
    public void ensureAuthenticatedUserHasRole(Role role) throws UnauthorizedException {
        if (!isAuthenticated()) {
            throw new UnauthorizedException("No user is authenticated");
        }

        if (!currentUser.hasRole(role)) {
            throw new UnauthorizedException("User doesn't have the required role: " + role);
        }
    }
}