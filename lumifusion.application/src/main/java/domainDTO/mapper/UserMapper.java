package domainDTO.mapper;


import domain.users.User;
import domainDTO.UserDTO;
import utils.NotificationService;

import java.util.ArrayList;
import java.util.List;

public abstract class UserMapper {

    /**
     * Converts a User domain object to a UserDTO data transfer object.
     *
     * @param user The User object to be converted
     * @return A UserDTO representation of the user, or null if conversion fails
     */
    public static UserDTO toDTO(User user) {
        try {
            return new UserDTO(user.getId(), user.getEmail().toString(), user.getPassword().toString(), user.getName().toString(), user.getPhoneNumber().toString(), user.isActive(), user.getRoles().stream().toList());
        } catch (Exception e) {
            NotificationService.error("Error converting User to UserDTO");
        }
        return null;
    }

    /**
         * Converts a list of User domain objects to a list of UserDTO data transfer objects.
         *
         * @param users The list of User objects to be converted
         * @return A list of UserDTO representations of the users
         */
    public static List<UserDTO> toDTOSet(List<User> users) {
        List<UserDTO> dtos = new ArrayList<>();
        for (User user : users) {
            UserDTO dto = toDTO(user);
            dtos.add(dto);
        }
        return dtos;
    }
}
