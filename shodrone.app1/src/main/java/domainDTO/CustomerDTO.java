package domainDTO;

import domain.costumer.*;
import domain.valueObjects.Name;
import domain.valueObjects.PhoneNumber;

import java.util.ArrayList;
import java.util.List;

public class CustomerDTO {
    public Long internID;
    public String type;
    public String status;
    public String vatNumber;
    public String address;
    public String phoneNumber;
    public String name;
    public List<RepresentativeDTO> representatives = new ArrayList<>();

    public CustomerDTO() {
    }

    public CustomerDTO(Long internID, String type, String status, String vatNumber,
                       String street, String city, String country, String zipCode, String phoneNumber, String name, String subName, List<RepresentativeDTO> representatives) {
        this.internID = internID;
        this.type = type;
        this.status = status;
        this.vatNumber = vatNumber;
        this.address = street+" "+city+" "+country+" "+zipCode;
        this.phoneNumber =phoneNumber;
        this.name = name+" "+subName;
        this.representatives = representatives;
    }
}
