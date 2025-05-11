package controller;

import domain.catalogue.CatalogCode;
import domain.catalogue.FigureStyle;
import domain.costumer.Customer;
import domainDTO.FigureDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import services.FigureService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for FigureCatalogueController
 */
class FigureCatalogueControllerTest {

    private FigureCatalogueController controller;
    private FigureServiceStub figureService;
    private final String TEST_USER_ID = "user123";
    private final String TEST_CATALOG_CODE = "FIG-1234";

    @BeforeEach
    void setUp() {
        figureService = new FigureServiceStub();
        controller = new FigureCatalogueController(figureService);
    }

    @Test
    @DisplayName("Should return all figures accessible to a user")
    void testListAllFigures() {
        // Given
        figureService.setFiguresList(createTestFigures());

        // When
        List<FigureDTO> figures = controller.listAllFigures(TEST_USER_ID);

        // Then
        assertEquals(2, figures.size());
        assertEquals(TEST_CATALOG_CODE, figures.get(0).getCatalogCode());
    }

    @Test
    @DisplayName("Should find figures by category")
    void testSearchByCategory() {
        // Given
        figureService.setFiguresList(createTestFigures());
        List<String> categories = Arrays.asList("CORPORATE", "BIRTHDAY");

        // When
        List<FigureDTO> figures = controller.searchByCategory(categories, TEST_USER_ID);

        // Then
        assertEquals(1, figures.size());
        assertEquals("Corporate Figure", figures.get(0).getDescription());
    }

    @Test
    @DisplayName("Should find figures by keyword")
    void testSearchByKeyword() {
        // Given
        figureService.setFiguresList(createTestFigures());
        String keyword = "Corporate";

        // When
        List<FigureDTO> figures = controller.searchByKeyword(keyword, TEST_USER_ID);

        // Then
        assertEquals(1, figures.size());
        assertEquals("Corporate Figure", figures.get(0).getDescription());
    }

    @Test
    @DisplayName("Should find figure by ID")
    void testSearchById() {
        // Given
        FigureDTO expectedFigure = createTestFigureDTO(TEST_CATALOG_CODE, "Test Figure", "CORPORATE");
        figureService.addFigureDTO(TEST_CATALOG_CODE, expectedFigure);

        // When
        FigureDTO figure = controller.searchById(TEST_CATALOG_CODE, TEST_USER_ID);

        // Then
        assertNotNull(figure);
        assertEquals(TEST_CATALOG_CODE, figure.getCatalogCode());
        assertEquals("Test Figure", figure.getDescription());
    }

    @Test
    @DisplayName("Should add a new figure to the catalogue")
    void testAddFigure() {
        // Given
        FigureDTO newFigure = createTestFigureDTO("NEW-0001", "New Figure", "FAMILY");
        CustomerStub customer = new CustomerStub("cust123");

        // When
        controller.addFigure(newFigure, customer);

        // Then
        assertTrue(figureService.wasFigureCreated());
        assertEquals(newFigure, figureService.getLastCreatedFigure());
        assertEquals(customer, figureService.getLastCustomer());
    }

    @Test
    @DisplayName("Should decommission an existing figure")
    void testDecommissionFigure() {
        // Given
        CatalogCodeStub code = new CatalogCodeStub(TEST_CATALOG_CODE);

        // When
        controller.decommissionFigure(code);

        // Then
        assertTrue(figureService.wasFigureDeleted());
        assertEquals(TEST_CATALOG_CODE, figureService.getLastDeletedCode());
    }

    @Test
    @DisplayName("Should update an existing figure")
    void testUpdateFigure() {
        // Given
        CatalogCodeStub code = new CatalogCodeStub(TEST_CATALOG_CODE);
        FigureDTO updatedFigure = createTestFigureDTO(TEST_CATALOG_CODE, "Updated Figure", "TRAVEL");
        CustomerStub customer = new CustomerStub("cust123");

        // When
        controller.updateFigure(code, updatedFigure, customer);

        // Then
        assertTrue(figureService.wasFigureUpdated());
        assertEquals(TEST_CATALOG_CODE, figureService.getLastUpdatedCode());
        assertEquals(updatedFigure, figureService.getLastUpdatedFigure());
        assertEquals(customer, figureService.getLastUpdatedCustomer());
    }

