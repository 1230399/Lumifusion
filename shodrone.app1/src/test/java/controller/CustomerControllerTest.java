package controller;

import domain.costumer.Customer;
import domain.costumer.StatusCostumer;
import domain.costumer.TypeCostumer;
import domain.representative.Representative;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class CustomerControllerTest {
    private static CustomerController customerController = new CustomerController();

    @Test
    void createCostumer() {
        boolean success1 = customerController.createCostumer(TypeCostumer.REGULAR,
                StatusCostumer.CREATED,
                "PT123456789",
                "Rua das Flores 123",
                "Lisboa",
                "Portugal",
                "12009-4506",
                "911111111",
                "Empresa",
                "Alpha");

        boolean success2 = customerController.createCostumer(TypeCostumer.VIP,
                StatusCostumer.INFRINGEMENT,
                "ES987654321",
                "Avenida Central 500",
                "Madrid",
                "Spain",
                "99909-0000",
                "922222222",
                "Empresa",
                "Beta");

        assertTrue(success1);
        assertTrue(success2);
    }

    @Test
    void addCostumerRepresentative() {
        List<Customer> customers = customerController.getAllCostumers();

        if (!customers.isEmpty()) {
            customerController.addCostumerRepresentative(customers.get(0).getInternID(),
                    "Ricardo", "Meireles", "CEO", "ric@gmail.com", "917634152");
            assertTrue(customerController.getAllCostumers().get(0).getRepresentatives().size() == 1);

            if (customers.size() > 1) {
                customerController.addCostumerRepresentative(customers.get(1).getInternID(),
                        "Ana", "Meireles", "Cordenadora", "ana@gmail.com", "902836478");
                assertTrue(customerController.getAllCostumers().get(1).getRepresentatives().size() == 1);
            }
        } else {
            fail();
        }
    }

    @Test
    void getAllCostumers() {
        List<Customer> customers = customerController.getAllCostumers();
        assertTrue(customers.size() == 2);
    }

    @Test
    void listCustomerRepresentatives() {
        for (Representative a : customerController.listCustomerRepresentatives(customerController.getAllCostumers().get(0).getInternID())){
            System.out.println(a.toString());
        };
    }

    @Test
    void deativateRepresentative() {
    }
}