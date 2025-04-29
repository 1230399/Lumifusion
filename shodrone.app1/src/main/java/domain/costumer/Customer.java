package domain.costumer;

import domain.representative.Representative;
import domain.valueObjects.Name;
import domain.valueObjects.PhoneNumber;
import jakarta.persistence.*;
import utils.NotificationService;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Customer {
    @Id
    @Column
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long internID;
    @Column
    @Enumerated(EnumType.STRING)
    private TypeCostumer type;
    @Column
    @Enumerated(EnumType.STRING)
    private StatusCostumer status;
    @Column
    private VatNumber vatNumber;
    @ManyToOne(cascade = CascadeType.ALL) // Ensure address is persisted
    private Address address;
    @Column
    private PhoneNumber phoneNumber;
    @Column
    private Name name;
    @Column
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Representative> representatives = new ArrayList<>();

    public Customer() {
    }

    public Customer(TypeCostumer type, StatusCostumer status, String vatNumber, String street, String city, String country, String zipCode, String phoneNumber, String fname, String lname) {
        try {
            this.vatNumber = new VatNumber(vatNumber);
            this.address = new Address(street, city, country, zipCode);
            this.phoneNumber = new PhoneNumber(phoneNumber);
            this.type = type;
            this.status = status;
            this.representatives = null;
            this.name = new Name(fname, lname);
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
        }
    }

    public boolean addRepresentative(String firstName, String lastName, String position, String email, String phoneNumber) {
        return representatives.add(new Representative(firstName, lastName, position, email, phoneNumber));
    }

    public Long getInternID() {
        return internID;
    }

    public List<Representative> getRepresentatives() {
        return representatives;
    }

    public Name getName() {
        return name;
    }

    public PhoneNumber getPhoneNumber() {
        return phoneNumber;
    }

    public Address getAddress() {
        return address;
    }

    public VatNumber getVatNumber() {
        return vatNumber;
    }

    public StatusCostumer getStatus() {
        return status;
    }

    public TypeCostumer getType() {
        return type;
    }
}
