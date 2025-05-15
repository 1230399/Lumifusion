package hello;

import controller.*;
import domain.catalogue.FigureStyle;
import domain.catalogue.FigureType;
import domain.costumer.Customer;
import domain.costumer.StatusCostumer;
import domain.costumer.TypeCostumer;
import domain.droneLanguage.DroneLanguage;
import domain.figureCategory.Category;
import domain.figureCategory.Designation;
import domain.users.Role;
import domainDTO.CustomerDTO;
import domainDTO.ShowRequestDTO;
import factory.DomainFactory;
import repository.CustomerRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public abstract class BootstrapData {
    private static CustomerController customerController = new CustomerController();
    private static UserManagementController userManagementController = new UserManagementController();
    private static DroneController droneController = new DroneController();
    private static FigureCategoryController figureCategoryController = new FigureCategoryController();
    private static ShowRequestController showRequestController = new ShowRequestController();


    public static void initialize() {
        addCostumsAdnReps();
        addUsers();
        addDroneTypes();
        addDroneLanguage();
        addDroneModel();
        addDrones();
        addCategories();
        addFigures();
        addShowRequests();
    }


    private static void addCategories() {
        figureCategoryController.addFigureCategory("Birthday");
        figureCategoryController.addFigureCategory("Graduation");
        figureCategoryController.addFigureCategory("Corporate");
        figureCategoryController.addFigureCategory("Family");
        figureCategoryController.addFigureCategory("Travel");
        figureCategoryController.addFigureCategory("Nature");
        figureCategoryController.addFigureCategory("Fashion");
        figureCategoryController.addFigureCategory("Sports");
        figureCategoryController.addFigureCategory("Pets");
        figureCategoryController.addFigureCategory("Art");
        figureCategoryController.addFigureCategory("Architecture");
        figureCategoryController.addFigureCategory("Food");
        figureCategoryController.addFigureCategory("Newborn");
        figureCategoryController.addFigureCategory("Anniversary");
        figureCategoryController.addFigureCategory("Music");
        figureCategoryController.addFigureCategory("Documentary");
    }

    protected static void addDroneTypes() {
        boolean success1 = droneController.createDroneType("Helicopter", "Have 4 rotors");
        boolean success2 = droneController.createDroneType("Quadcopter", "Have 4 rotors");
        boolean success3 = droneController.createDroneType("Fixed-wing", "Have 2 rotors");
        boolean success4 = droneController.createDroneType("Multi rotor", "Have more than 4 rotors");
        boolean success5 = droneController.createDroneType("VTOL", "Have 4 rotors and can take off and land vertically");
        boolean success6 = droneController.createDroneType("Hybrid", "Have 4 rotors and can take off and land vertically");
    }

    protected static void addDroneLanguage() {
        DroneLanguage droneLanguage1 = DomainFactory.createDroneLanguage("Python", "1.0");
        DroneLanguage droneLanguage2 = DomainFactory.createDroneLanguage("Java", "1.0");
        DroneLanguage droneLanguage3 = DomainFactory.createDroneLanguage("C++", "1.0");
        DroneLanguage droneLanguage4 = DomainFactory.createDroneLanguage("JavaScript", "1.0");
        DroneLanguage droneLanguage5 = DomainFactory.createDroneLanguage("C#", "1.0");
        DroneLanguage droneLanguage6 = DomainFactory.createDroneLanguage("PHP", "1.0");

        droneController.addDroneLanguage(droneLanguage1);
        droneController.addDroneLanguage(droneLanguage2);
        droneController.addDroneLanguage(droneLanguage3);
        droneController.addDroneLanguage(droneLanguage4);
        droneController.addDroneLanguage(droneLanguage5);
        droneController.addDroneLanguage(droneLanguage6);


    }

    protected static void addDroneModel() {
        HashMap<Double, Double> windTolerances1 = new HashMap<>();
        windTolerances1.put(5.0, 0.5);
        windTolerances1.put(10.0, 1.0);
        windTolerances1.put(15.0, 1.5);
        windTolerances1.put(20.0, 2.0);

        HashMap<Double, Double> windTolerances2 = new HashMap<>();
        windTolerances2.put(8.0, 0.8);
        windTolerances2.put(12.0, 1.2);
        windTolerances2.put(18.0, 1.8);
        windTolerances2.put(25.0, 2.5);

        HashMap<Double, Double> windTolerances3 = new HashMap<>();
        windTolerances3.put(6.0, 0.6);
        windTolerances3.put(11.0, 1.1);
        windTolerances3.put(16.0, 1.6);
        windTolerances3.put(22.0, 2.2);

        boolean success1 = droneController.createDroneModel("HeliX112", windTolerances1, "Advanced helicopter drone with exceptional stability", "Helicopter", droneController.getAllDroneLanguages().get(0).languageName);
        boolean success2 = droneController.createDroneModel("QuadPro500", windTolerances2, "Professional grade quadcopter for aerial photography", "Quadcopter", droneController.getAllDroneLanguages().get(1).languageName);
        boolean success3 = droneController.createDroneModel("WingMaster200", windTolerances1, "High-speed fixed-wing drone for long-range missions", "Fixed-wing", droneController.getAllDroneLanguages().get(2).languageName);
        boolean success4 = droneController.createDroneModel("OctaForce800", windTolerances3, "Heavy-duty multirotor for industrial applications", "Multi rotor", droneController.getAllDroneLanguages().get(3).languageName);
        boolean success5 = droneController.createDroneModel("VTOLite300", windTolerances2, "Versatile VTOL drone for urban operations", "VTOL", droneController.getAllDroneLanguages().get(4).languageName);
        boolean success6 = droneController.createDroneModel("HybridOne400", windTolerances3, "Advanced hybrid drone with extended flight capabilities", "Hybrid", droneController.getAllDroneLanguages().get(5).languageName);
    }

    protected static void addDrones() {
        Long id1 = droneController.getAllDroneModels().get(0).getId();
        Long id2 = droneController.getAllDroneModels().get(1).getId();
        Long id3 = droneController.getAllDroneModels().get(2).getId();
        Long id4 = droneController.getAllDroneModels().get(3).getId();


        boolean succes1 = droneController.addDroneToInventory(id1, "AZSXD12300");
        boolean succes2 = droneController.addDroneToInventory(id2, "AZSXD12312");
        boolean succes3 = droneController.addDroneToInventory(id3, "AZSXD12334");
        boolean succes4 = droneController.addDroneToInventory(id4, "SZXD1230011");

    }

    protected static void addUsers() {
        boolean success1 = userManagementController.createUser(
                "AdminPass123!", "admin@shodrone.com", "João", "Silva", "912345678", new ArrayList<>() {
                    {
                        add(Role.ADMIN);
                    }
                });

        boolean success2 = userManagementController.createUser(
                "TechPass456!", "tech@shodrone.com", "Maria", "Santos", "916789012", new ArrayList<>() {
                    {
                        add(Role.DRONE_TECH);

                    }
                });

        boolean success3 = userManagementController.createUser(
                "OperPass789!", "operator@shodrone.com", "Pedro", "Costa", "913456789", new ArrayList<>() {
                    {
                        add(Role.CUSTOMER);
                    }
                });

        boolean success4 = userManagementController.createUser(
                "MultiRole321!", "batata@shodrone.com", "Ana", "Ferreira", "917890123", new ArrayList<>() {
                    {
                        add(Role.DRONE_TECH);
                        add(Role.CUSTOMER);
                    }
                });
    }

    protected static void addShowRequests() {
        ShowRequestDTO show1 = new ShowRequestDTO(
                null,
                null,
                "PT123456789",
                5,
                60,
                "2025-06-01T20:00",
                "38.736946,-9.142685",
                "Show de aniversário com drones coloridos",
                null,
                false,
                null,
                null,
                null
        );

        ShowRequestDTO show2 = new ShowRequestDTO(
                null,
                null,
                "ES987654321",
                10,
                90,
                "2025-07-15T21:30",
                "40.416775,-3.703790",
                "Show corporativo com coreografia de drones",
                null,
                true,
                true,
                7,                  // exclusivityDuration em dias
                "Figura exclusiva com tema de logotipo da empresa"
        );

        ShowRequestDTO show3 = new ShowRequestDTO(
                null,
                null,
                "PT123456789",
                3,
                45,
                "2025-08-20T19:00",
                "41.157944,-8.629105",
                "Show de formatura com drones e música",
                null,
                false,
                null,
                null,
                null
        );

        //showRequestController.registerShowRequest(show1);
        //showRequestController.registerShowRequest(show2);
        //showRequestController.registerShowRequest(show3);
    }


    // 2. Modify the BootstrapData.java to check for successful customer creation
    protected static void addCostumsAdnReps() {
        boolean success1 = customerController.createCostumer(TypeCostumer.REGULAR,
                StatusCostumer.CREATED,
                "PT123456789",
                "Rua das Flores 123",
                "Lisboa",
                "Portugal",
                "12009-4506",
                "911111111",
                "Empresa",
                "Alpha");

        boolean success2 = customerController.createCostumer(TypeCostumer.VIP,
                StatusCostumer.INFRINGEMENT,
                "ES987654321",
                "Avenida Central 500",
                "Madrid",
                "Spain",
                "99909-0000",
                "922222222",
                "Empresa",
                "Beta");

        boolean success3 = customerController.createCostumer(TypeCostumer.REGULAR,
                StatusCostumer.CREATED,
                "FR112233445",
                "10 Rue de Paris",
                "Paris",
                "France",
                "75001",
                "933344455",
                "Empresa",
                "Gamma");

        //System.out.println("Customer 1 creation success: " + success1);
        //System.out.println("Customer 2 creation success: " + success2);

        List<CustomerDTO> customers = customerController.getAllCostumers();
        //System.out.println("Number of customers found: " + customers.size());

        if (!customers.isEmpty()) {
            customerController.addCostumerRepresentative(customers.get(0).internID,
                    "Ricardo", "Meireles", "CEO", "ric@gmail.com", "917634152", "RicardM233!!");

            if (customers.size() > 1) {
                customerController.addCostumerRepresentative(customers.get(1).internID,
                        "Ana", "Meireles", "Cordenadora", "ana@gmail.com", "902836478", "AnaM233!!");
            }

            if (customers.size() > 2) {
                customerController.addCostumerRepresentative(customers.get(2).internID,
                        "Louis", "Dupont", "Manager", "louis.dupont@gmail.com", "933344455", "LouisD2025!");
            }

        } else {
            System.out.println("No customers were created, cannot add representatives.");
        }
    }

    protected static void addFigures() {
        List<CustomerDTO> customers = customerController.getAllCostumers();
        if (customers.isEmpty()) {
            System.out.println("Nenhum cliente disponível para criar figuras.");
            return;
        }

        // Acessar diretamente o repositório para obter os Customer reais
        CustomerRepository customerRepository = new CustomerRepository();

        Customer customer1 = customerRepository.findById(customers.get(0).internID);

        // Criação de categorias
        List<Category> categories1 = new ArrayList<>();
        categories1.add(new Category(new Designation("Graduation")));
        categories1.add(new Category(new Designation("Family")));

        List<Category> categories2 = new ArrayList<>();
        categories2.add(new Category(new Designation("Nature")));

        List<Category> categories3 = new ArrayList<>();
        categories3.add(new Category(new Designation("Birthday")));

        FigureCatalogueController figureCatalogueController = new FigureCatalogueController();

        // Figura EXCLUSIVE (com cliente)
        figureCatalogueController.createFigure(
                "FG-01010101",
                "1",
                FigureStyle.CLASSIC,
                FigureType.EXCLUSIVE,
                "Graduation photo of the class of 2025.",
                45,
                "DSL001",
                "1",
                categories1,
                customer1
        );

        // Figura PUBLIC (sem cliente)
        figureCatalogueController.createFigure(
                "FG-02020202",
                "1",
                FigureStyle.DYNAMIC,
                FigureType.PUBLIC,
                "Panoramic view of mountain ranges at sunrise.",
                30,
                "DSL002",
                "1",
                categories2,
                null
        );

        // Outra figura EXCLUSIVE (com segundo cliente, se existir)
        if (customers.size() > 1) {
            Customer customer2 = customerRepository.findById(customers.get(1).internID);

            figureCatalogueController.createFigure(
                    "FG-03030303",
                    "2",
                    FigureStyle.STATIC,
                    FigureType.EXCLUSIVE,
                    "Group birthday celebration with balloons and cake.",
                    60,
                    "DSL003",
                    "2",
                    categories3,
                    customer2
            );
        }
    }
}
