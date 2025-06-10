package controller;

import domain.costumer.Customer;
import domain.costumer.StatusCostumer;
import domain.costumer.TypeCostumer;
import domain.representative.Representative;
import domain.users.Role;
import domain.valueObjects.Email;
import domain.valueObjects.PhoneNumber;
import domainDTO.CustomerDTO;
import domainDTO.RepresentativeDTO;
import domainDTO.mapper.CustomerMapper;
import domainDTO.mapper.RepresentativeMapper;
import factory.DomainFactory;
import repository.CustomerRepository;
import repository.UserRepository;
import services.auditLog.ActionHistoryService;
import utils.NotificationService;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller for managing customers and their representatives in the system.
 * This class handles all customer-related operations including:
 * - Creating and managing customers
 * - Managing customer representatives
 * - Handling customer status changes
 * - Managing customer representative contact information
 * <p>
 * The controller maintains audit logs for all significant operations and
 * coordinates with the user management system for representative accounts.
 */
public class CustomerController {
    private final CustomerRepository customerRepository;
    private final UserManagementController userManagementController;
    private final UserRepository userRepository;
    private final ActionHistoryService actionHistoryService;

    /**
     * Constructs a new CustomerController.
     * Initializes the required repositories and services:
     * - CustomerRepository for customer data persistence
     * - UserRepository for user account management
     * - UserManagementController for user operations
     * - ActionHistoryService for audit logging
     */
    public CustomerController() {
        customerRepository = new CustomerRepository();
        userRepository = new UserRepository();
        userManagementController = new UserManagementController();
        actionHistoryService = new ActionHistoryService();
    }

    /**
     * Creates a new customer in the system with the specified details.
     * The operation is logged in the action history.
     *
     * @param type        The type of customer (e.g., INDIVIDUAL, CORPORATE)
     * @param status      The initial status of the customer
     * @param vatNumber   The customer's VAT identification number
     * @param street      The street address of the customer
     * @param city        The city where the customer is located
     * @param country     The country where the customer is located
     * @param zipCode     The postal/zip code of the customer's address
     * @param phoneNumber The contact phone number for the customer
     * @param fname       The customer's first name
     * @param lname       The customer's last name
     * @return true if the customer was successfully created, false if there was an error
     */
    public boolean createCostumer(TypeCostumer type, StatusCostumer status, String vatNumber, String street, String city, String country, String zipCode, String phoneNumber, String fname, String lname) {
        try {
            Customer a = DomainFactory.createCostumer(type, status, vatNumber, street, city, country, zipCode, phoneNumber, fname, lname);
            if (a == null) return false;
            customerRepository.save(a);
            actionHistoryService.logAction("CREATE", "CUSTOMER", "Customer " + fname + " " + vatNumber + " created.");
            return true;
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
            return false;
        }
    }

    /**
     * Adds a new representative to an existing customer and creates a corresponding user account.
     * The representative is associated with the customer and granted customer role permissions.
     * The operation is logged in the action history.
     *
     * @param cID         The unique identifier of the customer
     * @param firstName   The representative's first name
     * @param lastName    The representative's last name
     * @param position    The representative's position in the company
     * @param email       The representative's email address (used for authentication)
     * @param phoneNumber The representative's contact phone number
     * @param password    The initial password for the representative's user account
     * @return true if the representative was successfully added, false if there was an error
     * or if the email is already in use
     */
    public boolean addCostumerRepresentative(long cID, String firstName, String lastName, String position, String email, String phoneNumber, String password) {
        try {
            Customer c = customerRepository.findById(cID);
            if (userRepository.exists(new Email(email))) return false;
            Representative r = DomainFactory.createRepresentative(firstName, lastName, position, email, phoneNumber);
            if (c == null) return false;
            if (r == null) return false;
            if (!c.addRepresentative(r)) return false;
            customerRepository.save(c);
            if (!userManagementController.createUser(password, email, firstName, lastName, phoneNumber, List.of(Role.CUSTOMER)))
                return false;
            actionHistoryService.logAction("UPDATE", "REPRESENTATIVE", "Representative " + firstName + " " + email + " created. Customer associated: " + c.getVatNumber().getVat() + ".");
            return true;
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
            return false;
        }
    }

