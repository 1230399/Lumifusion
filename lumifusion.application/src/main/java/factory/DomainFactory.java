package factory;

import domain.catalogue.CatalogCode;
import domain.catalogue.Figure;
import domain.catalogue.FigureType;
import domain.catalogue.Version;
import domain.costumer.*;
import domain.drone.Drone;
import domain.drone.RemovalReason;
import domain.drone.SerialNumber;
import domain.droneLanguage.DroneLanguage;
import domain.droneModel.*;
import domain.figureCategory.Category;
import domain.maintenance.MaintenanceType;
import domain.plugin.Plugin;
import domain.plugin.PluginType;
import domain.proposalTemplate.Document;
import domain.representative.Position;
import domain.representative.Representative;
import domain.showProposal.*;
import domain.showRequest.*;
import domain.users.Password;
import domain.users.User;
import domain.valueObjects.*;
import utils.MecanograficCodeGenerator;
import utils.NotificationService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Factory class responsible for creating domain entities and value objects.
 * Provides centralized, validated object creation for all domain objects in the system.
 * <p>
 * This factory implements the Factory pattern to encapsulate object creation logic and ensures:
 * - Proper validation of all input parameters
 * - Consistent error handling through NotificationService
 * - Single responsibility for object creation
 * - Reduced coupling between domain objects
 * <p>
 * Supported domain object categories:
 * - Users and authentication
 * - Customers and representatives
 * - Drones and drone models
 * - Show requests and proposals
 * - Figures and categories
 * - Value objects and identifiers
 * <p>
 * All methods return null and log an error message if creation fails.
 */
public abstract class DomainFactory {

    /**
     * Creates a new User entity with the specified credentials and personal information.
     *
     * @param password    the user's password (must meet security requirements)
     * @param email       the user's email address (must be valid format)
     * @param name        the user's first name (cannot be empty)
     * @param surname     the user's last name (cannot be empty)
     * @param phoneNumber the user's phone number (must be valid format)
     * @param needDomain  whether the email needs domain validation
     * @return a new User instance if successful, null if validation fails
     */
    public static User createUser(String password, String email, String name, String surname, String phoneNumber, boolean needDomain) {
        try {
            Email emailObj = new Email(email, needDomain);
            Name nameObj = new Name(name, surname);
            PhoneNumber phoneNumberObj = new PhoneNumber(phoneNumber);
            Password passwordObj = new Password(password);
            return new User(emailObj, passwordObj, nameObj, phoneNumberObj);
        } catch (Exception e) {
            NotificationService.error("Error creating user: " + e.getMessage());
            return null;
        }
    }

