package domainDTO;

public class RepresentativeDTO {
    public Long id;
    public String firstName;
    public String lastName;
    public String position;
    public String email;
    public String phoneNumber;
    public boolean active;

    public RepresentativeDTO(Long id, String firstName, String lastName, String position,
                             String email, String phoneNumber, boolean active) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.position = position;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.active = active;
    }
}
