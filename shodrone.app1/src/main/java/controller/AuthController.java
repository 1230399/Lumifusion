package controller;

import domain.users.Role;
import domain.users.User;
import domain.valueObjects.Email;
import domain.valueObjects.Password;
import repository.UserRepository;
import services.AuthenticationService;
import services.AuthorizationService;
import utils.UnauthorizedException;
import services.UserSessionService;

/**
 * Controller for authentication and authorization operations
 */
public class AuthController {

    private final UserSessionService userSessionService;
    private final AuthorizationService authorizationService;

    public AuthController(UserRepository repo) {
        AuthenticationService authenticationService = new AuthenticationService(repo);
        this.authorizationService = new AuthorizationService(authenticationService);
        this.userSessionService = new UserSessionService(authenticationService, authorizationService);
    }

    /**
     * Login a user with email and password
     *
     * @param email    user email
     * @param password user password
     * @return true if login was successful
     */
    public boolean login(Email email, Password password) {
        return userSessionService.login(email, password);
    }

    /**
     * Logout the current user
     */
    public void logout() {
        userSessionService.logout();
    }

    /**
     * Get the currently authenticated user
     *
     * @return the authenticated user
     * @throws UnauthorizedException if no user is authenticated
     */
    public User getCurrentUser() throws UnauthorizedException {
        return userSessionService.getCurrentUser();
    }

    /**
     * Check if the current user has any of the specified roles
     *
     * @param roles the roles to check
     * @return true if the user has at least one of the roles
     */
    public boolean hasRole(Role... roles) {
        for (Role role : roles) {
            if (authorizationService.hasRole(role)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Ensure the current user has permission to perform an action
     * Checks if the user has any of the specified roles
     *
     * @param roles the required roles (any of them)
     * @throws UnauthorizedException if the user doesn't have any of the required roles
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
     * Check if a user is authenticated
     *
     * @return true if a user is authenticated
     */
    public boolean isAuthenticated() {
        return userSessionService.isAuthenticated();
    }
}