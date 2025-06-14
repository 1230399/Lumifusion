package domain.costumer;

import domain.representative.Representative;
import domain.valueObjects.Name;
import domain.valueObjects.PhoneNumber;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CustomerTest {

    @Test
    void addRepresentative() {
        VatNumber vat = new VatNumber("PT123456789");
        Address address = new Address(new Street("123 Street"), new City("City"), new Country("Portugal"), new ZipCode("8884-000"));
        PhoneNumber phone = new PhoneNumber("123456789");
        Name name = new Name("John", "Dow");
        List<Representative> representatives = new ArrayList<>();
        Customer customer = new Customer(
                TypeCostumer.VIP,
                StatusCostumer.CREATED,
                vat, address, phone, name, representatives
        );
        Representative representative = new Representative();
        boolean result = customer.addRepresentative(representative);

        assertTrue(result);
        assertEquals(1, customer.getRepresentatives().size());
        assertEquals(representative, customer.getRepresentatives().get(0));
    }

    @Test
    void getInternID() {
        VatNumber vat = new VatNumber("PT123456789");
        Address address = new Address(new Street("123 Street"), new City("City"), new Country("Portugal"), new ZipCode("7777-333"));
        PhoneNumber phone = new PhoneNumber("123456789");
        Name name = new Name("John", "Doe");
        List<Representative> representatives = new ArrayList<>();
        Customer customer = new Customer(
                TypeCostumer.VIP,
                StatusCostumer.CREATED,
                vat, address, phone, name, representatives
        );
        assertNull(customer.getInternID()); // Assuming ID is null before persistence
    }

    @Test
    void getRepresentatives() {
        Representative representative1 = new Representative();
        Representative representative2 = new Representative();
        VatNumber vat = new VatNumber("PT123456789");
        Address address = new Address(new Street("123 Street"), new City("City"), new Country("Portugal"), new ZipCode("7777-333"));
        PhoneNumber phone = new PhoneNumber("123456789");
        Name name = new Name("John", "Doe");
        List<Representative> representatives = new ArrayList<>();
        Customer customer = new Customer(
                TypeCostumer.REGULAR,
                StatusCostumer.CREATED,
                vat, address, phone, name, representatives
        );
        customer.addRepresentative(representative1);
        customer.addRepresentative(representative2);

        List<Representative> customerRepresentatives = customer.getRepresentatives();
        assertEquals(2, customerRepresentatives.size());
        assertTrue(customerRepresentatives.contains(representative1));
        assertTrue(customerRepresentatives.contains(representative2));
    }

    @Test
    void getName() {
        VatNumber vat = new VatNumber("PT123456789");
        Address address = new Address(new Street("123 Street"), new City("City"), new Country("Portugal"), new ZipCode("7777-333"));
        PhoneNumber phone = new PhoneNumber("123456789");
        Name name = new Name("John", "Doe");
        List<Representative> representatives = new ArrayList<>();
        Customer customer = new Customer(
                TypeCostumer.REGULAR,
                StatusCostumer.INFRINGEMENT,
                vat, address, phone, name, representatives
        );
        assertEquals("John Doe", customer.getName().toString());
    }

    @Test
    void getPhoneNumber() {
        VatNumber vat = new VatNumber("PT123456789");
        Address address = new Address(new Street("123 Street"), new City("City"), new Country("Portugal"), new ZipCode("7777-333"));
        PhoneNumber phone = new PhoneNumber("123456789");
        Name name = new Name("John", "Doe");
        List<Representative> representatives = new ArrayList<>();
        Customer customer = new Customer(
                TypeCostumer.REGULAR,
                StatusCostumer.DELETED,
                vat, address, phone, name, representatives
        );
        assertEquals("+351 123456789", customer.getPhoneNumber().toString());
    }

    @Test
    void getAddress() {
        VatNumber vat = new VatNumber("PT123456789");
        Address address = new Address(new Street("123 Street"), new City("City"), new Country("Portugal"), new ZipCode("7789-000"));
        PhoneNumber phone = new PhoneNumber("123456789");
        Name name = new Name("John", "Doe");
        List<Representative> representatives = new ArrayList<>();
        Customer customer = new Customer(
                TypeCostumer.VIP,
                StatusCostumer.INFRINGEMENT,
                vat, address, phone, name, representatives
        );
        assertEquals("123 Street, City, Portugal", customer.getAddress().getStreet().getStreet() + ", " + customer.getAddress().getCity().getCity() + ", " + customer.getAddress().getCountry().getCountry().getName());
    }

    @Test
    void getVatNumber() {
        VatNumber vat = new VatNumber("PT123456789");
        Address address = new Address(new Street("123 Street"), new City("City"), new Country("Portugal"), new ZipCode("9999-000"));
        PhoneNumber phone = new PhoneNumber("123456789");
        Name name = new Name("John", "Doe");
        List<Representative> representatives = new ArrayList<>();
        Customer customer = new Customer(
                TypeCostumer.REGULAR,
                StatusCostumer.CREATED,
                vat, address, phone, name, representatives
        );
        assertEquals("PT123456789", customer.getVatNumber().toString());
    }

    @Test
    void getStatus() {
        VatNumber vat = new VatNumber("PT123456789");
        Address address = new Address(new Street("123 Street"), new City("City"), new Country("Portugal"), new ZipCode("9999-000"));
        PhoneNumber phone = new PhoneNumber("123456789");
        Name name = new Name("John", "Doe");
        List<Representative> representatives = new ArrayList<>();
        Customer customer = new Customer(
                TypeCostumer.VIP,
                StatusCostumer.CREATED,
                vat, address, phone, name, representatives
        );
        assertEquals(StatusCostumer.CREATED, customer.getStatus());
    }

    @Test
    void getType() {
        VatNumber vat = new VatNumber("PT123456789");
        Address address = new Address(new Street("123 Street"), new City("City"), new Country("Spain"), new ZipCode("8888-498"));
        PhoneNumber phone = new PhoneNumber("123456789");
        Name name = new Name("John", "Doe");
        List<Representative> representatives = new ArrayList<>();
        Customer customer = new Customer(
                TypeCostumer.REGULAR,
                StatusCostumer.CREATED,
                vat, address, phone, name, representatives
        );
        assertEquals(TypeCostumer.REGULAR, customer.getType());
    }

    @Test
    void removeCustomerWithInfringementStatus() {
        VatNumber vat = new VatNumber("PT123456789");
        Address address = new Address(new Street("123 Street"), new City("City"), new Country("Portugal"), new ZipCode("8884-000"));
        PhoneNumber phone = new PhoneNumber("123456789");
        Name name = new Name("John", "Doe");
        List<Representative> representatives = new ArrayList<>();
        Customer customer = new Customer(
                TypeCostumer.REGULAR,
                StatusCostumer.CREATED,
                vat, address, phone, name, representatives
        );
        customer.removeCustomer(StatusCostumer.INFRINGEMENT);
        assertEquals(StatusCostumer.INFRINGEMENT, customer.getStatus());
    }

    @Test
        void changeStatusToInfringement() {
            VatNumber vat = new VatNumber("PT123456789");
            Address address = new Address(new Street("123 Street"), new City("City"), new Country("Portugal"), new ZipCode("8884-000"));
            PhoneNumber phone = new PhoneNumber("123456789");
            Name name = new Name("John", "Doe");
            List<Representative> representatives = new ArrayList<>();
            Customer customer = new Customer(
                    TypeCostumer.REGULAR,
                    StatusCostumer.CREATED,
                    vat, address, phone, name, representatives
            );
            customer.infringement();
            assertEquals(StatusCostumer.INFRINGEMENT, customer.getStatus());
        }

        @Test
        void changeStatusToDeleted() {
            VatNumber vat = new VatNumber("PT123456789");
            Address address = new Address(new Street("123 Street"), new City("City"), new Country("Portugal"), new ZipCode("8884-000"));
            PhoneNumber phone = new PhoneNumber("123456789");
            Name name = new Name("John", "Doe");
            List<Representative> representatives = new ArrayList<>();
            Customer customer = new Customer(
                    TypeCostumer.REGULAR,
                    StatusCostumer.CREATED,
                    vat, address, phone, name, representatives
            );
            customer.deleted();
            assertEquals(StatusCostumer.DELETED, customer.getStatus());
        }

        @Test
        void changeStatusToRegularized() {
            VatNumber vat = new VatNumber("PT123456789");
            Address address = new Address(new Street("123 Street"), new City("City"), new Country("Portugal"), new ZipCode("8884-000"));
            PhoneNumber phone = new PhoneNumber("123456789");
            Name name = new Name("John", "Doe");
            List<Representative> representatives = new ArrayList<>();
            Customer customer = new Customer(
                    TypeCostumer.REGULAR,
                    StatusCostumer.CREATED,
                    vat, address, phone, name, representatives
            );
            customer.regularized();
            assertEquals(StatusCostumer.REGULARIZED, customer.getStatus());
        }

}