package configuration;

import domain.Email;
import domain.Password;
import domain._Users_.User;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import repositories.Interfaces.UserRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class CustomAuthenticationManager implements AuthenticationManager {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomAuthenticationManager(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String email = authentication.getName();
        String password = authentication.getCredentials().toString();

        Optional<User> userOptional = userRepository.findByEmail(new Email(email));

        if (userOptional.isEmpty()) {
            throw new BadCredentialsException("Invalid email or password");
        }

        User user = userOptional.get();

        if (!user.isEnabled()) {
            throw new BadCredentialsException("User account is disabled");
        }

        Password userPassword = user.getPassword();
        if (!passwordEncoder.matches(password, userPassword.getValue())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        List<SimpleGrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.name()))
                .collect(Collectors.toList());

        return new UsernamePasswordAuthenticationToken(email, password, authorities);
    }
}