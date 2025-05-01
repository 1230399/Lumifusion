package domain.valueObjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import org.mindrot.jbcrypt.BCrypt;

import java.util.regex.Pattern;

@Embeddable
public class Password {

    private static final int MIN_LENGTH = 8;
    private static final Pattern HAS_UPPERCASE = Pattern.compile("[A-Z]");
    private static final Pattern HAS_LOWERCASE = Pattern.compile("[a-z]");
    private static final Pattern HAS_NUMBER = Pattern.compile("\\d");
    private static final Pattern HAS_SPECIAL = Pattern.compile("[^A-Za-z0-9]");

    @Column(name = "password", nullable = false)
    private String hashedValue;


    public Password(String plainPassword) {
        if (!isValid(plainPassword)) {
            throw new IllegalArgumentException("Invalid password format");
        }
        // Hash da senha usando BCrypt
        this.hashedValue = hashPassword(plainPassword);
    }

    public Password() {
    }


    public boolean checkPassword(String plainPassword) {
        // Verifica se a senha fornecida corresponde ao hash armazenado
        return hashedValue != null && BCrypt.checkpw(plainPassword, hashedValue);
    }

    /**
     * Valida a senha conforme as regras de segurança:
     * - Pelo menos 8 caracteres
     * - Pelo menos uma letra maiúscula
     * - Pelo menos uma letra minúscula
     * - Pelo menos um número
     * - Pelo menos um character especial
     *
     * @param password a senha a ser validada
     * @return true se válida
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
     * Aplica hash na senha usando BCrypt
     *
     * @param plainPassword senha em texto plano
     * @return hash da senha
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