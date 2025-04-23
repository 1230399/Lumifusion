package domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.regex.Pattern;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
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


    public Password(String encodedPassword, boolean preEncoded) {
        if (preEncoded) {
            this.value = encodedPassword;
        } else {
            if (!isValid(encodedPassword)) {
                throw new IllegalArgumentException("Invalid password format");
            }
            this.value = encodedPassword;
        }
    }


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
}