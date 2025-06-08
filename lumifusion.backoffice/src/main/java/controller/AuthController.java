package controller;

import domain.users.Role;
import domain.users.User;
import domain.valueObjects.Email;
import repository.UserRepository;
import services.AuthenticationService;
import services.AuthorizationService;
import services.UserSessionService;
import utils.UnauthorizedException;

/**
 * Controller responsible for handling authentication and authorization operations.
 * This class manages user authentication, login/logout operations, and role-based access control.
 * It coordinates between UserSessionService, AuthorizationService, and AuthenticationService
 * to provide a complete authentication and authorization solution.
 */
public class AuthController {

    private final UserSessionService userSessionService;
    private final AuthorizationService authorizationService;
    private final AuthenticationService authenticationService;
    private final UserRepository userRepository;

    /**
     * Initializes a new instance of the AuthController.
     * Sets up the required services and repositories for authentication and authorization.
     */
    public AuthController() {
        this.userRepository = new UserRepository();
        this.authenticationService = new AuthenticationService(userRepository);
        this.authorizationService = new AuthorizationService(authenticationService);
        this.userSessionService = new UserSessionService(authenticationService, authorizationService);
    }

    /**
     * Authenticates a user with their email and password.
     *
     * @param email         The user's email address used for authentication
     * @param plainPassword The user's password in plain text
     * @return true if authentication is successful, false otherwise
     */
    public boolean login(Email email, String plainPassword) {
        return authenticationService.authenticate(email, plainPassword);
    }

    /**
     * Logs out the currently authenticated user.
     * This will clear the current user session.
     */
    public void logout() {
        userSessionService.logout();
    }

    /**
     * Retrieves the currently authenticated user.
     *
     * @return The currently authenticated User object
     * @throws UnauthorizedException if no user is currently authenticated
     */
    public User getCurrentUser() throws UnauthorizedException {
        return userSessionService.getCurrentUser();
    }

    /**
     * Checks if the currently authenticated user has a specific role.
     *
     * @param role The Role to check for
     * @return true if the current user has the specified role, false otherwise
     */
    public boolean hasRole(Role role) {
        return authorizationService.hasRole(role);
    }

    /**
     * Verifies that the current user has at least one of the specified roles.
     * If no roles are specified, only authentication is checked.
     *
     * @param roles The roles to check for (varargs). The user must have at least one of these roles.
     * @throws UnauthorizedException if the user is not authenticated or lacks the required roles
     */
    public void ensurePermission(Role... roles) throws UnauthorizedException {
        if (!isAuthenticated()) {
            throw new UnauthorizedException("No user is authenticated");
        }

        if (roles.length == 0) {
            return; // No specific role required
        }

        for (Role role : roles) {
            if (authorizationService.hasRole(role)) {
                return; // User has at least one of the required roles
            }
        }

        throw new UnauthorizedException("User doesn't have any of the required roles");
    }

    /**
     * Checks if there is currently an authenticated user session.
     *
     * @return true if a user is authenticated, false otherwise
     */
    public boolean isAuthenticated() {
        return userSessionService.isAuthenticated();
    }

    /**
     * Checks if an email address exists in the system.
     *
     * @param email The email address to check
     * @return true if the email does not exist in the system, false if it exists
     */
    public boolean emailExists(Email email) {
        return !userRepository.exists(email);
    }

    /**
     * Checks if a user account associated with the given email is active.
     *
     * @param email The email address of the user to check
     * @return true if the user account exists and is active, false otherwise
     */
    public boolean isActive(Email email) {
        if (emailExists(email)) {
            return false;
        }
        return userRepository.findByEmail(email).get().isActive();
    }
}