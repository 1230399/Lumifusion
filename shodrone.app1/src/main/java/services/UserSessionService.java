package services;

import domain.users.User;
import domain.valueObjects.Email;
import domain.valueObjects.Password;
import utils.UnauthorizedException;

/**
 * Service to manage user sessions (custom implementation without EAPLI)
 */
public class UserSessionService {

    private final AuthenticationService authenticationService;
    private final AuthorizationService authorizationService;

    public UserSessionService(AuthenticationService authenticationService, AuthorizationService authorizationService) {
        this.authenticationService = authenticationService;
        this.authorizationService = authorizationService;
    }

    /**
     * Login a user with email and password
     *
     * @param email    user email
     * @param password user password
     * @return true if login was successful
     */
    public boolean login(Email email, Password password) {
        return authenticationService.authenticate(email, password);
    }

    /**
     * Logout the current user
     */
    public void logout() {
        authenticationService.logout();
    }

    /**
     * Get the currently authenticated user
     *
     * @return the authenticated user
     * @throws UnauthorizedException if no user is authenticated
     */
    public User getCurrentUser() throws UnauthorizedException {
        return authorizationService.getAuthenticatedUser();
    }

    /**
     * Check if a user is authenticated
     *
     * @return true if a user is authenticated
     */
    public boolean isAuthenticated() {
        return authorizationService.isAuthenticated();
    }
}