    /**
     * Gets all customers as DTOs.
     *
     * @return list of CustomerDTO
     */
    public List<CustomerDTO> getAllCostumers() {
        return CustomerMapper.toDTOList(customerRepository.findAll());
    }

    /**
     * Gets all valid customers as DTOs.
     *
     * @return list of CustomerDTO
     */
    public List<CustomerDTO> getAllValidCostumers() {
        List<Customer> active = new ArrayList<>();
        for (Customer customer : customerRepository.findAll()) {
            if (customer.getStatus() == StatusCostumer.CREATED) {
                active.add(customer);
            }
        }
        return CustomerMapper.toDTOList(active);
    }

    /**
     * Verifies if the customer is enabled.
     *
     * @return boolean of status Customer
     */
    public boolean isCustomerValidForOperations(Long id) {
        Customer customer = customerRepository.findById(id);
        return !(customer.getStatus() == StatusCostumer.DELETED || customer.getStatus() == StatusCostumer.INFRINGEMENT);
    }

    /**
     * Updates the status of a customer and logs the change.
     * Supports status changes to REGULARIZED, DELETED, and INFRINGEMENT.
     *
     * @param cID    The unique identifier of the customer
     * @param status The new status to set for the customer
     * @return true if the status was successfully updated, false if there was an error
     */
    public boolean changeStatus(Long cID, StatusCostumer status) {
        try {
            Customer customer = customerRepository.findById(cID);
            if (customer == null) return false;
            if (status == StatusCostumer.REGULARIZED) {
                customer.regularized();
            }
            if (status == StatusCostumer.DELETED) {
                customer.deleted();
            }
            if (status == StatusCostumer.INFRINGEMENT) {
                customer.infringement();
            }
            customerRepository.save(customer);
            actionHistoryService.logAction("UPDATE", "CUSTOMER", "Customer " + customer.getVatNumber() + " is now " + customer.getStatus() + ".");
            return true;
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
            return false;
        }
    }

    /**
     * Retrieves a list of all representatives associated with a specific customer.
     * Converts the domain objects to DTOs for safe data transfer.
     *
     * @param cID The unique identifier of the customer
     * @return A List of RepresentativeDTO objects, or null if the customer is not found
     */
    public List<RepresentativeDTO> listCustomerRepresentatives(Long cID) {
        if (customerRepository.findById(cID) == null) {
            NotificationService.error("Customer not found");
            return null;
        }
        return RepresentativeMapper.toDTOList(customerRepository.findById(cID).getRepresentatives());
    }

    /**
     * Deactivates a customer representative and disables their corresponding user account.
     * The operation is logged in the action history.
     *
     * @param cID   The unique identifier of the customer
     * @param repID The unique identifier of the representative
     * @return true if the representative was successfully deactivated, false if there was an error
     */
    public boolean deativateRepresentative(Long cID, Long repID) {
        Representative r = customerRepository.getRepresentativeById(cID, repID);
        if (r != null) {
            r.disableEmployee();
            customerRepository.save(customerRepository.findById(cID));
            if (!userManagementController.disableUser(userRepository.findByEmail(r.getEmail()).get().getId()))
                return false;
            actionHistoryService.logAction("UPDATE", "REPRESENTATIVE", "Representative " + r.getEmail().getEmail() + " disabled.");
            return true;
        } else {
            return false;
        }
    }

