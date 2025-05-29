package domain.costumer;

import domain.representative.Representative;
import factory.DomainFactory;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CustomerTest {

    @Test
    void addRepresentative() {
        Customer customer = DomainFactory.createCostumer(
                TypeCostumer.VIP,
                StatusCostumer.CREATED,
                "PT123456789",
                "123 Street",
                "City",
                "Portugal",
                "8884-000",
                "123456789",
                "John",
                "Doe"
        );
        Representative representative = new Representative();
        boolean result = customer.addRepresentative(representative);

        assertTrue(result);
        assertEquals(1, customer.getRepresentatives().size());
        assertEquals(representative, customer.getRepresentatives().get(0));
    }

    @Test
    void getInternID() {
        Customer customer = DomainFactory.createCostumer(
                TypeCostumer.VIP,
                StatusCostumer.CREATED,
                "PT123456789",
                "123 Street",
                "City",
                "Portugal",
                "7777-333",
                "123456789",
                "John",
                "Doe"
        );
        assertNull(customer.getInternID()); // Assuming ID is null before persistence
    }

    @Test
    void getRepresentatives() {
        Representative representative1 = new Representative();
        Representative representative2 = new Representative();
        Customer customer = DomainFactory.createCostumer(
                TypeCostumer.REGULAR,
                StatusCostumer.CREATED,
                "PT123456789",
                "123 Street",
                "City",
                "Portugal",
                "7777-333",
                "123456789",
                "John",
                "Doe"
        );
        customer.addRepresentative(representative1);
        customer.addRepresentative(representative2);

        List<Representative> representatives = customer.getRepresentatives();
        assertEquals(2, representatives.size());
        assertTrue(representatives.contains(representative1));
        assertTrue(representatives.contains(representative2));
    }

    @Test
    void getName() {
        Customer customer = DomainFactory.createCostumer(
                TypeCostumer.REGULAR,
                StatusCostumer.INFRINGEMENT,
                "PT123456789",
                "123 Street",
                "City",
                "Portugal",
                "7777-333",
                "123456789",
                "John",
                "Doe"
        );
        assertEquals("John Doe", customer.getName().toString());
    }

    @Test
    void getPhoneNumber() {
        Customer customer = DomainFactory.createCostumer(
                TypeCostumer.REGULAR,
                StatusCostumer.DELETED,
                "PT123456789",
                "123 Street",
                "City",
                "Portugal",
                "7777-333",
                "123456789",
                "John",
                "Doe"
        );
        assertEquals("+351 123456789", customer.getPhoneNumber().toString());
    }

    @Test
    void getAddress() {
        Customer customer = DomainFactory.createCostumer(
                TypeCostumer.VIP,
                StatusCostumer.INFRINGEMENT,
                "PT123456789",
                "123 Street",
                "City",
                "Portugal",
                "7789-000",
                "123456789",
                "John",
                "Doe"
        );
        assertEquals("123 Street, City, Portugal", customer.getAddress().getStreet().getStreet() + ", " + customer.getAddress().getCity().getCity() + ", " + customer.getAddress().getCountry().getCountry().getName());
    }

    @Test
    void getVatNumber() {
        Customer customer = DomainFactory.createCostumer(
                TypeCostumer.REGULAR,
                StatusCostumer.CREATED,
                "PT123456789",
                "123 Street",
                "City",
                "Portugal",
                "9999-000",
                "123456789",
                "John",
                "Doe"
        );
        assertEquals("PT123456789", customer.getVatNumber().toString());
    }

    @Test
    void getStatus() {
        Customer customer = DomainFactory.createCostumer(
                TypeCostumer.VIP,
                StatusCostumer.CREATED,
                "PT123456789",
                "123 Street",
                "City",
                "Portugal",
                "9999-000",
                "123456789",
                "John",
                "Doe"
        );
        assertEquals(StatusCostumer.CREATED, customer.getStatus());
    }

    @Test
    void getType() {
        Customer customer = DomainFactory.createCostumer(
                TypeCostumer.REGULAR,
                StatusCostumer.CREATED,
                "PT123456789",
                "123 Street",
                "City",
                "Spain",
                "8888-498",
                "123456789",
                "John",
                "Doe"
        );
        assertEquals(TypeCostumer.REGULAR, customer.getType());
    }

    @Test
    void removeCustomerWithInfringementStatus() {
        Customer customer = DomainFactory.createCostumer(
                TypeCostumer.REGULAR,
                StatusCostumer.CREATED,
                "PT123456789",
                "123 Street",
                "City",
                "Portugal",
                "8884-000",
                "123456789",
                "John",
                "Doe"
        );
        customer.removeCustomer(StatusCostumer.INFRINGEMENT);
        assertEquals(StatusCostumer.INFRINGEMENT, customer.getStatus());
    }

}