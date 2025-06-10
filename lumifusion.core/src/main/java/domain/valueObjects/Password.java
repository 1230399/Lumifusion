package domain.valueObjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import org.mindrot.jbcrypt.BCrypt;

import java.util.regex.Pattern;

/**
 * Value object representing a hashed password in the system.
 * This class handles password validation, hashing, and verification.
 * <p>
 * Password Requirements:
 * - Minimum length of 8 characters
 * - Must contain at least one uppercase letter
 * - Must contain at least one lowercase letter
 * - Must contain at least one number
 * - Must contain at least one special character
 * <p>
 * Security Features:
 * - Passwords are never stored in plain text
 * - Uses BCrypt for secure password hashing
 * - Includes password strength validation
 * - Implements secure password comparison
 * <p>
 * This is a JPA embeddable value object that can be embedded in other entities.
 */
@Embeddable
public class Password {

    /**
     * Minimum required length for passwords
     */
    private static final int MIN_LENGTH = 8;

    /**
     * Pattern to check for uppercase letters
     */
    private static final Pattern HAS_UPPERCASE = Pattern.compile("[A-Z]");

    /**
     * Pattern to check for lowercase letters
     */
    private static final Pattern HAS_LOWERCASE = Pattern.compile("[a-z]");

    /**
     * Pattern to check for numbers
     */
    private static final Pattern HAS_NUMBER = Pattern.compile("\\d");

    /**
     * Pattern to check for special characters
     */
    private static final Pattern HAS_SPECIAL = Pattern.compile("[^A-Za-z0-9]");

    /**
     * The hashed password value
     */
    @Column(name = "password", nullable = false)
    private String hashedValue;

    /**
     * Constructs a Password from a plain password string.
     *
     * @param plainPassword the plain password
     */
    public Password(String plainPassword) {
        if (!isValid(plainPassword)) {
            throw new IllegalArgumentException("Invalid password format");
        }
        // Hash da senha usando BCrypt
        this.hashedValue = hashPassword(plainPassword);
    }

    /**
     * Default constructor for JPA.
     */
    public Password() {
    }

    /**
     * Validates the password according to security rules:
     * - At least 8 characters
     * - At least one uppercase letter
     * - At least one lowercase letter
     * - At least one number
     * - At least one special character
     *
     * @param password the password to validate
     * @return true if valid
     */
    public static boolean isValid(String password) {
        if (password == null || password.length() < MIN_LENGTH) {
            return false;
        }

        boolean hasUppercase = HAS_UPPERCASE.matcher(password).find();
        boolean hasLowercase = HAS_LOWERCASE.matcher(password).find();
        boolean hasNumber = HAS_NUMBER.matcher(password).find();
        boolean hasSpecial = HAS_SPECIAL.matcher(password).find();

        return hasUppercase && hasLowercase && hasNumber && hasSpecial;
    }

    /**
     * Checks if the provided plain password matches the stored hash.
     *
     * @param plainPassword the plain password
     * @return true if matches, false otherwise
     */
    public boolean checkPassword(String plainPassword) {
        // Verifica se a senha fornecida corresponde ao hash armazenado
        return hashedValue != null && BCrypt.checkpw(plainPassword, hashedValue);
    }

    /**
     * Hashes the password using BCrypt.
     *
     * @param plainPassword the plain password
     * @return the hashed password
     */
    private String hashPassword(String plainPassword) {
        // Usando BCrypt para gerar hash seguro
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(12));
    }

    @Override
    public int hashCode() {
        // Hash code baseado apenas na referência
        return System.identityHashCode(this);
    }
}