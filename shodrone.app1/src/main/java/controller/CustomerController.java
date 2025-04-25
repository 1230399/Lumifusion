package controller;

import domain.costumer.Customer;
import domain.costumer.StatusCostumer;
import domain.costumer.TypeCostumer;
import repository.CustomerRepository;
import utils.NotificationService;

import java.util.List;

public class CustomerController {
    private final CustomerRepository customerRepository;

    public CustomerController() {
        customerRepository = new CustomerRepository();
    }

    public boolean createCostumer(TypeCostumer type, StatusCostumer status, String vatNumber, String street, String city, String country, String zipCode, String phoneNumber, String fname, String lname) {
        try {
            customerRepository.save(new Customer(type, status, vatNumber, street, city, country, zipCode, phoneNumber, fname, lname));
            return true;
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
            return false;
        }
    }

    public boolean addCostumerRepresentative(long cID, String firstName, String lastName, String position, String email, String phoneNumber) {
        try {
            Customer c = customerRepository.findById(cID);
            //check here if email exists in the system
            if (!c.addRepresentative(firstName, lastName, position, email, phoneNumber)) {
                return false;
            }
            customerRepository.save(c);
            //create the app user here
            return true;
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
            return false;
        }
    }

    public List<Customer> getAllCostumers() {
        return customerRepository.findAll();
    }
}
