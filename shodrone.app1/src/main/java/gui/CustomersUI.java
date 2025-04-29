package gui;

import controller.CustomerController;
import domain.costumer.Customer;
import domain.costumer.StatusCostumer;
import domain.costumer.TypeCostumer;
import domainDTO.RepresentativeDTO;

import java.util.List;
import java.util.Scanner;

public class CustomersUI {
    private final CustomerController controller;
    private final Scanner scanner;

    public CustomersUI() {
        this.controller = new CustomerController();
        this.scanner = new Scanner(System.in);
    }

    public void run() {
        boolean exit = false;
        while (!exit) {
            displayMainMenu();
            int option = readIntegerInput("Select an option: ");

            switch (option) {
                case 1:
                    createCustomer();
                    break;
                case 2:
                    addRepresentative();
                    break;
                case 3:
                    listAllCustomers();
                    break;
                case 4:
                    listCustomerRepresentatives();
                    break;
                case 5:
                    deactivateRepresentative();
                    break;
                case 6:
                    changeRepresentativePhone();
                    break;
                case 7:
                    changeRepresentativeEmail();
                    break;
                case 0:
                    exit = true;
                    System.out.println("Exiting application. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private void displayMainMenu() {
        System.out.println("\n==== Customer Management System ====");
        System.out.println("1. Create New Customer");
        System.out.println("2. Add Representative to Customer");
        System.out.println("3. List All Customers");
        System.out.println("4. List Customer Representatives");
        System.out.println("5. Deactivate Customer Representative");
        System.out.println("6. Change Representative Phone Number");
        System.out.println("7. Change Representative Email");
        System.out.println("0. Exit");
        System.out.println("=================================");
    }

    private void createCustomer() {
        System.out.println("\n==== Create New Customer ====");

        // Get customer type
        System.out.println("Select Customer Type:");
        System.out.println("1. VIP");
        System.out.println("2. REGULAR");
        TypeCostumer type = readIntegerInput("Enter choice: ") == 1 ?
                TypeCostumer.VIP : TypeCostumer.REGULAR;

        // Get customer status
        System.out.println("Select Customer Status:");
        System.out.println("1. CREATED");
        System.out.println("2. INFRINGEMENT");
        System.out.println("3. DELETED");

        int choice = readIntegerInput("Enter choice: ");
        StatusCostumer status;

        switch (choice) {
            case 1:
                status = StatusCostumer.CREATED;
                break;
            case 2:
                status = StatusCostumer.INFRINGEMENT;
                break;
            case 3:
                status = StatusCostumer.DELETED;
                break;
            default:
                System.out.println("Invalid choice. Defaulting to CREATED.");
                status = StatusCostumer.CREATED;
                break;
        }

        // Get customer details
        String vatNumber = readStringInput("VAT Number: ");
        String street = readStringInput("Street: ");
        String city = readStringInput("City: ");
        String country = readStringInput("Country: ");
        String zipCode = readStringInput("Zip/Postal Code: ");
        String phoneNumber = readStringInput("Phone Number: ");
        String firstName = readStringInput("First Name: ");
        String lastName = readStringInput("Last Name: ");

        boolean success = controller.createCostumer(
                type, status, vatNumber, street, city, country,
                zipCode, phoneNumber, firstName, lastName);

        if (success) {
            System.out.println("Customer created successfully!");
        } else {
            System.out.println("Failed to create customer. Please check the input data.");
        }
    }

    private void addRepresentative() {
        System.out.println("\n==== Add Representative to Customer ====");

        List<Customer> costumers = controller.getAllCostumers();

        if (costumers.isEmpty()) {
            System.out.println("No customers found.");
            return;
        }

        System.out.println("Select a Customer:");
        for (int i = 0; i < costumers.size(); i++) {
            Customer c = costumers.get(i);
            System.out.printf("%d. %s %s %n", i + 1, c.getName().getFirstName(), c.getName().getLastName());
        }

        int index = readIntegerInput("Enter choice: ") - 1;
        if (index < 0 || index >= costumers.size()) {
            System.out.println("Invalid selection.");
            return;
        }

        long customerId = costumers.get(index).getInternID();

        String firstName = readStringInput("First Name: ");
        String lastName = readStringInput("Last Name: ");
        String position = readStringInput("Position: ");
        String email = readStringInput("Email: ");
        String phoneNumber = readStringInput("Phone Number: ");

        boolean success = controller.addCostumerRepresentative(
                customerId, firstName, lastName, position, email, phoneNumber);

        if (success) {
            System.out.println("Representative added successfully!");
        } else {
            System.out.println("Failed to add representative. Please check the input data.");
        }
    }

    private void listAllCustomers() {
        System.out.println("\n==== All Customers ====");

        List<Customer> customers = controller.getAllCostumers();

        if (customers == null || customers.isEmpty()) {
            System.out.println("No customers found.");
            return;
        }

        System.out.printf("%-5s | %-12s | %-10s | %-50s | %-12s%n",
                "ID", "Type", "Status", "Name", "VAT Number");
        System.out.println("----------------------------------------------------------------------");

        for (Customer customer : customers) {
            System.out.printf("%-5d | %-12s | %-10s | %-50s | %-12s%n",
                    customer.getInternID(),
                    customer.getType(),
                    customer.getStatus(),
                    customer.getName().getFirstName() + " " + customer.getName().getLastName(),
                    customer.getVatNumber());
        }
    }

    private void listCustomerRepresentatives() {
        System.out.println("\n==== Customer Representatives ====");

        List<Customer> costumers = controller.getAllCostumers();

        if (costumers.isEmpty()) {
            System.out.println("No customers found.");
            return;
        }

        System.out.println("Select a Customer:");
        for (int i = 0; i < costumers.size(); i++) {
            Customer c = costumers.get(i);
            System.out.printf("%d. %s %s %n", i + 1, c.getName().getFirstName(), c.getName().getLastName());
        }

        int index = readIntegerInput("Enter choice: ") - 1;
        if (index < 0 || index >= costumers.size()) {
            System.out.println("Invalid selection.");
            return;
        }

        long customerId = costumers.get(index).getInternID();

        List<RepresentativeDTO> representatives = controller.listCustomerRepresentatives(customerId);

        if (representatives == null || representatives.isEmpty()) {
            System.out.println("No representatives found for this customer.");
            return;
        }

        System.out.printf("%-5s | %-30s | %-15s | %-25s | %-15s | %-8s%n",
                "ID", "Name", "Position", "Email", "Phone", "Status");
        System.out.println("------------------------------------------------------------------------------------------------");

        for (RepresentativeDTO rep : representatives) {
            System.out.printf("%-5d | %-30s | %-15s | %-25s | %-15s | %-8s%n",
                    rep.internID,
                    rep.name.getFirstName() + " " + rep.name.getLastName(),
                    rep.position.getPosition(),
                    rep.email.getEmail(),
                    rep.phoneNumber != null ? rep.phoneNumber.getNumber() : "N/A",
                    rep.active ? "Active" : "Inactive");
        }
    }

    private void deactivateRepresentative() {
        System.out.println("\n==== Deactivate Representative ====");

        List<Customer> costumers = controller.getAllCostumers();
        if (costumers.isEmpty()) {
            System.out.println("No customers found.");
            return;
        }

        System.out.println("Select a Customer:");
        for (int i = 0; i < costumers.size(); i++) {
            Customer c = costumers.get(i);
            System.out.printf("%d. %s %s %n", i + 1, c.getName().getFirstName(), c.getName().getLastName());
        }

        int customerIndex = readIntegerInput("Enter choice: ") - 1;
        if (customerIndex < 0 || customerIndex >= costumers.size()) {
            System.out.println("Invalid selection.");
            return;
        }

        long customerId = costumers.get(customerIndex).getInternID();
        List<RepresentativeDTO> reps = controller.listCustomerRepresentatives(customerId);

        if (reps == null || reps.isEmpty()) {
            System.out.println("No representatives found for this customer.");
            return;
        }

        System.out.println("Select a Representative to deactivate:");
        for (int i = 0; i < reps.size(); i++) {
            RepresentativeDTO rep = reps.get(i);
            System.out.printf("%d. %s %s (ID: %d)%n", i + 1,
                    rep.name.getFirstName(), rep.name.getLastName(), rep.internID);
        }

        int repIndex = readIntegerInput("Enter choice: ") - 1;
        if (repIndex < 0 || repIndex >= reps.size()) {
            System.out.println("Invalid selection.");
            return;
        }

        long representativeId = reps.get(repIndex).internID;

        boolean success = controller.deativateRepresentative(customerId, representativeId);

        if (success) {
            System.out.println("Representative deactivated successfully!");
        } else {
            System.out.println("Failed to deactivate representative. Check if IDs are correct.");
        }
    }

    private void changeRepresentativePhone() {
        System.out.println("\n==== Change Representative Phone Number ====");

        List<Customer> costumers = controller.getAllCostumers();
        if (costumers.isEmpty()) {
            System.out.println("No customers found.");
            return;
        }

        System.out.println("Select a Customer:");
        for (int i = 0; i < costumers.size(); i++) {
            Customer c = costumers.get(i);
            System.out.printf("%d. %s %s %n", i + 1, c.getName().getFirstName(), c.getName().getLastName());
        }

        int customerIndex = readIntegerInput("Enter choice: ") - 1;
        if (customerIndex < 0 || customerIndex >= costumers.size()) {
            System.out.println("Invalid selection.");
            return;
        }

        long customerId = costumers.get(customerIndex).getInternID();
        List<RepresentativeDTO> reps = controller.listCustomerRepresentatives(customerId);

        if (reps == null || reps.isEmpty()) {
            System.out.println("No representatives found for this customer.");
            return;
        }

        System.out.println("Select a Representative:");
        for (int i = 0; i < reps.size(); i++) {
            RepresentativeDTO rep = reps.get(i);
            System.out.printf("%d. %s %s (ID: %d)%n", i + 1,
                    rep.name.getFirstName(), rep.name.getLastName(), rep.internID);
        }

        int repIndex = readIntegerInput("Enter choice: ") - 1;
        if (repIndex < 0 || repIndex >= reps.size()) {
            System.out.println("Invalid selection.");
            return;
        }

        long representativeId = reps.get(repIndex).internID;
        String newPhoneNumber = readStringInput("Enter New Phone Number: ");

        boolean success = controller.changePhoneNumber(customerId, representativeId, newPhoneNumber);

        if (success) {
            System.out.println("Phone number updated successfully!");
        } else {
            System.out.println("Failed to update phone number. Check if IDs are correct or if the format is valid.");
        }
    }

    private void changeRepresentativeEmail() {
        System.out.println("\n==== Change Representative Email ====");

        List<Customer> costumers = controller.getAllCostumers();
        if (costumers.isEmpty()) {
            System.out.println("No customers found.");
            return;
        }

        System.out.println("Select a Customer:");
        for (int i = 0; i < costumers.size(); i++) {
            Customer c = costumers.get(i);
            System.out.printf("%d. %s %s %n", i + 1, c.getName().getFirstName(), c.getName().getLastName());
        }

        int customerIndex = readIntegerInput("Enter choice: ") - 1;
        if (customerIndex < 0 || customerIndex >= costumers.size()) {
            System.out.println("Invalid selection.");
            return;
        }

        long customerId = costumers.get(customerIndex).getInternID();
        List<RepresentativeDTO> reps = controller.listCustomerRepresentatives(customerId);

        if (reps == null || reps.isEmpty()) {
            System.out.println("No representatives found for this customer.");
            return;
        }

        System.out.println("Select a Representative:");
        for (int i = 0; i < reps.size(); i++) {
            RepresentativeDTO rep = reps.get(i);
            System.out.printf("%d. %s %s (ID: %d)%n", i + 1,
                    rep.name.getFirstName(), rep.name.getLastName(), rep.internID);
        }

        int repIndex = readIntegerInput("Enter choice: ") - 1;
        if (repIndex < 0 || repIndex >= reps.size()) {
            System.out.println("Invalid selection.");
            return;
        }

        long representativeId = reps.get(repIndex).internID;
        String newEmail = readStringInput("Enter New Email: ");

        boolean success = controller.changeEmail(customerId, representativeId, newEmail);

        if (success) {
            System.out.println("Email updated successfully!");
        } else {
            System.out.println("Failed to update email. Check if IDs are correct or if the email format is valid.");
        }
    }


    private String readStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int readIntegerInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                int value = Integer.parseInt(scanner.nextLine().trim());
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }

    private long readLongInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                long value = Long.parseLong(scanner.nextLine().trim());
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }
}