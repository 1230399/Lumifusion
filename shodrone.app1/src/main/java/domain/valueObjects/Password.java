package domain.valueObjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.regex.Pattern;

@Embeddable
public class Password {

    private static final int MIN_LENGTH = 8;
    private static final Pattern HAS_UPPERCASE = Pattern.compile("[A-Z]");
    private static final Pattern HAS_LOWERCASE = Pattern.compile("[a-z]");
    private static final Pattern HAS_NUMBER = Pattern.compile("\\d");
    private static final Pattern HAS_SPECIAL = Pattern.compile("[^A-Za-z0-9]");

    @Column(name = "password", nullable = false)
    private String value;


    public Password(String value) {
        if (!isValid(value)) {
            throw new IllegalArgumentException("Invalid password format");
        }
        this.value = value;
    }


    public Password() {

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
     * Verifica se a senha fornecida corresponde à senha armazenada
     *
     * @param passwordToCheck a senha a ser verificada
     * @return true se as senhas corresponderem
     */
    public boolean matches(String passwordToCheck) {
        return this.value != null && this.value.equals(passwordToCheck);
    }

    /**
     * Retorna o valor da senha
     *
     * @return o valor da senha
     */
    public String getValue() {
        return value;
    }
}
