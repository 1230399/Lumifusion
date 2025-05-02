package hello;

import controller.CustomerController;
import controller.UserManagementController;
import domain.costumer.Customer;
import domain.costumer.StatusCostumer;
import domain.costumer.TypeCostumer;
import domain.users.Role;
import domainDTO.CustomerDTO;
import domainDTO.mapper.CustomerMapper;

import java.util.ArrayList;
import java.util.List;

public abstract class BootstrapData {
    private static CustomerController customerController = new CustomerController();
    private static UserManagementController userManagementController = new UserManagementController();

    public static void initialize() {
        addCostumsAdnReps();
        addUsers();
    }

    protected static void addUsers() {
        boolean success1 = userManagementController.createUser(
                "AdminPass123!", "admin@shodrone.com", "João", "Silva", "912345678", new ArrayList<>() {
                    {
                        add(Role.ADMIN);
                    }
                });

        boolean success2 = userManagementController.createUser(
                "TechPass456!", "tech@shodrone.com", "Maria", "Santos", "916789012", new ArrayList<>() {
                    {
                        add(Role.DRONE_TECH);

                    }
                });

        boolean success3 = userManagementController.createUser(
                "OperPass789!", "operator@shodrone.com", "Pedro", "Costa", "913456789", new ArrayList<>() {
                    {
                        add(Role.CUSTOMER);
                    }
                });

        boolean success4 = userManagementController.createUser(
                "MultiRole321!", "batata@shodrone.com", "Ana", "Ferreira", "917890123", new ArrayList<>() {
                    {
                        add(Role.DRONE_TECH);
                        add(Role.CUSTOMER);
                    }
                });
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

        List<CustomerDTO> customers =customerController.getAllCostumers();
        //System.out.println("Number of customers found: " + customers.size());

        if (!customers.isEmpty()) {
            customerController.addCostumerRepresentative(customers.get(0).internID,
                    "Ricardo", "Meireles", "CEO", "ric@gmail.com", "917634152");

            if (customers.size() > 1) {
                customerController.addCostumerRepresentative(customers.get(1).internID,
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
