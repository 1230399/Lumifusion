package domainDTO;

import domain.costumer.Address;
import domain.costumer.StatusCostumer;
import domain.costumer.TypeCostumer;
import domain.costumer.VatNumber;
import domain.valueObjects.Name;
import domain.valueObjects.PhoneNumber;

import java.util.ArrayList;
import java.util.List;

public class CustomerDTO {
    public Long internID;
    public TypeCostumer type;
    public StatusCostumer status;
    public VatNumber vatNumber;
    public Address address;
    public PhoneNumber phoneNumber;
    public Name name;
    public List<RepresentativeDTO> representatives = new ArrayList<>();

    public CustomerDTO() {
    }

    public CustomerDTO(Long internID, TypeCostumer type, StatusCostumer status, String vatNumber,
                      String street, String city, String country,String zipCode, String phoneNumber, String name, String subName, List<RepresentativeDTO> representatives) {
        this.internID = internID;
        this.type = type;
        this.status = status;
        this.vatNumber = new VatNumber(vatNumber);
        this.address = new Address(street, city, country, zipCode);
        this.phoneNumber = new PhoneNumber(phoneNumber);
        this.name = new Name(name, subName);
        this.representatives = representatives;
    }

    public Long getInternID() {
        return internID;
    }


    public PhoneNumber getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(PhoneNumber phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public Name getName() {
        return name;
    }

    public void setName(Name name) {
        this.name = name;
    }


}
