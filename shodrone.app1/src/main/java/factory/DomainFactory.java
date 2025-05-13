package factory;

import domain.catalogue.*;
import domain.costumer.*;
import domain.drone.Drone;
import domain.drone.RemovalReason;
import domain.drone.SerialNumber;
import domain.droneLanguage.DroneLanguage;
import domain.droneModel.DroneModel;
import domain.droneModel.DroneType;
import domain.droneModel.WindTolerance;
import domain.droneModel.WindToleranceLevel;
import domain.figureCategory.Category;
import domain.figureCategory.Designation;
import domain.representative.Position;
import domain.representative.Representative;
import domain.users.User;
import domain.valueObjects.*;
import domainDTO.FigureDTO;
import utils.NotificationService;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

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

    public static WindTolerance createWindTolerance(Map<Double, Double> windTolerances) {
        try {
            if (windTolerances == null || windTolerances.isEmpty()) {
                NotificationService.error("Wind tolerances cannot be null or empty");
                return null;
            }

            // Criar lista de níveis a partir do mapa
            List<WindToleranceLevel> levels = new ArrayList<>();

            for (Map.Entry<Double, Double> entry : windTolerances.entrySet()) {
                double windSpeed = entry.getKey();
                double tolerance = entry.getValue();

                if (windSpeed < 0) {
                    NotificationService.error("Wind speed thresholds cannot be negative");
                    return null;
                }
                if (tolerance < 0) {
                    NotificationService.error("Position tolerance values cannot be negative");
                    return null;
                }

                levels.add(new WindToleranceLevel(windSpeed, tolerance));
            }

            if (levels.size() < 3) {
                NotificationService.error("Wind tolerances must have at least 3 levels");
                return null;
            }

            // Ordenar por limite de vento ascendente
            levels.sort(Comparator.comparingDouble(WindToleranceLevel::getMaxWindSpeed));

            return new WindTolerance(levels);
        } catch (Exception e) {
            NotificationService.error("Error creating wind tolerance: " + e.getMessage());
            return null;
        }
    }


    public static DroneModel createDroneModel(String modelName, String description, WindTolerance windTolerance, DroneType droneType, DroneLanguage language) {
        try {

            if (windTolerance == null) {
                NotificationService.error("Wind tolerance settings cannot be null");
                return null;
            }

            if (description == null || description.trim().isEmpty()) {
                NotificationService.error("Description cannot be empty");
                return null;
            }


            if (droneType == null) {
                NotificationService.error("Drone type cannot be null");
                return null;
            }

            if (language == null) {
                NotificationService.error("Language cannot be null");
                return null;
            }


            return new DroneModel(modelName, description, windTolerance, droneType, language);
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
            return null;
        }
    }


    public static Drone createDrone(DroneModel droneModel, String serialNumber) {
        try {
            if (droneModel == null) {
                NotificationService.error("Drone model cannot be null");
                return null;
            }

            if (serialNumber == null || serialNumber.trim().isEmpty()) {
                NotificationService.error("Serial number cannot be empty");
                return null;
            }

            SerialNumber serialNumberObj = new SerialNumber(serialNumber);
            Drone drone = new Drone(serialNumberObj, droneModel);
            droneModel.addDrone(drone);
            return drone;
        } catch (Exception e) {
            NotificationService.error("Error creating drone: " + e.getMessage());
            return null;
        }
    }

    public static DroneLanguage createDroneLanguage(String language, String version) {
        try {
            if (language == null || language.trim().isEmpty()) {
                NotificationService.error("Language name cannot be empty");
                return null;
            }

            if (version == null || version.trim().isEmpty()) {
                NotificationService.error("Language version cannot be empty");
                return null;
            }

            return new DroneLanguage(language, version);
        } catch (Exception e) {
            NotificationService.error("Error creating drone language: " + e.getMessage());
            return null;
        }
    }


    public static DroneType createDroneType(String name, String description) {
        try {
            if (name == null || name.trim().isEmpty()) {
                NotificationService.error("Drone type name cannot be empty");
                return null;
            }
            if (description == null || description.trim().isEmpty()) {
                NotificationService.error("Description cannot be empty");
                return null;
            }
            return new DroneType(name, description);
        } catch (Exception e) {
            NotificationService.error("Error creating drone type: " + e.getMessage());
            return null;
        }
    }
    public static Figure createFigure(String strCatalogCode, String strVersion, FigureStyle figureStyle, FigureType figureType, String strDescription, int IntDuration, String strDslCode, String strDslVersion, List <Category> listCategory, Customer customer) {
        try {
            CatalogCode catalogCode = new CatalogCode(strCatalogCode);
            Version version = new Version(strVersion);
            Description description = new Description(strDescription);
            Duration duration = new Duration(IntDuration);
            DSLCode dslCode =  new DSLCode(strDslCode);
            DSLVersion dslVersion = new DSLVersion(strDslVersion);
            return  new Figure(catalogCode,version,figureStyle,figureType,description,duration,dslCode,dslVersion,listCategory,customer);
        }catch (Exception e) {
            NotificationService.error("Error creating figure: " + e.getMessage());
            return null;
        }
    }




    public static RemovalReason createReason(String reason) {
        try{
            return new RemovalReason(reason);
        }catch (Exception e){
            NotificationService.error("Error creating reason: " + e.getMessage());
            return null;
        }
    }
}
