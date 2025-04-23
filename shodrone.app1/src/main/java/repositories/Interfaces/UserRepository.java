package repositories.Interfaces;




import domain.Email;
import domain._Users_.User;

import java.util.List;
import java.util.Optional;

/**
 * The interface User repository.
 */
public interface UserRepository {
    /**
     * Adds a user to the repository
     *
     * @param user
     * @return the added user
     */
    User add(User user);

    /**
     * Finds a user by email
     *
     * @param email
     * @return Optional containing the user if found
     */
    Optional<User> findByEmail(Email email);

    /**
     * Returns all users
     *
     * @return list of all users
     */
    List<User> findAll();

    /**
     * Updates a user
     *
     * @param user
     * @return the updated user
     */
    User update(User user);

    /**
     * Checks if a user with the given email exists
     *
     * @param email
     * @return true if exists
     */
    boolean exists(Email email);
}
