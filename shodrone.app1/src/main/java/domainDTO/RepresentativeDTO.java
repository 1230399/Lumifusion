package domainDTO;

public class RepresentativeDTO {
    public Long internID;
    public String name;
    public String position;
    public String email;
    public String phoneNumber;
    public String active;

    public RepresentativeDTO(Long id, String firstName, String lastName, String position,
                             String email, String phoneNumber, String active) {
        this.internID = id;
        this.name = firstName + " " + lastName;
        this.position = position;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.active = active;
    }
}
