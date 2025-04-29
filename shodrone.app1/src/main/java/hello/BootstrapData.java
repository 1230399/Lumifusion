package hello;

import controller.CustomerController;
import domain.costumer.Customer;
import domain.costumer.StatusCostumer;
import domain.costumer.TypeCostumer;
import domainDTO.RepresentativeDTO;

import java.util.List;

public abstract class BootstrapData {
    private static CustomerController customerController = new CustomerController();

    public static void initialize() {
        addCostumsAdnReps();
    }

    // 2. Modify the BootstrapData.java to check for successful customer creation
    protected static void addCostumsAdnReps() {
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

        //System.out.println("Customer 1 creation success: " + success1);
        //System.out.println("Customer 2 creation success: " + success2);

        List<Customer> customers = customerController.getAllCostumers();
        //System.out.println("Number of customers found: " + customers.size());

        if (!customers.isEmpty()) {
            customerController.addCostumerRepresentative(customers.get(0).getInternID(),
                    "Ricardo", "Meireles", "CEO", "ric@gmail.com", "917634152");

            if (customers.size() > 1) {
                customerController.addCostumerRepresentative(customers.get(1).getInternID(),
                        "Ana", "Meireles", "Cordenadora", "ana@gmail.com", "902836478");
            }
        } else {
            System.out.println("No customers were created, cannot add representatives.");
        }
        // System.out.println(customerController.listCustomerRepresentatives(customers.get(1).getInternID()).get(0).getInternID());


        // já não dá porque já tá com dtos implementadas (tem de dar update)
        /*
        for (RepresentativeDTO r : customerController.listCustomerRepresentatives(customers.get(0).getInternID())) {
            System.out.println(r.toString());
            customerController.deativateRepresentative(customers.get(0).getInternID(), r.internID);
            System.out.println(r.toString());
            customerController.changeEmail(customers.get(0).getInternID(), r.internID, "pimbiqui@gmail.com");
            System.out.println(r.toString());
            customerController.changePhoneNumber(customers.get(0).getInternID(), r.internID, "999876543");
            System.out.println(r.toString());
        }
         */
    }
}