    /**
     * Creates a new Customer entity with complete business and contact information.
     *
     * @param type        the customer's business type
     * @param status      the customer's current status
     * @param vatNumber   the customer's VAT/tax identification number
     * @param street      the street address
     * @param city        the city name
     * @param country     the country name
     * @param zipCode     the postal/zip code
     * @param phoneNumber the contact phone number
     * @param fname       the contact person's first name
     * @param lname       the contact person's last name
     * @return a new Customer instance if successful, null if validation fails
     */
    public static Customer createCostumer(TypeCostumer type, StatusCostumer status, String vatNumber,
                                          String street, String city, String country, String zipCode,
                                          String phoneNumber, String fname, String lname) {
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

    /**
     * Creates a new Representative entity for a customer organization.
     *
     * @param firstName   the representative's first name
     * @param lastName    the representative's last name
     * @param position    the representative's position in the organization
     * @param email       the representative's email address
     * @param phoneNumber the representative's contact number
     * @return a new Representative instance if successful, null if validation fails
     */
    public static Representative createRepresentative(String firstName, String lastName, String position,
                                                      String email, String phoneNumber) {
        try {
            Name c = new Name(firstName, lastName);
            Position p = new Position(position);
            Email e = new Email(email, false);
            PhoneNumber phone = new PhoneNumber(phoneNumber);
            return new Representative(c, p, e, phone);
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
            return null;
        }
    }

    /**
     * Creates an Address value object.
     *
     * @param street  The street name and number
     * @param city    The city name
     * @param country The country name
     * @param zipCode The postal/zip code
     * @return The Address object if creation succeeds, null otherwise
     */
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

    /**
     * Creates a Category entity.
     *
     * @param name The designation/name for the category
     * @return The Category object if creation succeeds, null otherwise
     */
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

    /**
     * Creates a MaintenanceType entity.
     *
     * @param abbr        The abbreviated name/code for the maintenance type
     * @param description A detailed description of the maintenance type
     * @return The MaintenanceType object if creation succeeds, null otherwise
     */
    public static MaintenanceType createMaintenanceType(String abbr, String description) {
        try {
            Description desc = new Description(description);
            Designation designation = new Designation(abbr);
            return new MaintenanceType(designation, desc);
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
            return null;
        }
    }

    /**
     * Creates a WindTolerance value object from a map of wind speeds to tolerances.
     *
     * @param windTolerances the map of wind speed to tolerance
     * @return the WindTolerance or null if error
     */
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

    /**
     * Creates a DroneModel entity.
     *
     * @param modelName     the model name
     * @param description   the description
     * @param windTolerance the wind tolerance
     * @param droneType     the drone type
     * @param language      the drone language
     * @return the DroneModel or null if error
     */
    public static DroneModel createDroneModel(ModelName modelName, String description, WindTolerance windTolerance, DroneType droneType, DroneLanguage language) {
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


            return new DroneModel(modelName, new Description(description), windTolerance, droneType, language);
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
            return null;
        }
    }

    /**
     * Creates a Drone entity.
     *
     * @param droneModel   the drone model
     * @param serialNumber the serial number
     * @return the Drone or null if error
     */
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

    /**
     * Creates a DroneLanguage entity.
     *
     * @param language    the language name
     * @param version     the version
     * @param plugin      the code
     * @param grammarName the grammar name
     * @return the DroneLanguage or null if error
     */
    public static DroneLanguage createDroneLanguage(String language, String version, String plugin, String grammarName) {
        try {
            if (language == null || language.trim().isEmpty()) {
                NotificationService.error("Language name cannot be empty");
                return null;
            }

            if (version == null || version.trim().isEmpty()) {
                NotificationService.error("Language version cannot be empty");
                return null;
            }
            G4File g4File = new G4File(grammarName, plugin);
            Plugin pluginCode = new Plugin(PluginType.DRONE_LANGUAGE, g4File);
            return new DroneLanguage(language, version, pluginCode);
        } catch (Exception e) {
            NotificationService.error("Error creating drone language: " + e.getMessage());
            return null;
        }
    }

    /**
     * Creates a DroneType entity.
     *
     * @param name        the type name
     * @param description the description
     * @return the DroneType or null if error
     */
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

    /**
     * Creates a Figure entity.
     *
     * @param strCatalogCode the catalog code
     * @param strVersion     the version
     * @param figureType     the type
     * @param strDescription the description
     * @param IntDuration    the duration in seconds
     * @param strDslCode     the DSL code file
     * @param strDslVersion  the DSL version
     * @param listCategory   the list of categories
     * @return the Figure or null if error
     */
    public static Figure createFigure(String strCatalogCode, String strVersion, FigureType figureType, String strDescription, int IntDuration, String strDslCode, String strDslVersion, List<Category> listCategory) {
        try {
            CatalogCode catalogCode = new CatalogCode(strCatalogCode);
            Version version = new Version(strVersion);
            Description description = new Description(strDescription);
            Duration duration = new Duration(IntDuration);
            DSLCode dslCode = new DSLCode(strDslCode);
            domain.valueObjects.DSLVersion dslVersion = new domain.valueObjects.DSLVersion(strDslVersion);
            return new Figure(catalogCode, version, figureType, description, duration, dslCode, dslVersion, listCategory);
        } catch (Exception e) {
            System.out.println("Error creating figure: " + e.getMessage());
            NotificationService.error("Error creating figure: " + e.getMessage());
            return null;
        }
    }

