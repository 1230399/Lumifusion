package controllers;


import domain.Email;
import domain.Name;
import domain.Password;
import domain.PhoneNumber;
import domain._Users_.User;
import dto.UserDTO;
import mapper.UserMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import repositories.Interfaces.UserRepository;
import services.AuthenticationService;
import services.AuthorizationService;

public class RegisterUserController {
    private final UserRepository userRepository;
    private final AuthenticationService authenticationService;
    private final AuthorizationService authorizationService;
    private final PasswordEncoder passwordEncoder;

    public RegisterUserController(UserRepository userRepository,
                                AuthenticationService authenticationService,
                                AuthorizationService authorizationService,
                                PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.authenticationService = authenticationService;
        this.authorizationService = authorizationService;
        this.passwordEncoder = passwordEncoder;
    }


    public boolean isAuthorizedToRegisterUsers() {
        User currentUser = authenticationService.getCurrentUser();

        if (currentUser == null) {
            return true;
        }

        return authorizationService.hasPermission(currentUser, "USER_MANAGEMENT");
    }


    public boolean registerUser(UserDTO userDTO) {
        try {
            if (isAuthorizedToRegisterUsers()) {
                throw new SecurityException("Not authorized to register users");
            }

            if (userRepository.exists(userDTO.email)) {
                throw new IllegalArgumentException("Email already exists");
            }

            User newUser = UserMapper.toEntity(userDTO);

            userRepository.add(newUser);
            return true;
        } catch (Exception e) {
            System.err.println("Error registering user: " + e.getMessage());
            return false;
        }
    }

    public UserDTO createDto(Email emailValidator, Password passwordValidator, Name name, PhoneNumber phoneNumberValidator, boolean b) {
        UserDTO userDTO = new UserDTO(emailValidator, passwordValidator, name, phoneNumberValidator, b);
        return userDTO;
    }
}