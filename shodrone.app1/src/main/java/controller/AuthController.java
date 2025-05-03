package controller;

import domain.users.Role;
import domain.users.User;
import domain.valueObjects.Email;
import repository.UserRepository;
import services.AuthenticationService;
import services.AuthorizationService;
import services.UserSessionService;
import utils.UnauthorizedException;


public class AuthController {

    private final UserSessionService userSessionService;
    private final AuthorizationService authorizationService;
    private final AuthenticationService authenticationService;
    private final UserRepository userRepository;

    public AuthController() {
        this.userRepository = new UserRepository();
        this.authenticationService = new AuthenticationService(userRepository);
        this.authorizationService = new AuthorizationService(authenticationService);
        this.userSessionService = new UserSessionService(authenticationService, authorizationService);
    }

    /**
     * Login a user with email and password
     *
     * @param email         user email
     * @param plainPassword plain text password for authentication
     * @return true if login was successful
     */
    public boolean login(Email email, String plainPassword) {
        return authenticationService.authenticate(email, plainPassword);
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
     * Check if the current user has a specific role
     *
     * @param role the role to check
     * @return true if the user has the role
     */
    public boolean hasRole(Role role) {
        return authorizationService.hasRole(role);
    }

    /**
     * Ensure the current user has permission to perform an action
     *
     * @param roles the required role
     * @throws UnauthorizedException if the user doesn't have the required role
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

    public boolean emailExists(Email email) {
        return !userRepository.exists(email);
    }

    public boolean isActive(Email email) {
        if (emailExists(email)) {
            return false;
        }
        return userRepository.findByEmail(email).get().isActive();
    }
}