package services;

import domain.users.User;
import domain.valueObjects.Email;
import utils.UnauthorizedException;

/**
 * Service for managing the current user session.
 */
public class UserSessionService {

    private final AuthenticationService authenticationService;
    private final AuthorizationService authorizationService;

    /**
     * Constructs the UserSessionService.
     *
     * @param authenticationService the authentication service
     * @param authorizationService  the authorization service
     */
    public UserSessionService(AuthenticationService authenticationService, AuthorizationService authorizationService) {
        this.authenticationService = authenticationService;
        this.authorizationService = authorizationService;
    }

    /**
     * Login a user with email and password.
     *
     * @param email         user email
     * @param plainPassword plain text password for authentication
     * @return true if login was successful
     */
    public boolean login(Email email, String plainPassword) {
        return authenticationService.authenticate(email, plainPassword);
    }

    /**
     * Logout the current user.
     */
    public void logout() {
        authenticationService.logout();
    }

    /**
     * Get the currently authenticated user.
     *
     * @return the authenticated user
     * @throws UnauthorizedException if no user is authenticated
     */
    public User getCurrentUser() throws UnauthorizedException {
        return authorizationService.getAuthenticatedUser();
    }

    /**
     * Check if a user is authenticated.
     *
     * @return true if a user is authenticated
     */
    public boolean isAuthenticated() {
        return authorizationService.isAuthenticated();
    }
}