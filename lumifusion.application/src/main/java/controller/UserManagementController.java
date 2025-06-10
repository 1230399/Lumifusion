package controller;


import domain.users.Role;
import domain.users.User;
import domain.valueObjects.Email;
import domain.valueObjects.PhoneNumber;
import domainDTO.UserDTO;
import domainDTO.mapper.UserMapper;
import factory.DomainFactory;
import repository.UserRepository;
import services.auditLog.ActionHistoryService;
import utils.NotificationService;

import java.util.List;

/**
 * Controller responsible for user management operations in the system.
 * This class handles:
 * - User creation and account management
 * - Role-based access management
 * - User profile updates
 * - Account status management (enable/disable)
 * <p>
 * All operations are logged through the ActionHistoryService for audit purposes.
 */
public class UserManagementController {
    private final UserRepository userRepository;
    private final ActionHistoryService actionHistoryService;

    /**
     * Constructs a new UserManagementController.
     * Initializes the user repository and action history service for logging.
     */
    public UserManagementController() {
        this.userRepository = new UserRepository();
        this.actionHistoryService = new ActionHistoryService();
    }

    /**
     * Creates a new user in the system.
     *
     * @param password  The user's password (will be hashed before storage)
     * @param email     The user's email address (used as username)
     * @param firstName The user's first name
     * @param lastName  The user's last name
     * @param phone     The user's contact phone number
     * @param roles     List of roles to assign to the user
     * @return true if user was successfully created, false otherwise
     */
    public boolean createUser(String password, String email, String firstName, String lastName, String phone, List<Role> roles) {
        try {
            // if boolean b = true, emails has to have domain
            boolean b = true;

            if (roles.size() == 1 && roles.get(0).equals(Role.CUSTOMER)) {
                b = false;
            }
            if (userRepository.exists(new Email(email, b))) {
                NotificationService.error("Email already exists! " + email);
                return false;
            }


            User user = DomainFactory.createUser(password, email, firstName, lastName, phone, b);
            if (user != null) {
                for (Role role : roles) {
                    user.addRole(role);
                }

                userRepository.save(user);
                actionHistoryService.logAction("CREATE", "SYSTEM USER", "User " + email + " created.");
                return true;
            }
            return false;
        } catch (Exception e) {
            NotificationService.error("Error creating user: " + e.getMessage());
            return false;
        }

    }

    /**
     * Retrieves all users registered in the system.
     *
     * @return A list of UserDTO objects representing all users
     */
    public List<UserDTO> getAllUsers() {
        return UserMapper.toDTOSet(userRepository.findAll());
    }

    public User getUserById(Long userId) {
        for (User user : userRepository.findAll()) {
            if (user.getId().equals(userId)) {
                return user;
            }
        }
        return null;
    }

    /**
     * Enables a user by their ID.
     *
     * @param userId the user ID
     * @return true if enabled, false otherwise
     */
    public boolean enableUser(Long userId) {
        User user = getUserById(userId);
        if (user != null) {
            user.enable();
            userRepository.update(user);
            return true;
        }
        return false;
    }

    /**
     * Disables a user by their ID.
     * Throws if trying to disable the last active admin.
     *
     * @param userId the user ID
     * @return true if disabled, false otherwise
     */
    public boolean disableUser(Long userId) {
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

    /**
     * Changes the email of a user.
     * Throws if trying to change the last admin's email.
     *
     * @param userId   the user ID
     * @param newEmail the new email
     * @return true if changed, false otherwise
     */
    public boolean changeEmail(Long userId, String newEmail) {
        User user = getUserById(userId);
        // if boolean b = true, emals has to have domain
        boolean b = true;
        if (user != null) {
            if (user.hasRole(Role.ADMIN) && countActiveAdmins() <= 1) {
                throw new IllegalArgumentException("Cannot disable the last active administrator");
            }

            // if user is customer, email don't need to have domain
            if (user.hasRole(Role.CUSTOMER)) {
                b = false;
            }

            user.changeEmail(new Email(newEmail, b));
            userRepository.update(user);
            return true;
        }
        return false;
    }

    /**
     * Changes the phone number of a user.
     * Throws if trying to change the last admin's phone.
     *
     * @param userId   the user ID
     * @param newPhone the new phone number
     * @return true if changed, false otherwise
     */
    public boolean changePhone(Long userId, String newPhone) {
        User user = getUserById(userId);
        if (user != null) {
            if (user.hasRole(Role.ADMIN) && countActiveAdmins() <= 1) {
                throw new IllegalArgumentException("Cannot disable the last active administrator");
            }

            user.changePhoneNumber(new PhoneNumber(newPhone));
            userRepository.update(user);
            return true;
        }
        return false;
    }

    private int countActiveAdmins() {
        int count = 0;
        for (User user : userRepository.findAll()) {
            if (user.isActive() && user.hasRole(Role.ADMIN)) {
                count++;
            }
        }
        return count;
    }

    public List<UserDTO> filterByStatus(boolean b) {
        if (b) {
            return getAllUsers().stream()
                    .filter(user -> user.isActive)
                    .toList();
        } else {
            return getAllUsers().stream()
                    .filter(user -> !user.isActive)
                    .toList();
        }
    }

    public List<UserDTO> filterByName(String nameFilter) {
        return getAllUsers().stream()
                .filter(user -> user.name.toLowerCase().contains(nameFilter))
                .toList();
    }

    public List<UserDTO> filterByEmail(String emailFilter) {
        return getAllUsers().stream()
                .filter(user -> user.email.toLowerCase().contains(emailFilter))
                .toList();
    }


    public List<UserDTO> filterByRole(Role selectedRole) {
        return getAllUsers().stream()
                .filter(userDTO -> userDTO.roles.contains(selectedRole)).toList();
    }

    /**
     * Deletes a user account from the system.
     *
     * @param email The email address of the user to delete
     */
    public void deleteUser(String email) {
        userRepository.findByEmail(new Email(email)).ifPresent(userRepository::delete);
    }
}