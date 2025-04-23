package mapper;


import domain._Users_.User;
import dto.UserDTO;

import java.util.ArrayList;
import java.util.List;

public class UserMapper {

    public static UserDTO toDTO(User user) {
        UserDTO dto = new UserDTO(user.getEmail(), user.getPassword(), user.getName(), user.getPhoneNumber(), user.isActive());
        dto.setId(user.getId());
        dto.setRoles(user.getRoles());
        return dto;
    }
    public static User toEntity(UserDTO dto) {
        User user = new User(dto.email, dto.password, dto.name, dto.phoneNumber);
        user.setId(dto.id);
        user.setRoles(dto.roles);
        return user;
    }

    public static List<UserDTO> toDTOSet(List<User> users) {
        List<UserDTO> dtos = new ArrayList<>();
        for (User user : users) {
            UserDTO dto = toDTO(user);
            dtos.add(dto);
        }
        return dtos;
    }

    public static List<User> toEntitySet(List<UserDTO> dtos) {
        List<User> users = new ArrayList<>();
        for (UserDTO dto : dtos) {
            User user = toEntity(dto);
            users.add(user);
        }
        return users;
    }



}
