package domainDTO;

/**
 * Data Transfer Object for Representative entity.
 */
public class RepresentativeDTO {
    public Long internID;
    public String name;
    public String position;
    public String email;
    public String phoneNumber;
    public String active;

    /**
     * Constructs a RepresentativeDTO.
     *
     * @param id          the representative ID
     * @param firstName   the first name
     * @param lastName    the last name
     * @param position    the position
     * @param email       the email
     * @param phoneNumber the phone number
     * @param active      the status
     */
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
