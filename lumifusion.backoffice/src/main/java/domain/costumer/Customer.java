package domain.costumer;

import domain.representative.Representative;
import domain.valueObjects.Email;
import domain.valueObjects.Name;
import domain.valueObjects.PhoneNumber;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Entity representing a customer.
 */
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
    @ManyToOne(cascade = CascadeType.ALL)
    private Address address;
    @Column(nullable = false)
    private PhoneNumber phoneNumber;
    @Column(nullable = false)
    private Name name;
    @Column(nullable = false)
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Representative> representatives = new ArrayList<>();

    /**
     * Default constructor for JPA.
     */
    public Customer() {
    }

    /**
     * Constructs a Customer with all fields.
     *
     * @param type            the customer type
     * @param status          the customer status
     * @param vat             the VAT number
     * @param address         the address
     * @param phone           the phone number
     * @param name            the name
     * @param representatives the list of representatives
     */
    public Customer(TypeCostumer type, StatusCostumer status, VatNumber vat, Address address, PhoneNumber phone, Name name, List<Representative> representatives) {
        this.vatNumber = vat;
        this.address = address;
        this.phoneNumber = phone;
        this.type = type;
        this.status = status;
        this.representatives = representatives;
        this.name = name;
    }

    /**
     * Adds a representative to the customer.
     *
     * @param a the representative
     * @return true if added
     */
    public boolean addRepresentative(Representative a) {
        return representatives.add(a);
    }

    public void infringement() {
        this.status = StatusCostumer.INFRINGEMENT;
    }

    public void deleted() {
        this.status = StatusCostumer.DELETED;
    }

    public void regularized() {
        this.status = StatusCostumer.REGULARIZED;
    }

    /**
     * Gets the internal ID.
     *
     * @return the internal ID
     */
    public Long getInternID() {
        return internID;
    }

    /**
     * Gets the list of representatives.
     *
     * @return the representatives
     */
    public List<Representative> getRepresentatives() {
        return representatives;
    }

    /**
     * Gets the name.
     *
     * @return the name
     */
    public Name getName() {
        return name;
    }

    /**
     * Gets the phone number.
     *
     * @return the phone number
     */
    public PhoneNumber getPhoneNumber() {
        return phoneNumber;
    }

    /**
     * Gets the address.
     *
     * @return the address
     */
    public Address getAddress() {
        return address;
    }

    /**
     * Gets the VAT number.
     *
     * @return the VAT number
     */
    public VatNumber getVatNumber() {
        return vatNumber;
    }

    /**
     * Gets the customer status.
     *
     * @return the status
     */
    public StatusCostumer getStatus() {
        return status;
    }

    /**
     * Gets the customer type.
     *
     * @return the type
     */
    public TypeCostumer getType() {
        return type;
    }

    public List<Email> getRepresentativeEmails() {
        List<Email> emails = new ArrayList<>();
        for (Representative rep : representatives) {
            emails.add(rep.getEmail());
        }
        return emails;
    }

    public void removeCustomer(StatusCostumer statusCostumer) {
        this.status = statusCostumer;
    }
}
