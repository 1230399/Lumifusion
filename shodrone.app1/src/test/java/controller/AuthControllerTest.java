package controller;

import domain.users.Role;
import domain.users.User;
import domain.valueObjects.Email;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import utils.UnauthorizedException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;


class AuthControllerTest {

    @BeforeEach
    void setUp() {
        UserManagementController userManagementController = new UserManagementController();
        userManagementController.createUser("validPassword123!", "validUser@shodrone.com", "John", "Doe", "123456789", List.of(Role.ADMIN));

    }

    @AfterEach
    void tearDown() {
        UserManagementController userManagementController = new UserManagementController();
        userManagementController.deleteUser("validUser@shodrone.com");
    }

    @Test
    void testLoginWithValidCredentials() {
        AuthController authController = new AuthController();

        assertTrue(authController.login(new Email("validUser@shodrone.com",true), "validPassword123!"));
    }

    @Test
    void testLoginWithInvalidCredentials() {
        AuthController authController = new AuthController();
        assertFalse(authController.login(new Email("invalidUser@shodrone.com", true), "invalidPassword@"));
    }

    @Test
    void testLoginWithEmptyCredentials() {
        AuthController authController = new AuthController();
        assertFalse(authController.login(new Email("ssk@shodrone.com", true), ""));
    }

    @Test
    void testLoginWithNullCredentials() {
        AuthController authController = new AuthController();
        assertFalse(authController.login(null, null));
    }

    @Test
    void testLogoutSuccess() {
        AuthController authController = new AuthController();
        authController.login(new Email("validUser@shodrone.com", true), "validPassword123!");
        boolean b;
        b = authController.isAuthenticated();
        assertTrue(b);

        authController.logout();
        b = authController.isAuthenticated();
        assertFalse(b);
    }

    @Test
    void testLogoutWithoutLogin() {
        AuthController authController = new AuthController();
        authController.login(new Email("validUser@shodrone.com", true), "validPassword123!");
        boolean b;
        b = authController.isAuthenticated();
        assertTrue(b);

        b = authController.isAuthenticated();
        assertTrue(b);
    }


    @Test
    void testEnsurePermissionWithNoRoles() throws UnauthorizedException {
        AuthController authController = new AuthController();
        authController.login(new Email("validUser@shodrone.com", true), "validPassword123!");

        authController.ensurePermission();
    }

    @Test
    void testEnsurePermissionWithValidRole() throws UnauthorizedException {
        AuthController authController = new AuthController();
        authController.login(new Email("validUser@shodrone.com", true), "validPassword123!");

        authController.ensurePermission(Role.ADMIN);
    }

    @Test
    void testEnsurePermissionWithMultipleValidRoles() throws UnauthorizedException {
        AuthController authController = new AuthController();
        authController.login(new Email("validUser@shodrone.com", true), "validPassword123!");

        authController.ensurePermission(Role.ADMIN, Role.ADMIN);
    }

    @Test
    void testEnsurePermissionWhenNotAuthenticated() {
        AuthController authController = new AuthController();

        try {
            authController.ensurePermission(Role.ADMIN);
        } catch (UnauthorizedException e) {
            assertTrue(e.getMessage().contains("No user is authenticated"));
        }
    }

    @Test
    void testEnsurePermissionWithInvalidRole() {
        AuthController authController = new AuthController();
        authController.login(new Email("validUser@shodrone.com", true), "validPassword123!");

        try {
            authController.ensurePermission(Role.CUSTOMER);
        } catch (UnauthorizedException e) {
            assertTrue(e.getMessage().contains("User doesn't have any of the required roles"));
        }
    }

    @Test
    void testGetCurrentUserWhenAuthenticated() throws UnauthorizedException {
        AuthController authController = new AuthController();
        authController.login(new Email("validUser@shodrone.com", true), "validPassword123!");

        User currentUser = authController.getCurrentUser();
        assertEquals("validUser@shodrone.com", currentUser.getEmail().toString());
    }

    @Test
    void testGetCurrentUserWhenNotAuthenticated() {
        AuthController authController = new AuthController();

        try {
            authController.getCurrentUser();
        } catch (UnauthorizedException e) {
            assertTrue(e.getMessage().contains("No user is authenticated"));
        }
    }

    @Test
    void testHasRoleWhenAuthenticated() {
        AuthController authController = new AuthController();
        authController.login(new Email("validUser@shodrone.com", true), "validPassword123!");

        assertTrue(authController.hasRole(Role.ADMIN));
        assertFalse(authController.hasRole(Role.CUSTOMER));
    }

    @Test
    void testHasRoleWhenNotAuthenticated() {
        AuthController authController = new AuthController();
        assertFalse(authController.hasRole(Role.ADMIN));
    }

    @Test
    void testEnsurePermissionWithMultipleInvalidRoles() {
        AuthController authController = new AuthController();
        authController.login(new Email("validUser@shodrone.com", true), "validPassword123!");

        try {
            authController.ensurePermission(Role.CUSTOMER, Role.DRONE_TECH);
            fail("Should throw UnauthorizedException");
        } catch (UnauthorizedException e) {
            assertTrue(e.getMessage().contains("User doesn't have any of the required roles"));
        }
    }


    @Test
    void testMultipleLoginAttempts() {
        AuthController authController = new AuthController();
        assertTrue(authController.login(new Email("validUser@shodrone.com", true), "validPassword123!"));
        authController.logout();
        assertTrue(authController.login(new Email("validUser@shodrone.com", true), "validPassword123!"));
    }

    @Test
    void testLogoutWhenNotAuthenticated() {
        AuthController authController = new AuthController();
        authController.logout();
        assertFalse(authController.isAuthenticated());
    }

    @Test
    void testMultipleLogoutAttempts() {
        AuthController authController = new AuthController();
        authController.login(new Email("validUser@shodrone.com", true), "validPassword123!");
        authController.logout();
        authController.logout();
        assertFalse(authController.isAuthenticated());
    }

    @Test
    void testHasRoleWithMultipleRoleChecks() {
        AuthController authController = new AuthController();
        authController.login(new Email("validUser@shodrone.com", true), "validPassword123!");

        assertTrue(authController.hasRole(Role.ADMIN));
        assertFalse(authController.hasRole(Role.CUSTOMER));
        assertFalse(authController.hasRole(Role.DRONE_TECH));
    }

    @Test
    void testEnsurePermissionAfterLogout() {
        AuthController authController = new AuthController();
        authController.login(new Email("validUser@shodrone.com", true), "validPassword123!");
        authController.logout();

        try {
            authController.ensurePermission(Role.ADMIN);
            fail("Should throw UnauthorizedException");
        } catch (UnauthorizedException e) {
            assertTrue(e.getMessage().contains("No user is authenticated"));
        }
    }

    @Test
    void testGetCurrentUserAfterLogout() {
        AuthController authController = new AuthController();
        authController.login(new Email("validUser@shodrone.com", true), "validPassword123!");
        authController.logout();

        try {
            authController.getCurrentUser();
            fail("Should throw UnauthorizedException");
        } catch (UnauthorizedException e) {
            assertTrue(e.getMessage().contains("No user is authenticated"));
        }
    }
}
