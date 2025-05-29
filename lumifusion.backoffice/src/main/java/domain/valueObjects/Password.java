package domain.valueObjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import org.mindrot.jbcrypt.BCrypt;

import java.util.regex.Pattern;

/**
 * Value object representing a hashed password.
 */
@Embeddable
public class Password {

    private static final int MIN_LENGTH = 8;
    private static final Pattern HAS_UPPERCASE = Pattern.compile("[A-Z]");
    private static final Pattern HAS_LOWERCASE = Pattern.compile("[a-z]");
    private static final Pattern HAS_NUMBER = Pattern.compile("\\d");
    private static final Pattern HAS_SPECIAL = Pattern.compile("[^A-Za-z0-9]");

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