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
            exit = handleMenuOption(readIntegerInput("Select an option: "));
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

    private boolean handleMenuOption(int option) {
        switch (option) {
            case 0:
                System.out.println("Exiting application. Goodbye!");
                return true;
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
            default:
                System.out.println("Invalid option. Please try again.");
        }
        return false;
    }

    private void createCustomer() {
        System.out.println("\n==== Create New Customer ====");
        String vatNumber = readStringInput("VAT Number: ");
        String street = readStringInput("Street: ");
        String city = readStringInput("City: ");
        String country = readStringInput("Country: ");
        String zipCode = readStringInput("Zip/Postal Code: ");
        String phoneNumber = readStringInput("Phone Number: ");
        String firstName = readStringInput("First Name: ");
        String lastName = readStringInput("Last Name: ");

        boolean customer = controller.createCostumer(
                getCustomerType(),
                getCustomerStatus(),
                vatNumber,
                street,
                city,
                country,
                zipCode,
                phoneNumber,
                firstName,
                lastName

        );

        if (customer && createRepresentative(controller.findCustomerByVat(vatNumber))) {
            System.out.println("Customer created successfully!");
            return;
        }
        System.out.println("Failed to create customer. Please check the input data.");
    }

    private TypeCostumer getCustomerType() {
        System.out.println("Select Customer Type:\n1. VIP\n2. REGULAR");
        return readIntegerInput("Enter choice: ") == 1 ? TypeCostumer.VIP : TypeCostumer.REGULAR;
    }

    private StatusCostumer getCustomerStatus() {
        System.out.println("Select Customer Status:\n1. CREATED\n2. INFRINGEMENT\n3. DELETED");
        return switch (readIntegerInput("Enter choice: ")) {
            case 1 -> StatusCostumer.CREATED;
            case 2 -> StatusCostumer.INFRINGEMENT;
            case 3 -> StatusCostumer.DELETED;
            default -> StatusCostumer.CREATED;
        };
    }

    private Customer selectCustomer() {
        List<Customer> customers = controller.getAllCostumers();
        if (customers.isEmpty()) {
            System.out.println("No customers found.");
            return null;
        }

        System.out.println("Select a Customer:");
        customers.forEach(c -> System.out.printf("%d. %s %s%n",
                customers.indexOf(c) + 1,
                c.getName().getFirstName(),
                c.getName().getLastName()));

        int index = readIntegerInput("Enter choice: ") - 1;
        return (index >= 0 && index < customers.size()) ? customers.get(index) : null;
    }

    private RepresentativeDTO selectRepresentative(long customerId) {
        List<RepresentativeDTO> reps = controller.listCustomerRepresentatives(customerId);
        if (reps == null || reps.isEmpty()) {
            System.out.println("No representatives found for this customer.");
            return null;
        }

        System.out.println("Select a Representative:");
        reps.forEach(rep -> System.out.printf("%d. %s %s (ID: %d)%n",
                reps.indexOf(rep) + 1,
                rep.name.getFirstName(),
                rep.name.getLastName(),
                rep.internID));

        int index = readIntegerInput("Enter choice: ") - 1;
        return (index >= 0 && index < reps.size()) ? reps.get(index) : null;
    }

    private void addRepresentative() {
        System.out.println("\n==== Add Representative to Customer ====");
        Customer customer = selectCustomer();
        if (customer == null) return;

        if (createRepresentative(customer.getInternID())) {
            System.out.println("Representative added successfully!");
        } else {
            System.out.println("Failed to add representative. Please check the input data.");
        }
    }

    private boolean createRepresentative(long customerId) {

        System.out.println("\n==== Create Representative ====");

        return controller.addCostumerRepresentative(
                customerId,
                readStringInput("First Name: "),
                readStringInput("Last Name: "),
                readStringInput("Position: "),
                readStringInput("Email: "),
                readStringInput("Phone Number: ")
        );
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
        System.out.println("-".repeat(90));

        customers.forEach(customer -> System.out.printf("%-5d | %-12s | %-10s | %-50s | %-12s%n",
                customer.getInternID(),
                customer.getType(),
                customer.getStatus(),
                customer.getName().getFirstName() + " " + customer.getName().getLastName(),
                customer.getVatNumber()));
    }

    private void listCustomerRepresentatives() {
        System.out.println("\n==== Customer Representatives ====");
        Customer customer = selectCustomer();
        if (customer == null) return;

        List<RepresentativeDTO> representatives = controller.listCustomerRepresentatives(customer.getInternID());
        if (representatives == null || representatives.isEmpty()) {
            System.out.println("No representatives found for this customer.");
            return;
        }

        System.out.printf("%-5s | %-30s | %-15s | %-25s | %-15s | %-8s%n",
                "ID", "Name", "Position", "Email", "Phone", "Status");
        System.out.println("-".repeat(100));

        representatives.forEach(rep -> System.out.printf("%-5d | %-30s | %-15s | %-25s | %-15s | %-8s%n",
                rep.internID,
                rep.name.getFirstName() + " " + rep.name.getLastName(),
                rep.position.getPosition(),
                rep.email.getEmail(),
                rep.phoneNumber != null ? rep.phoneNumber.getNumber() : "N/A",
                rep.active ? "Active" : "Inactive"));
    }

    private void deactivateRepresentative() {
        System.out.println("\n==== Deactivate Representative ====");
        Customer customer = selectCustomer();
        if (customer == null) return;

        RepresentativeDTO rep = selectRepresentative(customer.getInternID());
        if (rep == null) return;

        if (controller.deativateRepresentative(customer.getInternID(), rep.internID)) {
            System.out.println("Representative deactivated successfully!");
        } else {
            System.out.println("Failed to deactivate representative.");
        }
    }

    private void changeRepresentativePhone() {
        System.out.println("\n==== Change Representative Phone Number ====");
        Customer customer = selectCustomer();
        if (customer == null) return;

        RepresentativeDTO rep = selectRepresentative(customer.getInternID());
        if (rep == null) return;

        String newPhone = readStringInput("Enter New Phone Number: ");
        if (controller.changePhoneNumber(customer.getInternID(), rep.internID, newPhone)) {
            System.out.println("Phone number updated successfully!");
        } else {
            System.out.println("Failed to update phone number.");
        }
    }

    private void changeRepresentativeEmail() {
        System.out.println("\n==== Change Representative Email ====");
        Customer customer = selectCustomer();
        if (customer == null) return;

        RepresentativeDTO rep = selectRepresentative(customer.getInternID());
        if (rep == null) return;

        String newEmail = readStringInput("Enter New Email: ");
        if (controller.changeEmail(customer.getInternID(), rep.internID, newEmail)) {
            System.out.println("Email updated successfully!");
        } else {
            System.out.println("Failed to update email.");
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
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }
}