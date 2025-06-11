package hello;

import controller.*;
import domain.catalogue.Figure;
import domain.catalogue.FigureType;
import domain.costumer.Customer;
import domain.costumer.StatusCostumer;
import domain.costumer.TypeCostumer;
import domain.users.Role;
import domainDTO.CategoryDTO;
import domainDTO.CustomerDTO;
import domainDTO.mapper.CategoryMapper;
import repository.CustomerRepository;
import repository.FigureCategoryRepository;
import repository.FigureRepository;
import utils.FileReader;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class BootstrapData {
    private static CustomerController customerController = new CustomerController();
    private static UserManagementController userManagementController = new UserManagementController();
    private static DroneController droneController = new DroneController();
    private static FigureCategoryController figureCategoryController = new FigureCategoryController();
    private static ShowRequestController showRequestController = new ShowRequestController();
    private static FigureCatalogueController catalogueController = new FigureCatalogueController();
    private static MaintenanceController maintenanceController = new MaintenanceController();
    private static ShowProposalTemplateController showProposalTemplateController = new ShowProposalTemplateController();
    private static ShowProposalController showProposalController = new ShowProposalController();

    public static void initialize() {
        addFigureTemplate();
        addTemplates();
        addCostumsAdnReps();
        addUsers();
        addDroneLanguage();
        addDroneTypes();
        addDroneModel();
        addDrones();
        addCategories();
        addFigures();
        addShowRequests();
        addProposals();
        addMaintenances();
        addDronesToProposals();
        addFiguresToProposals();
        invalidateCustomers();
    }

    private static void addFiguresToProposals() {
        // Exemplo original
        Map<Long, List<String>> association1 = new HashMap<>();
        association1.put(
                showProposalController.getDroneModelDTOs(showProposalController.getAllProposals().get(0).showProposalId).get(0).id,
                List.of("typeA")
        );
        showProposalController.addFigure(
                catalogueController.getFigureCatalogue().get(0).internID,
                showProposalController.getAllProposals().get(0).showProposalId,
                association1
        );

        // Novo exemplo 1
        Map<Long, List<String>> association2 = new HashMap<>();
        association2.put(
                showProposalController.getDroneModelDTOs(showProposalController.getAllProposals().get(1).showProposalId).get(0).id,
                List.of("typeB", "typeC")
        );
        showProposalController.addFigure(
                catalogueController.getFigureCatalogue().get(1).internID,
                showProposalController.getAllProposals().get(1).showProposalId,
                association2
        );

        // Novo exemplo 2 - dois modelos de drone com tipos diferentes
        Map<Long, List<String>> association3 = new HashMap<>();
        List<Long> droneModels3 = showProposalController.getDroneModelDTOs(showProposalController.getAllProposals().get(2).showProposalId)
                .stream()
                .map(dto -> dto.id)
                .toList();
        if (droneModels3.size() >= 2) {
            association3.put(droneModels3.get(0), List.of("typeD"));
            association3.put(droneModels3.get(1), List.of("typeE"));
        }
        showProposalController.addFigure(
                catalogueController.getFigureCatalogue().get(2).internID,
                showProposalController.getAllProposals().get(2).showProposalId,
                association3
        );

        // Novo exemplo 3 - mesmo tipo em dois drones
        Map<Long, List<String>> association4 = new HashMap<>();
        List<Long> droneModels4 = showProposalController.getDroneModelDTOs(showProposalController.getAllProposals().get(3).showProposalId)
                .stream()
                .map(dto -> dto.id)
                .toList();
        if (droneModels4.size() >= 2) {
            association4.put(droneModels4.get(0), List.of("typeF"));
            association4.put(droneModels4.get(1), List.of("typeG"));
        }
        showProposalController.addFigure(
                catalogueController.getFigureCatalogue().get(3).internID,
                showProposalController.getAllProposals().get(3).showProposalId,
                association4
        );
    }

    private static void addDronesToProposals() {
        // Exemplo original
        showProposalController.configureDroneModels(
                showProposalController.getAllProposals().get(0).showProposalId,
                List.of(droneController.getAllDroneModels().get(0).id),
                List.of(2)
        );

        // Novo exemplo 1
        showProposalController.configureDroneModels(
                showProposalController.getAllProposals().get(1).showProposalId,
                List.of(droneController.getAllDroneModels().get(1).id),
                List.of(3)
        );

        // Novo exemplo 2 - múltiplos modelos de drones
        showProposalController.configureDroneModels(
                showProposalController.getAllProposals().get(2).showProposalId,
                List.of(
                        droneController.getAllDroneModels().get(0).id,
                        droneController.getAllDroneModels().get(2).id
                ),
                List.of(1, 1)
        );

        // Novo exemplo 3 - mesma quantidade para múltiplos drones
        showProposalController.configureDroneModels(
                showProposalController.getAllProposals().get(3).showProposalId,
                List.of(
                        droneController.getAllDroneModels().get(1).id,
                        droneController.getAllDroneModels().get(3).id
                ),
                List.of(2, 1)
        );
    }

    private static void addProposals() {
        // Exemplo original
        showProposalController.createShowProposal(
                new ShowRequestController().getAllShowRequests().get(0).id,
                showProposalTemplateController.getAllTemplateDTOs().get(0),
                4,
                LocalDate.of(2026, 7, 3),
                LocalTime.now(),
                45,
                300,
                67.987643,
                87.098478,
                "3"
        );

        // Novo exemplo 1
        showProposalController.createShowProposal(
                new ShowRequestController().getAllShowRequests().get(1).id,
                showProposalTemplateController.getAllTemplateDTOs().get(1),
                3,
                LocalDate.of(2026, 8, 10),
                LocalTime.of(18, 30),
                60,
                400,
                40.712776,
                -74.005974,
                "1"
        );

        // Novo exemplo 2
        showProposalController.createShowProposal(
                new ShowRequestController().getAllShowRequests().get(2).id,
                showProposalTemplateController.getAllTemplateDTOs().get(1),
                2,
                LocalDate.of(2026, 9, 15),
                LocalTime.of(20, 0),
                90,
                500,
                34.052235,
                -118.243683,
                "2"
        );

        // Novo exemplo 3
        showProposalController.createShowProposal(
                new ShowRequestController().getAllShowRequests().get(3).id,
                showProposalTemplateController.getAllTemplateDTOs().get(0),
                5,
                LocalDate.of(2026, 10, 5),
                LocalTime.of(21, 15),
                120,
                750,
                51.507351,
                -0.127758,
                "4"
        );
    }

    private static void invalidateCustomers() {
        customerController.changeStatus(customerController.getAllCostumers().get(1).internID, StatusCostumer.INFRINGEMENT);
    }

    private static void addMaintenances() {
        maintenanceController.addMaintenanceType(
                "Fix software",
                "Detailed software analysis with a possible upgrade in the flash memory."
        );

        maintenanceController.addMaintenanceType(
                "Hardware replacement",
                "Replacement of faulty hardware components such as RAM, HDD, or motherboard."
        );

        maintenanceController.addMaintenanceType(
                "Preventive maintenance",
                "Routine inspection and cleaning to prevent future issues."
        );

        maintenanceController.addMaintenanceType(
                "System diagnostics",
                "Comprehensive diagnostics to detect and isolate system problems."
        );

        maintenanceController.addMaintenanceType(
                "Firmware update",
                "Upgrade to the latest firmware version for performance and security improvements."
        );

        maintenanceController.addMaintenanceType(
                "Battery check",
                "Testing and replacing worn-out batteries to ensure uninterrupted operation."
        );

        maintenanceController.addMaintenanceType(
                "Cooling system cleaning",
                "Removal of dust and debris from fans and heat sinks to prevent overheating."
        );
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

    public static void addTemplates() {
        showProposalTemplateController.loadTemplatesFromFiles("lumifusion.proposal/sample_DSL_ShowProposal1.txt", "Proposal 1", "First Sample recived from the DSL", "PT", "lumifusion.proposal/ProposalLanguageS2.g4");
        showProposalTemplateController.loadTemplatesFromFiles("lumifusion.proposal/sample_DSL_ShowProposal2.txt", "Proposal 2", "Second Sample recived from the DSL", "ENG", "lumifusion.proposal/ProposalLanguageS3.g4");
        showProposalTemplateController.loadTemplatesFromFiles("lumifusion.proposal/sample_DSL_ShowProposal3.txt", "Proposal 3", "Third Sample recived from the DSL", "ENG", "lumifusion.proposal/ProposalLanguageS4.g4");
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
        droneController.addDroneLanguage("Python", "1.0", "testPluginGrammarFiles/DronePython.g4");
        droneController.addDroneLanguage("Java", "1.0", "testPluginGrammarFiles/DroneJava.g4");
        droneController.addDroneLanguage("C++", "1.0", "testPluginGrammarFiles/DroneCpp.g4");
        droneController.addDroneLanguage("JavaScript", "1.0", "testPluginGrammarFiles/DroneJS.g4");
        droneController.addDroneLanguage("C#", "1.0", "testPluginGrammarFiles/DroneCSharp.g4");
        droneController.addDroneLanguage("PHP", "1.0", "testPluginGrammarFiles/DronePHP.g4");
        droneController.addDroneLanguage("DroneOne", "1.0", "testPluginGrammarFiles/DroneOne.g4");
        droneController.addDroneLanguage("DroneTwo", "1.0", "testPluginGrammarFiles/DroneTwo.g4");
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


        // HeliX112 drones
        droneController.addDroneToInventory(id1, "AZSXD12300");
        droneController.addDroneToInventory(id1, "AZSXD12301");
        droneController.addDroneToInventory(id1, "AZSXD12302");

        // QuadPro500 drones
        droneController.addDroneToInventory(id2, "AZSXD12312");
        droneController.addDroneToInventory(id2, "AZSXD12313");
        droneController.addDroneToInventory(id2, "AZSXD12314");

        // WingMaster200 drones
        droneController.addDroneToInventory(id3, "AZSXD12334");
        droneController.addDroneToInventory(id3, "AZSXD12335");
        droneController.addDroneToInventory(id3, "AZSXD12336");

        // OctaForce800 drones
        droneController.addDroneToInventory(id4, "SZXD1230011");
        droneController.addDroneToInventory(id4, "SZXD1230012");
        droneController.addDroneToInventory(id4, "SZXD1230013");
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

        boolean success5 = userManagementController.createUser(
                "Show@789", "designer@shodrone.com", "Pedro", "Costa", "913456789", new ArrayList<>() {
                    {
                        add(Role.SHOW_DESIGNER);
                    }
                });

        boolean success6 = userManagementController.createUser(
                "Crm@3210", "manager@shodrone.com", "Ana", "Ferreira", "917890123", new ArrayList<>() {
                    {
                        add(Role.CRM_MANAGER);
                    }
                });

        boolean success7 = userManagementController.createUser(
                "Collab@567", "collab@shodrone.com", "Miguel", "Oliveira", "919876543", new ArrayList<>() {
                    {
                        add(Role.CRM_COLLABORATOR);
                    }
                });

        boolean success8 = userManagementController.createUser(
                "Client@890", "customer@shodrone.com", "Sofia", "Rodrigues", "915432109", new ArrayList<>() {
                    {
                        add(Role.CUSTOMER);
                    }
                });
    }

    protected static void addShowRequests() {
        List<CustomerDTO> customers = customerController.getAllCostumers();
        if (customers.isEmpty()) {
            System.out.println("Não há clientes disponíveis para criar pedidos de shows.");
            return;
        }

        FigureRepository figureRepo = new FigureRepository();
        List<Figure> catalogFigures = figureRepo.findAll();
        if (catalogFigures.isEmpty()) {
            System.out.println("Não há figuras disponíveis para criar pedidos de shows.");
            return;
        }

        List<Figure> birthdayFigures = new ArrayList<>();
        List<Figure> graduationFigures = new ArrayList<>();
        List<Figure> regularFigures = new ArrayList<>();
        List<Figure> festivalFigures = new ArrayList<>();

        for (Figure figure : catalogFigures) {
            String desc = figure.getDescription().toString().toLowerCase();
            if (desc.contains("birthday")) {
                birthdayFigures.add(figure);
            } else if (desc.contains("graduation")) {
                graduationFigures.add(figure);
            } else {
                // Add remaining figures to regular or festival lists
                if (regularFigures.size() < 2) {
                    regularFigures.add(figure);
                } else if (festivalFigures.size() < 2) {
                    festivalFigures.add(figure);
                }
            }
        }

        if (birthdayFigures.isEmpty() && !catalogFigures.isEmpty()) {
            birthdayFigures.add(catalogFigures.get(0));
        }
        if (graduationFigures.isEmpty() && !catalogFigures.isEmpty()) {
            graduationFigures.add(catalogFigures.get(0));
        }
        if (regularFigures.isEmpty() && !catalogFigures.isEmpty()) {
            regularFigures.add(catalogFigures.get(0));
        }
        if (festivalFigures.isEmpty() && !catalogFigures.isEmpty()) {
            festivalFigures.add(catalogFigures.get(0));
        }

        LocalDate showDate1 = LocalDate.of(2025, 7, 25);
        LocalTime showTime1 = LocalTime.of(19, 0);
        boolean show1 = showRequestController.registerShowRequest(
                customers.get(0).internID,
                12,
                30,
                showDate1,
                showTime1,
                38.7223,
                -9.1393,
                birthdayFigures,
                "Show de aniversário com drones coloridos",
                true,               // hasNewFigure
                "Formação em formato de bolo de aniversário com velas"
        );

        LocalDate showDate2 = LocalDate.of(2025, 8, 15);
        LocalTime showTime2 = LocalTime.of(20, 30);
        boolean show2 = showRequestController.registerShowRequest(
                customers.get(2).internID,
                20,
                45,
                showDate2,
                showTime2,
                38.7139,
                -9.1394,
                graduationFigures,
                "Show de formatura para Universidade de Lisboa",
                false,              // hasNewFigure
                null                // newFigureDescription
        );

        LocalDate showDate3 = LocalDate.of(2025, 9, 10);
        LocalTime showTime3 = LocalTime.of(21, 0);
        boolean show3 = showRequestController.registerShowRequest(
                customers.get(0).internID,
                30,
                60,
                showDate3,
                showTime3,
                38.7369,
                -9.1425,
                regularFigures,
                "Lançamento de produto com drones luminosos",
                true,               // hasNewFigure
                "Logo da empresa Alpha em 3D com efeitos de transição"
        );

        LocalDate showDate4 = LocalDate.of(2025, 10, 5);
        LocalTime showTime4 = LocalTime.of(20, 0);
        boolean show4 = showRequestController.registerShowRequest(
                customers.get(2).internID,
                18,
                40,
                showDate4,
                showTime4,
                38.6967,
                -9.2153,
                regularFigures,
                "Show para celebração de casamento na praia",
                true,
                "Corações entrelaçados com efeito cascata de estrelas"
        );

        LocalDate showDate5 = LocalDate.of(2025, 7, 15);
        LocalTime showTime5 = LocalTime.of(22, 30);
        boolean show5 = showRequestController.registerShowRequest(
                customers.get(0).internID,
                40,
                90,
                showDate5,
                showTime5,
                39.1007,
                -9.2553,
                festivalFigures,
                "Show para encerramento de festival de verão",
                true,
                "Notas musicais animadas que se transformam em ondas sonoras"
        );

        LocalDate showDate6 = LocalDate.of(2025, 11, 20);
        LocalTime showTime6 = LocalTime.of(18, 45);
        boolean show6 = showRequestController.registerShowRequest(
                customers.get(0).internID,
                25,
                50,
                showDate6,
                showTime6,
                38.7382,
                -9.1545,
                festivalFigures,
                "Inauguração do novo edifício da empresa",
                false,
                null
        );

        // Show 7 - Exemplo com 5 drones
        LocalDate showDate7 = LocalDate.of(2025, 12, 1);
        LocalTime showTime7 = LocalTime.of(20, 0);
        boolean show7 = showRequestController.registerShowRequest(
                customers.get(1).internID,
                5,
                30,
                showDate7,
                showTime7,
                38.7000,
                -9.1400,
                regularFigures,
                "Show especial com 5 drones para evento privado",
                false,
                null
        );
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
                StatusCostumer.CREATED,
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

        CustomerRepository customerRepository = new CustomerRepository();
        FigureCategoryRepository figureCategoryRepository = new FigureCategoryRepository();

        Customer customer1 = customerRepository.findById(customers.get(0).internID);

        List<CategoryDTO> categories1 = new ArrayList<>();
        List<CategoryDTO> categories2 = new ArrayList<>();
        List<CategoryDTO> categories3 = new ArrayList<>();


        categories1.add(CategoryMapper.toDTO(figureCategoryRepository.findById(figureCategoryController.getFigureCategories().get(0).internID)));
        categories1.add(CategoryMapper.toDTO(figureCategoryRepository.findById(figureCategoryController.getFigureCategories().get(1).internID)));
        categories2.add(CategoryMapper.toDTO(figureCategoryRepository.findById(figureCategoryController.getFigureCategories().get(2).internID)));
        categories3.add(CategoryMapper.toDTO(figureCategoryRepository.findById(figureCategoryController.getFigureCategories().get(3).internID)));


        // Figura EXCLUSIVE (com cliente)
        catalogueController.createFigure(
                "1",
                FigureType.EXCLUSIVE,
                "Graduation photo of the class of 2025.",
                45,
                "lumifusion.dsl/figure/sample_DSL_figure_1.txt",
                categories1);

        // Figura PUBLIC (sem cliente)
        catalogueController.createFigure(
                "1",
                FigureType.PUBLIC,
                "Panoramic view of mountain ranges at sunrise.",
                30,
                "lumifusion.dsl/figure/sample_DSL_figure_2.txt",
                categories2);

        catalogueController.createFigure(
                "1", // id do cliente que cria a figura, ou "1" se for default
                FigureType.PUBLIC,
                "Colorful fireworks display during a birthday celebration.",
                25,
                "lumifusion.dsl/figure/sample_DSL_figure_1.txt",
                categories3);

        catalogueController.createFigure(
                "1",
                FigureType.PUBLIC,
                "Aerial shot of a famous landmark from the travel series.",
                35,
                "lumifusion.dsl/figure/sample_DSL_figure_1.txt",
                categories1);

        catalogueController.createFigure(
                "1",
                FigureType.PUBLIC,
                "Sunset over a serene lake with reflections of trees.",
                40,
                "lumifusion.dsl/figure/sample_DSL_figure_1.txt",
                categories2);

        catalogueController.createFigure(
                "1",
                FigureType.PUBLIC,
                "Exciting drone formation replicating a soccer ball in motion.",
                50,
                "lumifusion.dsl/figure/sample_DSL_figure_1.txt",
                categories3);

        if (customers.size() > 1) {
            Customer customer2 = customerRepository.findById(customers.get(1).internID);

            catalogueController.createFigure(
                    "2",
                    FigureType.EXCLUSIVE,
                    "Group birthday celebration with balloons and cake.",
                    60,
                    "lumifusion.dsl/figure/sample_DSL_figure_1.txt",
                    categories3);
        }
    }


    private static void addFigureTemplate() {
        try {
            String grammarName = FileReader.readGrammarName("lumifusion.dsl/figure/DSL.g4");
            String g4 = FileReader.readCompleteFile("lumifusion.dsl/figure/DSL.g4");
            catalogueController.createFigurePlugin("1.1.23", grammarName, g4);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
