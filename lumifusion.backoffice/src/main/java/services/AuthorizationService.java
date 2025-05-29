package services;

import domain.users.Role;
import domain.users.User;
import utils.UnauthorizedException;

/**
 * Service for user authorization and permission checks.
 */
public class AuthorizationService {

    private final AuthenticationService authenticationService;

    /**
     * Constructs the AuthorizationService.
     *
     * @param authenticationService the authentication service
     */
    public AuthorizationService(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    /**
     * Check if the current user has the required role.
     *
     * @param requiredRole the role required to perform an action
     * @return true if user has the required role
     */
    public boolean hasRole(Role requiredRole) {
        try {
            return authenticationService.hasRole(requiredRole);
        } catch (UnauthorizedException e) {
            return false;
        }
    }

    /**
     * Ensures that the current user has the required role to perform an action.
     *
     * @param requiredRole the role required to perform an action
     * @throws UnauthorizedException if user doesn't have the required role
     */
    public void ensurePermission(Role requiredRole) throws UnauthorizedException {
        authenticationService.ensureAuthenticatedUserHasRole(requiredRole);
    }

    /**
     * Get the currently authenticated user.
     *
     * @return the authenticated user
     * @throws UnauthorizedException if no user is authenticated
     */
    public User getAuthenticatedUser() throws UnauthorizedException {
        if (!authenticationService.isAuthenticated()) {
            throw new UnauthorizedException("No user is authenticated");
        }
        return authenticationService.getCurrentUser();
    }

    /**
     * Check if a user is authenticated.
     *
     * @return true if a user is authenticated
     */
    public boolean isAuthenticated() {
        return authenticationService.isAuthenticated();
    }
}