    /**
     * Creates a RemovalReason value object.
     *
     * @param reason the reason string
     * @return the RemovalReason or null if error
     */
    public static RemovalReason createReason(String reason) {
        try {
            return new RemovalReason(reason);
        } catch (Exception e) {
            NotificationService.error("Error creating reason: " + e.getMessage());
            return null;
        }
    }

    /**
     * Cria uma nova instância de {@link ShowRequest} com os parâmetros fornecidos.
     *
     * @param customer             o cliente associado ao pedido de espetáculo
     * @param numberOfDrones       o número de drones a serem usados no espetáculo
     * @param duration             a duração do espetáculo (em minutos)
     * @param schedule             a data do espetáculo
     * @param hours                a hora do espetáculo
     * @param latitude             a latitude do local do espetáculo
     * @param longitude            a longitude do local do espetáculo
     * @param description          a descrição geral do espetáculo
     * @param hasNewFigure         indica se há uma nova figura no espetáculo
     * @param newFigureDescription a descrição da nova figura, pode ser {@code null}
     * @param order                o número do pedido para gerar um identificador customizado
     * @return uma nova instância de {@link ShowRequest} ou {@code null} se ocorrer algum erro durante a criação
     */
    public static ShowRequest createShowRequest(Customer customer, Integer numberOfDrones,
                                                Integer duration,
                                                LocalDate schedule,
                                                LocalTime hours,
                                                double latitude,
                                                double longitude,
                                                List<Figure> figures,
                                                String description,
                                                boolean hasNewFigure,
                                                String newFigureDescription,
                                                int order) {

        try {
            NumberOfDrones numberOfDrone = new NumberOfDrones(numberOfDrones);
            Duration durationObj = new Duration(duration);
            Schedule scheduleObj = new Schedule(schedule, hours);
            Geolocation geolocationObj = new Geolocation(latitude, longitude);
            Description descriptionObj = new Description(description);

            Description newDescriptionObj = newFigureDescription != null && !newFigureDescription.isBlank() ? new Description(newFigureDescription) : null;

            ShowRequestIdentifier i = new ShowRequestIdentifier(MecanograficCodeGenerator.generateUpcomingMecanograficCodeWithYear(order, schedule.getYear(), "SR"));
            //ShowRequestIdentifier i = ShowRequestIdentifier.generateCustomIdentifier(order, schedule.getYear());

            return new ShowRequest(
                    i, customer, numberOfDrone, durationObj, scheduleObj, geolocationObj, figures,
                    descriptionObj, hasNewFigure, newDescriptionObj
            );

        } catch (Exception e) {
            NotificationService.error("Error creating show request: " + e.getMessage());
            return null;
        }
    }

    /**
     * Creates a {@link ShowProposal} object using the provided data.
     * Wraps the construction logic and handles exceptions by logging errors and returning {@code null} if any issue occurs.
     *
     * @param showRequest    the {@link ShowRequest} object containing basic request details
     * @param numberOfDrones the number of drones to be used in the show
     * @param date           the date of the scheduled show
     * @param time           the time of the scheduled show
     * @param template1      the {@link Document} template associated with the proposal
     * @param timex          the duration of the show in minutes
     * @param euro           the price in euros
     * @param latitude       the latitude coordinate of the show's location
     * @param longitude      the longitude coordinate of the show's location
     * @return a fully constructed {@link ShowProposal} object, or {@code null} if an error occurred during creation
     */
    public static ShowProposal createShowProposal(ShowRequest showRequest, int numberOfDrones, LocalDate date, LocalTime time, Document template1, int timex, double euro, double latitude, double longitude, int order, String grammarName, String grammarContent) {
        try {
            ShowProposalIdentifier i = new ShowProposalIdentifier(MecanograficCodeGenerator.generateUpcomingMecanograficCodeWithYear(order, date.getYear(), "SP"));

            NumberOfDrones numberOfDrone = new NumberOfDrones(numberOfDrones);
            Schedule schedule = new Schedule(date, time);
            Document template = template1;
            Duration duration = new Duration(timex);
            Price price = new Price(euro);
            Geolocation geolocation = new Geolocation(latitude, longitude);
            G4File g4 = new G4File(grammarName, grammarContent);
            Plugin plugin = new Plugin(PluginType.SHOW_DSL, g4);

            return new ShowProposal(i, showRequest, numberOfDrone, schedule, duration, price, geolocation, template, plugin);

        } catch (Exception e) {
            NotificationService.error("Error creating show proposal: " + e.getMessage());
            return null;
        }
    }

