package controller;

import domain.costumer.Customer;
import domain.costumer.StatusCostumer;
import domain.costumer.TypeCostumer;
import domain.representative.Representative;
import domainDTO.CustomerDTO;
import domainDTO.RepresentativeDTO;
import domainDTO.mapper.CustomerMapper;
import domainDTO.mapper.RepresentativeMapper;
import factory.DomainFactory;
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
            Customer a = DomainFactory.createCostumer(type, status, vatNumber, street, city, country, zipCode, phoneNumber, fname, lname);
            if (a == null) return false;
            customerRepository.save(a);
            return true;
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
            return false;
        }
    }

    public boolean addCostumerRepresentative(long cID, String firstName, String lastName, String position, String email, String phoneNumber) {
        try {
            Customer c = customerRepository.findById(cID);
            //if (userRepository.exists(email)) return false;
            //check here if email exists in the system
            Representative r = DomainFactory.createRepresentative(firstName, lastName, position, email, phoneNumber);
            if (c == null) return false;
            if (r == null) return false;
            if (!c.addRepresentative(r)) {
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

    public List<CustomerDTO> getAllCostumers() {
        //faltam tartamentos de exceções quando não há costumers
        //Falta o DTO do Customer
        return CustomerMapper.toDTOList(customerRepository.findAll());
    }

    public List<RepresentativeDTO> listCustomerRepresentatives(Long cID) {
        //faltam tartamentos de exceções quando não há o costumer, ou não tem representantes associados
        return RepresentativeMapper.toDTOList(customerRepository.findById(cID).getRepresentatives());
    }

    public boolean deativateRepresentative(Long cID, Long repID) {
        Representative r = customerRepository.getRepresentativeById(cID, repID);
        if (r != null) {
            r.disableEmployee();
            customerRepository.save(customerRepository.findById(cID));
            return true;
        } else {
            return false;
        }
    }

    public boolean changePhoneNumber(Long cID, Long repID, String newPhoneNumber) {
        Representative r = customerRepository.getRepresentativeById(cID, repID);
        if (r != null) {
            r.changePhoneNumber(newPhoneNumber);
            customerRepository.save(customerRepository.findById(cID));
            return true;
        } else {
            return false;
        }
    }

    public boolean changeEmail(Long cID, Long repID, String newMail) {
        Representative r = customerRepository.getRepresentativeById(cID, repID);
        if (r != null) {
            r.changeEmail(newMail);
            customerRepository.save(customerRepository.findById(cID));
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
}