    // Helper methods to create test data
    private List<FigureDTO> createTestFigures() {
        List<FigureDTO> figures = new ArrayList<>();
        figures.add(createTestFigureDTO(TEST_CATALOG_CODE, "Test Figure", "FAMILY"));
        figures.add(createTestFigureDTO("CRP-5678", "Corporate Figure", "CORPORATE"));
        return figures;
    }

    private FigureDTO createTestFigureDTO(String code, String description, String style) {
        FigureDTO dto = new FigureDTO();
        dto.setCatalogCode(code);
        dto.setDescription(description);
        dto.setStyle(style);
        return dto;
    }

    // Stub classes for testing
    private static class FigureServiceStub extends FigureService {
        private List<FigureDTO> figuresList = new ArrayList<>();
        private final List<FigureDTO> figureDTOMap = new ArrayList<>();
        private boolean figureCreated = false;
        private boolean figureUpdated = false;
        private boolean figureDeleted = false;
        private FigureDTO lastCreatedFigure;
        private Customer lastCustomer;
        private String lastUpdatedCode;
        private FigureDTO lastUpdatedFigure;
        private Customer lastUpdatedCustomer;
        private String lastDeletedCode;

        public FigureServiceStub() {
            super(null, null); // Pass null since we're stubbing all methods
        }

        public void setFiguresList(List<FigureDTO> figures) {
            this.figuresList = figures;
        }

        public void addFigureDTO(String code, FigureDTO dto) {
            figureDTOMap.add(dto);
        }

        @Override
        public List<FigureDTO> getFiguresForUser(String userId) {
            return figuresList;
        }

        @Override
        public List<FigureDTO> searchByCategory(List<String> categories, String userId) {
            return figuresList.stream()
                    .filter(fig -> categories.contains(fig.getStyle()))
                    .toList();
        }

        @Override
        public List<FigureDTO> searchByKeyword(String keyword, String userId) {
            return figuresList.stream()
                    .filter(fig -> fig.getDescription().contains(keyword))
                    .toList();
        }

        @Override
        public FigureDTO getFigureByCatalogCode(String catalogCode, String userId) {
            return figureDTOMap.stream()
                    .filter(fig -> fig.getCatalogCode().equals(catalogCode))
                    .findFirst()
                    .orElse(null);
        }

        @Override
        public FigureDTO createFigure(FigureDTO figureDTO, Customer customer) {
            figureCreated = true;
            lastCreatedFigure = figureDTO;
            lastCustomer = customer;
            return figureDTO;
        }

        @Override
        public FigureDTO updateFigure(String catalogCode, FigureDTO figureDTO, Customer customer) {
            figureUpdated = true;
            lastUpdatedCode = catalogCode;
            lastUpdatedFigure = figureDTO;
            lastUpdatedCustomer = customer;
            return figureDTO;
        }

        @Override
        public void deleteFigure(String catalogCode) {
            figureDeleted = true;
            lastDeletedCode = catalogCode;
        }

        public boolean wasFigureCreated() {
            return figureCreated;
        }

        public boolean wasFigureUpdated() {
            return figureUpdated;
        }

        public boolean wasFigureDeleted() {
            return figureDeleted;
        }

        public FigureDTO getLastCreatedFigure() {
            return lastCreatedFigure;
        }

        public Customer getLastCustomer() {
            return lastCustomer;
        }

        public String getLastUpdatedCode() {
            return lastUpdatedCode;
        }

        public FigureDTO getLastUpdatedFigure() {
            return lastUpdatedFigure;
        }

        public Customer getLastUpdatedCustomer() {
            return lastUpdatedCustomer;
        }

        public String getLastDeletedCode() {
            return lastDeletedCode;
        }
    }

    private static class CustomerStub extends Customer {
        private final String id;

        public CustomerStub(String id) {
            this.id = id;
        }

        @Override
        public String toString() {
            return "CustomerStub{id='" + id + "'}";
        }

        // Add required methods of Customer interface with stub implementations
    }

    private static class CatalogCodeStub extends CatalogCode {
        private final String code;

        public CatalogCodeStub(String code) {
            super(code); // Call superclass constructor with valid code
            this.code = code;
        }

        @Override
        public String toString() {
            return code;
        }
    }
}