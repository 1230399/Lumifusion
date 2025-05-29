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
 * Controller for managing customers and their representatives.
 */
public class CustomerController {
    private final CustomerRepository customerRepository;
    private final UserManagementController userManagementController;
    private final UserRepository userRepository;
    private final ActionHistoryService actionHistoryService;

    /**
     * Constructs a CustomerController and initializes repositories.
     */
    public CustomerController() {
        customerRepository = new CustomerRepository();
        userRepository = new UserRepository();
        userManagementController = new UserManagementController();
        actionHistoryService = new ActionHistoryService();
    }

    /**
     * Creates a new customer and saves it to the repository.
     *
     * @param type        the customer type
     * @param status      the customer status
     * @param vatNumber   the VAT number
     * @param street      the street address
     * @param city        the city
     * @param country     the country
     * @param zipCode     the zip code
     * @param phoneNumber the phone number
     * @param fname       first name
     * @param lname       last name
     * @return true if created successfully, false otherwise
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
     * Adds a representative to a customer and creates a corresponding user.
     *
     * @param cID         customer ID
     * @param firstName   representative's first name
     * @param lastName    representative's last name
     * @param position    representative's position
     * @param email       representative's email
     * @param phoneNumber representative's phone number
     * @param password    representative's password
     * @return true if added successfully, false otherwise
     */
    public boolean addCostumerRepresentative(long cID, String firstName, String lastName, String position, String email, String phoneNumber, String password) {
        try {
            Customer c = customerRepository.findById(cID);
            if (userRepository.exists(new Email(email))) return false;
            Representative r = DomainFactory.createRepresentative(firstName, lastName, position, email, phoneNumber);
            if (c == null) return false;
            if (r == null) return false;
            if (!c.addRepresentative(r)) return false;
            customerRepository.update(c);
            if (!userManagementController.createUser(password, email, firstName, lastName, phoneNumber, List.of(Role.CUSTOMER)))
                return false;
            actionHistoryService.logAction("ASSOCIATE", "REPRESENTATIVE", "Representative " + firstName + " " + email + " created. Customer associated: " + c.getVatNumber().getVat() + ".");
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
        actionHistoryService.logAction("REQUEST", "CUSTOMER", "Request access to the database to access the list of all clients.");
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
        actionHistoryService.logAction("REQUEST", "CUSTOMER", "Request access to the database to access the list of all valid clients.");
        return CustomerMapper.toDTOList(active);
    }

    /**
     * Verifies if the customer is enabled.
     *
     * @return boolean of status Customer
     */
    public boolean verifyIdValidity(Long id) {
        Customer customer = customerRepository.findById(id);
        actionHistoryService.logAction("REQUEST", "CUSTOMER", "Request for access to the database to check customer validity.");
        return customer.getStatus() == StatusCostumer.DELETED || customer.getStatus() == StatusCostumer.INFRINGEMENT;
    }

    /**
     * Lists all representatives for a given customer.
     *
     * @param cID customer ID
     * @return list of RepresentativeDTO, or null if customer not found
     */
    public List<RepresentativeDTO> listCustomerRepresentatives(Long cID) {
        if (customerRepository.findById(cID) == null) {
            NotificationService.error("Customer not found");
            return null;
        }
        actionHistoryService.logAction("REQUEST", "REPRESENTATIVE", "Request access to the database to access the list of all valid client's representatives.");
        return RepresentativeMapper.toDTOList(customerRepository.findById(cID).getRepresentatives());
    }

    /**
     * Deactivates a representative and disables the corresponding user.
     *
     * @param cID   customer ID
     * @param repID representative ID
     * @return true if deactivated, false otherwise
     */
    public boolean deativateRepresentative(Long cID, Long repID) {
        Representative r = customerRepository.getRepresentativeById(cID, repID);
        if (r != null) {
            r.disableEmployee();
            customerRepository.save(customerRepository.findById(cID));
            if (!userManagementController.disableUser(userRepository.findByEmail(r.getEmail()).get().getId()))
                return false;
            actionHistoryService.logAction("DISABLE", "REPRESENTATIVE", "Representative " + r.getEmail().getEmail() + " disabled.");
            return true;
        } else {
            return false;
        }
    }

    /**
     * Changes the phone number of a representative and updates the user.
     *
     * @param cID            customer ID
     * @param repID          representative ID
     * @param newPhoneNumber new phone number
     * @return true if changed, false otherwise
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
            actionHistoryService.logAction("CHANGE", "REPRESENTATIVE", "Representative phone number " + r.getEmail().getEmail() + " altered from " + a.getNumber() + " to " + r.getPhoneNumber().getNumber() + ".");
            return true;
        } else {
            return false;
        }
    }

    /**
     * Changes the email of a representative and updates the user.
     *
     * @param cID     customer ID
     * @param repID   representative ID
     * @param newMail new email
     * @return true if changed, false otherwise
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
            actionHistoryService.logAction("CHANGE", "REPRESENTATIVE", "Representative email altered from " + a.getEmail() + " to " + r.getEmail().getEmail() + ".");
            return true;
        } else {
            return false;
        }
    }

    /**
     * Finds a customer ID by VAT number.
     *
     * @param vatNumber the VAT number
     * @return the customer ID, or null if not found
     */
    public Long findCustomerByVat(String vatNumber) {
        actionHistoryService.logAction("REQUEST", "CUSTOMER", "Request access to the database to access the list of all clients.");
        for (Customer ct : customerRepository.findAll()) {
            if (ct.getVatNumber().getVat().equals(vatNumber)) {
                return ct.getInternID();
            }
        }
        return null;
    }

    /**
     * Finds a customer DTO by ID.
     *
     * @param id the customer ID
     * @return the CustomerDTO, or null if not found
     */
    public CustomerDTO findCustomerByID(Long id) {
        actionHistoryService.logAction("REQUEST", "CUSTOMER", "Request access to the database to access the list of all clients.");
        for (Customer ct : customerRepository.findAll()) {
            if (ct.getInternID() == id) {
                return CustomerMapper.toDTO(ct);
            }
        }
        return null;
    }

    /**
     * Checks if an email is already used by any user.
     *
     * @param text the email to check
     * @return true if the email exists, false otherwise
     */
    public boolean verifyEmail(String text) {
        actionHistoryService.logAction("REQUEST", "CUSTOMER", "Request access to the database to validate email existence.");
        return userRepository.findAll().stream().anyMatch(user -> user.getEmail().getEmail().equals(text));
    }

    public void deleteCustomer(Long internID) {
        Customer c = customerRepository.findById(internID);
        if (c == null) {
            NotificationService.error("Customer not found");
            return;
        }
        try {
            c.removeCustomer(StatusCostumer.DELETED);
            customerRepository.update(c);
            actionHistoryService.logAction("DISABLE", "CUSTOMER", "Disabled customer " + c.getName() + ".");
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
        }
    }

}
