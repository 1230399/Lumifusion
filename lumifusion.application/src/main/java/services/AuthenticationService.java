package services;

import domain.users.Role;
import domain.users.User;
import domain.valueObjects.Email;
import repository.UserRepository;
import utils.UnauthorizedException;

import java.util.Optional;

/**
 * Service for user authentication and session management.
 */
public class AuthenticationService {

    private final UserRepository userRepository;
    private User currentUser = null;

    /**
     * Constructs the AuthenticationService.
     *
     * @param userRepository the user repository
     */
    public AuthenticationService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Authenticate a user with email and password.
     *
     * @param email         user email
     * @param plainPassword plain text password for authentication
     * @return true if authentication was successful
     */
    public boolean authenticate(Email email, String plainPassword) {
        Optional<User> userOptional = userRepository.findByEmail(email);

        if (userOptional.isPresent()) {
            User user = userOptional.get();

            if (!user.isActive()) {
                //NotificationService.error("User is not active");
                return false;
            }

            if (user.getPassword().checkPassword(plainPassword)) {
                this.currentUser = user;
                return true;
            } else {
                //NotificationService.info("Wrong password");
            }
        }

        return false;
    }

    /**
     * Check if user is authenticated.
     *
     * @return true if user is authenticated
     */
    public boolean isAuthenticated() {
        return currentUser != null && currentUser.isActive();
    }

    /**
     * Get the currently authenticated user.
     *
     * @return the authenticated user or null if no user is authenticated
     */
    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * Logout the current user.
     */
    public void logout() {
        this.currentUser = null;
    }

    /**
     * Check if the current user has a specific role.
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
     * Ensure the current user has the required role.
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