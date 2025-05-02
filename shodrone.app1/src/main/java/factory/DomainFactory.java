package factory;

import domain.figureCategory.Category;
import domain.figureCategory.Designation;
import domain.costumer.*;
import domain.representative.Position;
import domain.representative.Representative;
import domain.users.User;
import domain.valueObjects.Email;
import domain.valueObjects.Name;
import domain.valueObjects.Password;
import domain.valueObjects.PhoneNumber;
import utils.NotificationService;

import java.util.ArrayList;
import java.util.List;

public abstract class DomainFactory {

    public static User createUser(String password, String email, String name, String surname, String phoneNumber) {
        try {
            Email emailObj = new Email(email);
            Name nameObj = new Name(name, surname);
            PhoneNumber phoneNumberObj = new PhoneNumber(phoneNumber);
            Password passwordObj = new Password(password);
            return new User(emailObj, passwordObj, nameObj, phoneNumberObj);
        } catch (Exception e) {
            NotificationService.error("Error creating user: " + e.getMessage());
            return null;
        }
    }

    public static Customer createCostumer(TypeCostumer type, StatusCostumer status, String vatNumber, String street, String city, String country, String zipCode, String phoneNumber, String fname, String lname) {
        try {
            VatNumber vat = new VatNumber(vatNumber);
            Address address = createAddress(street, city, country, zipCode);
            PhoneNumber phone = new PhoneNumber(phoneNumber);
            Name name = new Name(fname, lname);
            List<Representative> representatives = new ArrayList<>();
            return new Customer(type, status, vat, address, phone, name, representatives);
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
            return null;
        }
    }

    public static Representative createRepresentative(String firstName, String lastName, String position, String email, String phoneNumber) {
        try {
            Name c = new Name(firstName, lastName);
            Position p = new Position(position);
            Email e = new Email(email);
            PhoneNumber phone = new PhoneNumber(phoneNumber);
            return new Representative(c, p, e, phone);
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
            return null;
        }
    }

    public static Address createAddress(String street, String city, String country, String zipCode) {
        try {
            Street streetObj = new Street(street);
            City cityObj = new City(city);
            Country countryObj = new Country(country);
            ZipCode zipCodeObj = new ZipCode(zipCode);
            Address address = new Address(streetObj, cityObj, countryObj, zipCodeObj);
            return address;
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
            return null;
        }
    }

    public static Category createCategory(String name) {
        try {
            Designation n = new Designation(name);
            Category cat = new Category(n);
            return cat;
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
            return null;
        }
    }
}
