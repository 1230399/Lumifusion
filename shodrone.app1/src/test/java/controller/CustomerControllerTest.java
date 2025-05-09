package controller;

import domain.costumer.StatusCostumer;
import domain.costumer.TypeCostumer;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import utils.NotificationService;

import static org.junit.jupiter.api.Assertions.*;

class CustomerControllerTest {

    @BeforeAll
    static void setup() {
        NotificationService.enableTestMode(); // Ativar modo de teste
    }

    @Test
    void createCostumer() {
        CustomerController controller = new CustomerController();
        boolean result = controller.createCostumer(
                TypeCostumer.REGULAR,
                StatusCostumer.CREATED,
                "PT777564555",
                "123 Main St",
                "City",
                "Spain",
                "1234-000",
                "123456789",
                "John",
                "Doe"
        );
        assertTrue(result, "Customer should be created successfully");
    }
/*
    @Test
    void addCostumerRepresentative() {
        CustomerController controller = new CustomerController();
        controller.createCostumer(
                TypeCostumer.REGULAR,
                StatusCostumer.CREATED,
                "ES123456789",
                "123 Main St",
                "City",
                "Ukraine",
                "1234-000",
                "123456789",
                "John",
                "Doe"
        );
        long customerId = controller.findCustomerByVat("ES123456789");
        boolean result = controller.addCostumerRepresentative(
                customerId,
                "Jane",
                "Smith",
                "Manager",
                "jane.smith@example.com",
                "987654321",
                "password12A!"
        );
        assertTrue(result, "Representative should be added successfully");
    }
 */

    @Test
    void getAllCostumers() {
        CustomerController controller = new CustomerController();
        controller.createCostumer(
                TypeCostumer.REGULAR,
                StatusCostumer.CREATED,
                "PT123456789",
                "123 Main St",
                "City",
                "Portugal",
                "4444-585",
                "123456789",
                "John",
                "Doe"
        );
        assertFalse(controller.getAllCostumers().isEmpty(), "Customer list should not be empty");
    }

    @Test
    void listCustomerRepresentatives() {
        CustomerController controller = new CustomerController();
        controller.createCostumer(
                TypeCostumer.REGULAR,
                StatusCostumer.CREATED,
                "PT123456789",
                "123 Main St",
                "City",
                "Portugal",
                "1234-999",
                "123456789",
                "John",
                "Doe"
        );
        long customerId = controller.findCustomerByVat("PT123456789");
        controller.addCostumerRepresentative(
                customerId,
                "Jane",
                "Smith",
                "Manager",
                "jane.smith@example.com",
                "987654321",
                "password123A!"
        );
        assertNotNull(controller.listCustomerRepresentatives(customerId), "Representative list should not be null");
    }

    @Test
    void deactivateRepresentative() {
        CustomerController controller = new CustomerController();
        controller.createCostumer(
                TypeCostumer.REGULAR,
                StatusCostumer.CREATED,
                "PT123456789",
                "123 Main St",
                "City",
                "Portugal",
                "1234-999",
                "123456789",
                "John",
                "Doe"
        );
        long customerId = controller.findCustomerByVat("PT123456789");
        controller.addCostumerRepresentative(
                customerId,
                "Jane",
                "Smith",
                "Manager",
                "jane.smith@example.com",
                "987654321",
                "password123A!"
        );
        long repId = controller.listCustomerRepresentatives(customerId).get(0).internID;
        boolean result = controller.deativateRepresentative(customerId, repId);
        assertTrue(result, "Representative should be deactivated successfully");
    }

    @Test
    void changePhoneNumber() {
        CustomerController controller = new CustomerController();
        controller.createCostumer(
                TypeCostumer.REGULAR,
                StatusCostumer.INFRINGEMENT,
                "PT123456789",
                "123 Main St",
                "City",
                "Portugal",
                "12345-0000",
                "123456789",
                "John",
                "Doe"
        );
        long customerId = controller.findCustomerByVat("PT123456789");
        controller.addCostumerRepresentative(
                customerId,
                "Jane",
                "Smith",
                "Manager",
                "jane.smith@example.com",
                "987654321",
                "password123A!"
        );
        long repId = controller.listCustomerRepresentatives(customerId).get(0).internID;
        boolean result = controller.changePhoneNumber(customerId, repId, "111222333");
        assertTrue(result, "Phone number should be changed successfully");
        assertEquals("111222333", controller.listCustomerRepresentatives(customerId).get(0).phoneNumber.getNumber(), "Phone number should be changed successfully");
    }

