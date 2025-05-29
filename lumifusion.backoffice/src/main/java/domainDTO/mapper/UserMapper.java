package domainDTO.mapper;


import domain.users.User;
import domainDTO.UserDTO;
import utils.NotificationService;

import java.util.ArrayList;
import java.util.List;

public abstract class UserMapper {

    public static UserDTO toDTO(User user) {
        try {
            return new UserDTO(user.getId(), user.getEmail().toString(), user.getPassword().toString(), user.getName().toString(), user.getPhoneNumber().toString(), user.isActive(), user.getRoles().stream().toList());
        } catch (Exception e) {
            NotificationService.error("Error converting User to UserDTO");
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
}
