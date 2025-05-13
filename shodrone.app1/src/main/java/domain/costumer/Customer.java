package domain.costumer;

import domain.representative.Representative;
import domain.valueObjects.Name;
import domain.valueObjects.PhoneNumber;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Customer {
    @Id
    @Column
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long internID;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private TypeCostumer type;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private StatusCostumer status;
    @Column(nullable = false)
    private VatNumber vatNumber;
    @ManyToOne(cascade = CascadeType.ALL) // Ensure address is persisted
    private Address address;
    @Column(nullable = false)
    private PhoneNumber phoneNumber;
    @Column(nullable = false)
    private Name name;
    @Column(nullable = false)
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Representative> representatives = new ArrayList<>();

    public Customer() {
    }

    public Customer(TypeCostumer type, StatusCostumer status, VatNumber vat, Address address, PhoneNumber phone, Name name, List<Representative> representatives) {
        this.vatNumber = vat;
        this.address = address;
        this.phoneNumber = phone;
        this.type = type;
        this.status = status;
        this.representatives = representatives;
        this.name = name;
    }

    public boolean addRepresentative(Representative a) {
        return representatives.add(a);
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