    @Test
    void changeEmail() {
        CustomerController controller = new CustomerController();
        controller.createCostumer(
                TypeCostumer.REGULAR,
                StatusCostumer.CREATED,
                "PT123456789",
                "123 Main St",
                "City",
                "Portugal",
                "1234-000",
                "123456789",
                "John",
                "Doe"
        );
        long customerId = controller.findCustomerByVat("PT123456789");
        controller.addCostumerRepresentative(
                customerId,
                "Jane",
                "Smith",
                "Manager",
                "jane.smith@example.com",
                "987654321",
                "password123A!"
        );
        long repId = controller.listCustomerRepresentatives(customerId).get(0).internID;
        boolean result = controller.changeEmail(customerId, repId, "new.email@example.com");
        assertTrue(result, "Email should be changed successfully");
        assertEquals("new.email@example.com", controller.listCustomerRepresentatives(customerId).get(0).email.getEmail(), "Email should be changed successfully");
    }

    @Test
    void findCustomerByVat() {
        CustomerController controller = new CustomerController();
        controller.createCostumer(
                TypeCostumer.REGULAR,
                StatusCostumer.CREATED,
                "PT777333777",
                "123 Main St",
                "City",
                "Portugal",
                "1234-087",
                "123456789",
                "John",
                "Doe"
        );
        Long customerId = controller.findCustomerByVat("PT777333777");
        assertNotNull(customerId, "Customer ID should not be null");
    }

    @Test
    void verifyEmail() {
        CustomerController controller = new CustomerController();
        controller.createCostumer(
                TypeCostumer.REGULAR,
                StatusCostumer.CREATED,
                "PT123456789",
                "123 Main St",
                "City",
                "Portugal",
                "1234-000",
                "123456789",
                "John",
                "Doe"
        );
        controller.addCostumerRepresentative(
                controller.findCustomerByVat("PT123456789"),
                "Jane",
                "Smith",
                "Manager",
                "jane.smith@example.com",
                "987654321",
                "password123A!"
        );
        assertTrue(controller.verifyEmail("jane.smith@example.com"), "Email should be verified successfully");
    }

    @Test
    void createCustomerWithInvalidVat() {
        CustomerController controller = new CustomerController();
        boolean result = controller.createCostumer(
                TypeCostumer.REGULAR,
                StatusCostumer.CREATED,
                "INVALID_VAT",
                "123 Main St",
                "City",
                "Portugal",
                "1234-000",
                "123456789",
                "John",
                "Doe"
        );
        assertFalse(result, "Customer creation should fail with invalid VAT");
    }

    @Test
    void addRepresentativeWithInvalidEmail() {
        CustomerController controller = new CustomerController();
        controller.createCostumer(
                TypeCostumer.REGULAR,
                StatusCostumer.CREATED,
                "PT123456789",
                "123 Main St",
                "City",
                "Portugal",
                "1234-000",
                "123456789",
                "John",
                "Doe"
        );
        long customerId = controller.findCustomerByVat("PT123456789");
        boolean result = controller.addCostumerRepresentative(
                customerId,
                "Jane",
                "Smith",
                "Manager",
                "invalid-email",
                "987654321",
                "password123A!"
        );
        assertFalse(result, "Adding representative should fail with invalid email");
    }

    @Test
    void changePhoneNumberWithInvalidFormat() {
        CustomerController controller = new CustomerController();
        controller.createCostumer(
                TypeCostumer.REGULAR,
                StatusCostumer.CREATED,
                "PT123456789",
                "123 Main St",
                "City",
                "Portugal",
                "1234-000",
                "123456789",
                "John",
                "Doe"
        );
        long customerId = controller.findCustomerByVat("PT123456789");
        controller.addCostumerRepresentative(
                customerId,
                "Jane",
                "Smith",
                "Manager",
                "jane.smith@example.com",
                "987654321",
                "password123A!"
        );
        long repId = controller.listCustomerRepresentatives(customerId).get(0).internID;
        boolean result = controller.changePhoneNumber(customerId, repId, "INVALID_PHONE");
        assertFalse(result, "Changing phone number should fail with invalid format");
    }

    @Test
    void changeEmailWithInvalidFormat() {
        CustomerController controller = new CustomerController();
        controller.createCostumer(
                TypeCostumer.REGULAR,
                StatusCostumer.CREATED,
                "PT123456789",
                "123 Main St",
                "City",
                "Portugal",
                "1234-000",
                "123456789",
                "John",
                "Doe"
        );
        long customerId = controller.findCustomerByVat("PT123456789");
        controller.addCostumerRepresentative(
                customerId,
                "Jane",
                "Smith",
                "Manager",
                "jane.smith@example.com",
                "987654321",
                "password123A!"
        );
        long repId = controller.listCustomerRepresentatives(customerId).get(0).internID;
        boolean result = controller.changeEmail(customerId, repId, "invalid-email");
        assertFalse(result, "Changing email should fail with invalid format");
    }
}