    /**
     * Updates the phone number for a customer representative.
     * Updates both the representative record and the corresponding user account.
     * The operation is logged in the action history.
     *
     * @param cID            The unique identifier of the customer
     * @param repID          The unique identifier of the representative
     * @param newPhoneNumber The new phone number to set
     * @return true if the phone number was successfully updated, false if there was an error
     */
    public boolean changePhoneNumber(Long cID, Long repID, String newPhoneNumber) {
        Representative r = customerRepository.getRepresentativeById(cID, repID);
        PhoneNumber a = r.getPhoneNumber();
        if (r != null) {
            Long oldUID = userRepository.findByEmail(r.getEmail()).get().getId();
            try {
                PhoneNumber d = new PhoneNumber(newPhoneNumber);
                r.changePhoneNumber(d);
            } catch (Exception e) {
                NotificationService.error(e.getMessage());
                return false;
            }
            customerRepository.save(customerRepository.findById(cID));
            if (!userManagementController.changePhone(oldUID, newPhoneNumber))
                return false;
            actionHistoryService.logAction("UPDATE", "REPRESENTATIVE", "Representative phone number " + r.getEmail().getEmail() + " altered from " + a.getNumber() + " to " + r.getPhoneNumber().getNumber() + ".");
            return true;
        } else {
            return false;
        }
    }

    /**
     * Updates the email address for a customer representative.
     * Updates both the representative record and the corresponding user account.
     * The operation is logged in the action history.
     *
     * @param cID     The unique identifier of the customer
     * @param repID   The unique identifier of the representative
     * @param newMail The new email address to set
     * @return true if the email was successfully updated, false if there was an error
     */
    public boolean changeEmail(Long cID, Long repID, String newMail) {
        Representative r = customerRepository.getRepresentativeById(cID, repID);
        Email a = r.getEmail();
        if (r != null) {
            Long oldUID = userRepository.findByEmail(r.getEmail()).get().getId();
            try {
                Email d = new Email(newMail);
                r.changeEmail(d);
            } catch (Exception e) {
                NotificationService.error(e.getMessage());
                return false;
            }
            customerRepository.save(customerRepository.findById(cID));
            if (!userManagementController.changeEmail(oldUID, newMail))
                return false;
            actionHistoryService.logAction("UPDATE", "REPRESENTATIVE", "Representative email altered from " + a.getEmail() + " to " + r.getEmail().getEmail() + ".");
            return true;
        } else {
            return false;
        }
    }

    /**
     * Retrieves a customer's unique identifier using their VAT number.
     *
     * @param vatNumber The VAT number of the customer to find
     * @return The customer's unique identifier, or null if no customer is found with the given VAT number
     */
    public Long findCustomerByVat(String vatNumber) {
        Customer customer = customerRepository.findByVatNumber(vatNumber);
        return customer.getInternID();
    }

    /**
     * Retrieves a customer's information by their unique identifier.
     * Converts the domain object to a DTO for safe data transfer.
     *
     * @param id The unique identifier of the customer
     * @return A CustomerDTO object containing the customer's information, or null if not found
     */
    public CustomerDTO findCustomerByID(Long id) {
        return CustomerMapper.toDTO(customerRepository.findById(id));
    }

    /**
     * Checks if an email address is already registered in the system.
     *
     * @param text The email address to verify
     * @return true if the email is already in use, false otherwise
     */
    public boolean verifyEmail(String text) {
        return userRepository.findAll().stream().anyMatch(user -> user.getEmail().getEmail().equals(text));
    }

    /**
     * Marks a customer as deleted in the system.
     * Updates the customer's status to DELETED and logs the operation.
     *
     * @param internID The unique identifier of the customer to delete
     */
    public void deleteCustomer(Long internID) {
        Customer c = customerRepository.findById(internID);
        if (c == null) {
            NotificationService.error("Customer not found");
            return;
        }
        try {
            c.removeCustomer(StatusCostumer.DELETED);
            customerRepository.save(c);
            actionHistoryService.logAction("UPDATE", "CUSTOMER", "Disabled customer " + c.getName() + ".");
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
        }
    }

}
