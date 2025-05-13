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
import utils.NotificationService;

import java.util.List;

public class CustomerController {
    private final CustomerRepository customerRepository;
    private final UserManagementController userManagementController;
    private final UserRepository userRepository;

    public CustomerController() {
        customerRepository = new CustomerRepository();
        userRepository = new UserRepository();
        userManagementController = new UserManagementController();
    }

    public boolean createCostumer(TypeCostumer type, StatusCostumer status, String vatNumber, String street, String city, String country, String zipCode, String phoneNumber, String fname, String lname) {
        try {
            Customer a = DomainFactory.createCostumer(type, status, vatNumber, street, city, country, zipCode, phoneNumber, fname, lname);
            if (a == null) return false;
            customerRepository.save(a);
            return true;
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
            return false;
        }
    }

    public boolean addCostumerRepresentative(long cID, String firstName, String lastName, String position, String email, String phoneNumber, String password) {
        try {
            Customer c = customerRepository.findById(cID);
            if (userRepository.exists(new Email(email))) return false;
            Representative r = DomainFactory.createRepresentative(firstName, lastName, position, email, phoneNumber);
            if (c == null) return false;
            if (r == null) return false;
            if (!c.addRepresentative(r)) return false;
            customerRepository.update(c);

            return userManagementController.createUser(password, email, firstName, lastName, phoneNumber, List.of(Role.CUSTOMER));
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
            return false;
        }
    }

    public List<CustomerDTO> getAllCostumers() {
        return CustomerMapper.toDTOList(customerRepository.findAll());
    }

    public List<RepresentativeDTO> listCustomerRepresentatives(Long cID) {
        if (customerRepository.findById(cID) == null) {
            NotificationService.error("Customer not found");
            return null;
        }
        return RepresentativeMapper.toDTOList(customerRepository.findById(cID).getRepresentatives());
    }

    public boolean deativateRepresentative(Long cID, Long repID) {
        Representative r = customerRepository.getRepresentativeById(cID, repID);
        if (r != null) {
            r.disableEmployee();
            customerRepository.save(customerRepository.findById(cID));
            if (!userManagementController.disableUser(userRepository.findByEmail(r.getEmail()).get().getId()))
                return false;
            return true;
        } else {
            return false;
        }
    }

    public boolean changePhoneNumber(Long cID, Long repID, String newPhoneNumber) {
        Representative r = customerRepository.getRepresentativeById(cID, repID);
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
            return true;
        } else {
            return false;
        }
    }

    public boolean changeEmail(Long cID, Long repID, String newMail) {
        Representative r = customerRepository.getRepresentativeById(cID, repID);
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
            return true;
        } else {
            return false;
        }
    }

    public Long findCustomerByVat(String vatNumber) {
        for (Customer ct : customerRepository.findAll()) {
            if (ct.getVatNumber().getVat().equals(vatNumber)) {
                return ct.getInternID();
            }
        }
        return null;
    }

    public CustomerDTO findCustomerByID(Long id) {
        for (Customer ct : customerRepository.findAll()) {
            if (ct.getInternID() == id) {
                return CustomerMapper.toDTO(ct);
            }
        }
        return null;
    }

    public boolean verifyEmail(String text) {
        return userRepository.findAll().stream().anyMatch(user -> user.getEmail().getEmail().equals(text));
    }
}
