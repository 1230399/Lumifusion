package domainDTO;

import domain.representative.Position;
import domain.valueObjects.Email;
import domain.valueObjects.Name;
import domain.valueObjects.PhoneNumber;

public class RepresentativeDTO {
    public Long internID;
    public Name name;
    public Position position;
    public Email email;
    public PhoneNumber phoneNumber;
    public boolean active;

    public RepresentativeDTO(Long id, String firstName, String lastName, String position,
                             String email, String phoneNumber, boolean active) {
        this.internID = id;
        this.name = new Name(firstName, lastName);
        this.position = new Position(position);
        this.email = new Email(email);
        this.phoneNumber = new PhoneNumber(phoneNumber.replace("+", " "));
        this.active = active;
    }
}
