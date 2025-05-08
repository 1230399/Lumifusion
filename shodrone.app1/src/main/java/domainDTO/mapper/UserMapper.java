package domainDTO.mapper;


import domain.users.User;
import domainDTO.UserDTO;
import utils.NotificationService;

import java.util.ArrayList;
import java.util.List;

public abstract class UserMapper {

    public static UserDTO toDTO(User user) {
        try {
            UserDTO dto = new UserDTO(user.getEmail(), user.getPassword(), user.getName(), user.getPhoneNumber(), user.isActive());
            dto.setId(user.getId());
            dto.setRoles(user.getRoles());
            return dto;
        } catch (Exception e) {
            NotificationService.error("Error converting User to UserDTO");
        }
        return null;
    }

    public static User toEntity(UserDTO dto) {
        try {
            User user = new User(dto.email, dto.password, dto.name, dto.phoneNumber);
            user.setId(dto.id);
            user.setRoles(dto.roles);
            return user;
        } catch (Exception e) {
            NotificationService.error("Error converting User to UserEntity");
        }
        return null;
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
