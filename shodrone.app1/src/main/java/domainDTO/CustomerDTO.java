package domainDTO;

import java.util.ArrayList;
import java.util.List;

/**
 * Data Transfer Object for Customer entity.
 */
public class CustomerDTO {
    public Long internID;
    public String type;
    public String status;
    public String vatNumber;
    public String address;
    public String phoneNumber;
    public String name;
    public List<RepresentativeDTO> representatives = new ArrayList<>();

    /**
     * Default constructor.
     */
    public CustomerDTO() {
    }

    /**
     * Constructs a CustomerDTO.
     *
     * @param internID        the customer ID
     * @param type            the customer type
     * @param status          the customer status
     * @param vatNumber       the VAT number
     * @param street          the street
     * @param city            the city
     * @param country         the country
     * @param zip             code the zip code
     * @param phoneNumber     the phone number
     * @param name            the first name
     * @param subName         the last name
     * @param representatives the list of representatives
     */
    public CustomerDTO(Long internID, String type, String status, String vatNumber,
                       String street, String city, String country, String zipCode, String phoneNumber, String name, String subName, List<RepresentativeDTO> representatives) {
        this.internID = internID;
        this.type = type;
        this.status = status;
        this.vatNumber = vatNumber;
        this.address = street + " " + city + " " + country + " " + zipCode;
        this.phoneNumber = phoneNumber;
        this.name = name + " " + subName;
        this.representatives = representatives;
    }
}
