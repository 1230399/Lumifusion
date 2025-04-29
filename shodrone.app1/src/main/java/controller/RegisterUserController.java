package controller;


import domain.users.User;
import domain.valueObjects.Email;
import domain.valueObjects.Name;
import domain.valueObjects.Password;
import domain.valueObjects.PhoneNumber;
import domainDTO.UserDTO;
import domainDTO.mapper.UserMapper;
import repository.UserRepository;

public class RegisterUserController {
    private final UserRepository userRepository;

    public RegisterUserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    public boolean registerUser(UserDTO userDTO) {
        try {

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