    /**
     * Creates a {@link Document} template object with the specified content and metadata.
     * Logs an error and returns {@code null} if template creation fails.
     *
     * @param name            the name of the template
     * @param templateContent the raw content of the template
     * @param description     a brief description of the template's purpose
     * @param language        the language used in the template
     * @return a {@link Document} object, or {@code null} if an error occurred during creation
     */
    public static Document createTemplate(String name, String templateContent, String description, String language, String pluginCode, String grammarName) {
        try {
            G4File g4File = new G4File(grammarName, pluginCode);
            Plugin plugin = new Plugin(PluginType.PROPOSAL, g4File);
            return new Document(name, templateContent, description, language, plugin);
        } catch (Exception e) {
            NotificationService.error("Error creating template: " + e.getMessage());
            return null;
        }
    }

    /**
     * Creates a list of {@link AssociatedFigure} objects based on the provided mapping between
     * {@link DroneModel} instances and their associated type identifiers.
     *
     * <p>For each entry in the map, a {@code DroneTypeModel} is created for every string in the associated list.
     * This allows for a one-to-many relationship between a single {@code DroneModel} and multiple type strings.</p>
     *
     * @param asso  a map where each key is a {@link DroneModel} and the value is a list of type identifiers (strings)
     *              associated with that model
     * @param index the index of the figure to add
     * @return a list of {@link AssociatedFigure} objects representing the associations, or {@code null} if an error occurs
     */
    public static List<AssociatedFigure> createFigureAssociation(Map<DroneModel, List<String>> asso, Figure toAdd, int index) {
        try {
            List<AssociatedFigure> associatedFigures = new ArrayList<>();
            for (Map.Entry<DroneModel, List<String>> entry : asso.entrySet()) {
                for (String x : entry.getValue()) {
                    associatedFigures.add(new AssociatedFigure(entry.getKey(), x, toAdd, index));
                }
            }
            return associatedFigures;
        } catch (Exception e) {
            NotificationService.error("Error creating association of drone types and models: " + e.getMessage());
            return null;
        }
    }

    /**
     * Creates a new instance of {@link DSLCode} by copying the code from the provided {@code dslCode}.
     * <p>
     * If an error occurs during the creation, an error notification is sent and {@code null} is returned.
     * </p>
     *
     * @param dslCode the {@link DSLCode} instance to copy the code from
     * @return a new {@link DSLCode} instance with the same code as the input, or {@code null} if an error occurs
     */
    public static DSLCode createShowDSL(DSLCode dslCode) {
        try {
            return new DSLCode(dslCode.getCode());
        } catch (Exception e) {
            NotificationService.error("Error creating show DSL: " + e.getMessage());
            return null;
        }
    }

    /**
     * Creates a list containing a single association between a {@link DroneModel} and its quantity.
     * <p>
     * This method wraps the provided {@code DroneModel} and {@code quantity} into a {@link DroneModelQuantity}
     * object and returns it as a singleton list. If an exception occurs during the process, an error notification
     * is sent and {@code null} is returned.
     * </p>
     *
     * @param model    the {@link DroneModel} to associate
     * @param quantity the quantity of the drone model
     * @return a list containing one {@link DroneModelQuantity} association, or {@code null} if an error occurs
     */
    public static List<DroneModelQuantity> createDroneModelAssociation(DroneModel model, int quantity) {
        try {
            List<DroneModelQuantity> association = new ArrayList<>();
            association.add(new DroneModelQuantity(model, quantity));
            return association;
        } catch (Exception e) {
            NotificationService.error("Error creating drone model quantity: " + e.getMessage());
            return null;
        }
    }
}
