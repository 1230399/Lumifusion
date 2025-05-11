package services;

import domain.catalogue.*;
import domain.costumer.Customer;
import domain.valueObjects.Description;
import domain.valueObjects.Duration;
import domainDTO.FigureDTO;
import domainDTO.mapper.FigureMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import repository.FigureRepository;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for FigureService class
 */
class FigureServiceTest {

    private FigureService figureService;
    private FigureRepositoryStub repository;
    private FigureMapperStub mapper;

    @BeforeEach
    void setUp() {
        repository = new FigureRepositoryStub();
        mapper = new FigureMapperStub();
        figureService = new FigureService(repository, mapper);
    }

    @Test
    @DisplayName("Should create a new figure")
    void testCreateFigure() {
        // Given
        FigureDTO figureDTO = createTestFigureDTO("FIG-0011", "Test Figure", "CLASSIC");
        CustomerStub customer = new CustomerStub("cust123");
        Figure expectedFigure = createTestFigure("FIG-0011", "Test Figure", FigureStyle.CLASSIC);

        // Configurar o mapper para retornar o mesmo DTO de entrada ao converter a entidade salva
        mapper.setFigureToReturn(expectedFigure);
        mapper.setDtoToReturn(figureDTO);
        repository.setFigureToSave(expectedFigure);

        // When
        FigureDTO result = figureService.createFigure(figureDTO, customer);

        // Then
        assertTrue(mapper.wasToEntityCalled());
        assertTrue(repository.wasSaveCalled());
        assertEquals(figureDTO.getCatalogCode(), result.getCatalogCode());
        assertEquals(figureDTO.getDescription(), result.getDescription());
        assertEquals(figureDTO.getStyle(), result.getStyle());
        assertEquals(customer, mapper.getLastCustomer());
    }

    @Test
    @DisplayName("Should update an existing figure")
    void testUpdateFigure() {
        // Given
        String catalogCode = "FIG-0011";
        FigureDTO figureDTO = createTestFigureDTO(catalogCode, "Updated Figure", "DYNAMIC");
        CustomerStub customer = new CustomerStub("cust123");
        Figure existingFigure = createTestFigure(catalogCode, "Original Figure", FigureStyle.CLASSIC);
        repository.addFigure(catalogCode, existingFigure);

        // Configurar o mapper para retornar o mesmo DTO de entrada
        mapper.setDtoToReturn(figureDTO);

        // When
        FigureDTO result = figureService.updateFigure(catalogCode, figureDTO, customer);

        // Then
        assertTrue(repository.wasFindByCatalogCodeCalled());
        assertTrue(mapper.wasUpdateEntityFromDTOCalled());
        assertTrue(repository.wasSaveCalled());
        assertEquals(catalogCode, repository.getLastCatalogCode());
        assertEquals(existingFigure, mapper.getLastExistingFigure());
        assertEquals(figureDTO.getCatalogCode(), mapper.getLastFigureDTO().getCatalogCode());
        assertEquals(figureDTO.getDescription(), mapper.getLastFigureDTO().getDescription());
        assertEquals(figureDTO.getStyle(), mapper.getLastFigureDTO().getStyle());
        assertEquals(customer, mapper.getLastCustomer());
        assertEquals(figureDTO.getCatalogCode(), result.getCatalogCode());
        assertEquals(figureDTO.getDescription(), result.getDescription());
        assertEquals(figureDTO.getStyle(), result.getStyle());
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent figure")
    void testUpdateNonExistentFigure() {
        // Given
        String catalogCode = "NONEXISTENT";
        FigureDTO figureDTO = createTestFigureDTO(catalogCode, "Updated Figure", "DYNAMIC");
        CustomerStub customer = new CustomerStub("cust123");

        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> figureService.updateFigure(catalogCode, figureDTO, customer)
        );
        assertTrue(exception.getMessage().contains("Figure not found"));
    }

    @Test
    @DisplayName("Should get figure by catalog code when user has access")
    void testGetFigureByCatalogCodeWithAccess() {
        // Given
        String catalogCode = "FIG-0011";
        String userId = "user123";
        Figure figure = createTestFigure(catalogCode, "Test Figure", FigureStyle.STATIC);
        figure.setAuthorizedUsers(new HashSet<>(Arrays.asList(userId)));
        FigureDTO expectedDTO = createTestFigureDTO(catalogCode, "Test Figure", "STATIC");
        repository.addFigure(catalogCode, figure);
        mapper.setDtoToReturn(expectedDTO);

        // When
        FigureDTO result = figureService.getFigureByCatalogCode(catalogCode, userId);

        // Then
        assertTrue(repository.wasFindByCatalogCodeCalled());
        assertTrue(mapper.wasToDTOCalled());
        assertEquals(catalogCode, repository.getLastCatalogCode());
        assertEquals(figure, mapper.getLastFigure());
        assertEquals(expectedDTO.getCatalogCode(), result.getCatalogCode());
        assertEquals(expectedDTO.getDescription(), result.getDescription());
        assertEquals(expectedDTO.getStyle(), result.getStyle());
    }

    @Test
    @DisplayName("Should throw exception when user has no access to figure")
    void testGetFigureByCatalogCodeWithoutAccess() {
        // Given
        String catalogCode = "FIG-0011";
        String userId = "user123";
        Figure figure = createTestFigure(catalogCode, "Test Figure", FigureStyle.STATIC);
        figure.setAuthorizedUsers(new HashSet<>(Arrays.asList("differentUser")));
        figure.setType(FigureType.EXCLUSIVE); // Make sure it's not public
        repository.addFigure(catalogCode, figure);

        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> figureService.getFigureByCatalogCode(catalogCode, userId)
        );
        assertTrue(exception.getMessage().contains("No access or not found"));
    }

    @Test
    @DisplayName("Should get all figures accessible to user")
    void testGetFiguresForUser() {
        // Given
        String userId = "user123";
        List<Figure> allFigures = new ArrayList<>();

        // Add a figure the user has access to
        Figure accessibleFigure = createTestFigure("FIG-0011", "Accessible Figure", FigureStyle.STATIC);
        accessibleFigure.setAuthorizedUsers(new HashSet<>(Arrays.asList(userId)));
        allFigures.add(accessibleFigure);

        // Add a public figure
        Figure publicFigure = createTestFigure("FIG-0022", "Public Figure", FigureStyle.DYNAMIC);
        publicFigure.setType(FigureType.PUBLIC);
        allFigures.add(publicFigure);

        // Add a figure the user doesn't have access to
        Figure inaccessibleFigure = createTestFigure("FIG-0033", "Inaccessible Figure", FigureStyle.CLASSIC);
        inaccessibleFigure.setAuthorizedUsers(new HashSet<>(Arrays.asList("otherUser")));
        inaccessibleFigure.setType(FigureType.EXCLUSIVE);
        allFigures.add(inaccessibleFigure);

        repository.setAllFigures(allFigures);

        FigureDTO dto1 = createTestFigureDTO("FIG-0011", "Accessible Figure", "STATIC");
        FigureDTO dto2 = createTestFigureDTO("FIG-0022", "Public Figure", "DYNAMIC");
        mapper.addDtoMapping(accessibleFigure, dto1);
        mapper.addDtoMapping(publicFigure, dto2);

        // When
        List<FigureDTO> result = figureService.getFiguresForUser(userId);

        // Then
        assertEquals(2, result.size());
        boolean containsDto1 = false;
        boolean containsDto2 = false;
        for (FigureDTO dto : result) {
            if (dto.getCatalogCode().equals(dto1.getCatalogCode())) containsDto1 = true;
            if (dto.getCatalogCode().equals(dto2.getCatalogCode())) containsDto2 = true;
        }
        assertTrue(containsDto1);
        assertTrue(containsDto2);
    }

    @Test
    @DisplayName("Should search figures by category")
    void testSearchByCategory() {
        // Given
        String userId = "user123";
        List<String> categories = Arrays.asList("STATIC", "DYNAMIC");

        Figure figure1 = createTestFigure("FIG-0011", "Static Figure", FigureStyle.STATIC);
        figure1.setAuthorizedUsers(new HashSet<>(Arrays.asList(userId)));
        Figure figure2 = createTestFigure("FIG-0022", "Dynamic Figure", FigureStyle.DYNAMIC);
        figure2.setType(FigureType.PUBLIC);

        repository.addFiguresByStyle(FigureStyle.STATIC, Collections.singletonList(figure1));
        repository.addFiguresByStyle(FigureStyle.DYNAMIC, Collections.singletonList(figure2));

        FigureDTO dto1 = createTestFigureDTO("FIG-0011", "Static Figure", "STATIC");
        FigureDTO dto2 = createTestFigureDTO("FIG-0022", "Dynamic Figure", "DYNAMIC");
        mapper.addDtoMapping(figure1, dto1);
        mapper.addDtoMapping(figure2, dto2);

        // When
        List<FigureDTO> result = figureService.searchByCategory(categories, userId);

        // Then
        assertEquals(2, result.size());
        boolean containsDto1 = false;
        boolean containsDto2 = false;
        for (FigureDTO dto : result) {
            if (dto.getCatalogCode().equals(dto1.getCatalogCode())) containsDto1 = true;
            if (dto.getCatalogCode().equals(dto2.getCatalogCode())) containsDto2 = true;
        }
        assertTrue(containsDto1);
        assertTrue(containsDto2);
    }

    @Test
    @DisplayName("Should search figures by keyword")
    void testSearchByKeyword() {
        // Given
        String userId = "user123";
        String keyword = "Special";

        List<Figure> allFigures = new ArrayList<>();
        Figure figure1 = createTestFigure("FIG-0011", "Special Static Figure", FigureStyle.STATIC);
        figure1.setAuthorizedUsers(new HashSet<>(Arrays.asList(userId)));
        Figure figure2 = createTestFigure("FIG-0022", "Regular Dynamic Figure", FigureStyle.DYNAMIC);
        figure2.setType(FigureType.PUBLIC);
        Figure figure3 = createTestFigure("FIG-0033", "Special Classic Figure", FigureStyle.CLASSIC);
        figure3.setType(FigureType.PUBLIC);

        allFigures.add(figure1);
        allFigures.add(figure2);
        allFigures.add(figure3);
        repository.setAllFigures(allFigures);

        FigureDTO dto1 = createTestFigureDTO("FIG-0011", "Special Static Figure", "STATIC");
        FigureDTO dto3 = createTestFigureDTO("FIG-0033", "Special Classic Figure", "CLASSIC");
        mapper.addDtoMapping(figure1, dto1);
        mapper.addDtoMapping(figure3, dto3);

        // When
        List<FigureDTO> result = figureService.searchByKeyword(keyword, userId);

        // Then
        assertEquals(2, result.size());
        boolean containsDto1 = false;
        boolean containsDto3 = false;
        for (FigureDTO dto : result) {
            if (dto.getCatalogCode().equals(dto1.getCatalogCode())) containsDto1 = true;
            if (dto.getCatalogCode().equals(dto3.getCatalogCode())) containsDto3 = true;
        }
        assertTrue(containsDto1);
        assertTrue(containsDto3);
    }

    @Test
    @DisplayName("Should grant access to a figure")
    void testGrantAccess() {
        // Given
        String catalogCode = "FIG-0011";
        Set<String> userIds = new HashSet<>(Arrays.asList("user1", "user2"));
        Figure figure = createTestFigure(catalogCode, "Test Figure", FigureStyle.STATIC);
        figure.setAuthorizedUsers(new HashSet<>(Arrays.asList("existingUser")));
        repository.addFigure(catalogCode, figure);

        // When
        figureService.grantAccess(catalogCode, userIds);

        // Then
        assertTrue(repository.wasFindByCatalogCodeCalled());
        assertTrue(repository.wasSaveCalled());
        Set<String> expectedUsers = new HashSet<>(Arrays.asList("existingUser", "user1", "user2"));
        assertEquals(expectedUsers, figure.getAuthorizedUsers());
    }

    @Test
    @DisplayName("Should revoke access from a user")
    void testRevokeAccess() {
        // Given
        String catalogCode = "FIG-0011";
        String userId = "user1";
        Figure figure = createTestFigure(catalogCode, "Test Figure", FigureStyle.STATIC);
        figure.setAuthorizedUsers(new HashSet<>(Arrays.asList("existingUser", userId, "user2")));
        repository.addFigure(catalogCode, figure);

        // When
        figureService.revokeAccess(catalogCode, userId);

        // Then
        assertTrue(repository.wasFindByCatalogCodeCalled());
        assertTrue(repository.wasSaveCalled());
        Set<String> expectedUsers = new HashSet<>(Arrays.asList("existingUser", "user2"));
        assertEquals(expectedUsers, figure.getAuthorizedUsers());
    }

    @Test
    @DisplayName("Should delete a figure")
    void testDeleteFigure() {
        // Given
        String catalogCode = "FIG-0011";
        repository.setExistsByCatalogCode(true);

        // When
        figureService.deleteFigure(catalogCode);

        // Then
        assertTrue(repository.wasExistsByCatalogCodeCalled());
        assertTrue(repository.wasDeleteByCatalogCodeCalled());
        assertEquals(catalogCode, repository.getLastDeletedCatalogCode());
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent figure")
    void testDeleteNonExistentFigure() {
        // Given
        String catalogCode = "NONEXISTENT";
        repository.setExistsByCatalogCode(false);

        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> figureService.deleteFigure(catalogCode)
        );
        assertTrue(exception.getMessage().contains("Figure not found"));
    }

    // Helper methods
    private FigureDTO createTestFigureDTO(String code, String description, String style) {
        FigureDTO dto = new FigureDTO();
        dto.setCatalogCode(code);
        dto.setDescription(description);
        dto.setStyle(style);
        return dto;
    }

    private Figure createTestFigure(String code, String desc, FigureStyle style) {
        CatalogCode catalogCode = new CatalogCode(code);
        Description description = new Description(desc);

        return Figure.builder()
                .catalogCode(catalogCode)
                .description(description)
                .style(style)
                .type(FigureType.EXCLUSIVE)
                .build();
    }

    // Stub classes for testing
    private static class FigureRepositoryStub implements FigureRepository {
        private final Map<String, Figure> figures = new HashMap<>();
        private final Map<FigureStyle, List<Figure>> figuresByStyle = new HashMap<>();
        private final Map<FigureType, List<Figure>> figuresByType = new HashMap<>();
        private final Map<Long, List<Figure>> figuresByCustomerId = new HashMap<>();
        private List<Figure> allFigures = new ArrayList<>();
        private List<Figure> publicFigures = new ArrayList<>();
        private Map<String, List<Figure>> figuresByAuthorizedUser = new HashMap<>();
        private Figure figureToSave;
        private boolean saveCalled = false;
        private boolean findByCatalogCodeCalled = false;
        private boolean deleteByCatalogCodeCalled = false;
        private boolean existsByCatalogCodeCalled = false;
        private String lastCatalogCode;
        private String lastDeletedCatalogCode;
        private boolean existsResult = false;

        public void addFigure(String catalogCode, Figure figure) {
            figures.put(catalogCode, figure);
        }

        public void addFiguresByStyle(FigureStyle style, List<Figure> styleFigures) {
            figuresByStyle.put(style, styleFigures);
        }

        public void setAllFigures(List<Figure> figures) {
            this.allFigures = figures;
        }

        public void setFigureToSave(Figure figure) {
            this.figureToSave = figure;
        }

        public void setExistsByCatalogCode(boolean exists) {
            this.existsResult = exists;
        }

        @Override
        public Figure save(Figure figure) {
            saveCalled = true;
            return figureToSave != null ? figureToSave : figure;
        }

        @Override
        public Optional<Figure> findByCatalogCode(String catalogCode) {
            findByCatalogCodeCalled = true;
            lastCatalogCode = catalogCode;
            return Optional.ofNullable(figures.get(catalogCode));
        }

        @Override
        public List<Figure> findAll() {
            return allFigures;
        }

        @Override
        public void deleteByCatalogCode(String catalogCode) {
            deleteByCatalogCodeCalled = true;
            lastDeletedCatalogCode = catalogCode;
            figures.remove(catalogCode);
        }

        @Override
        public boolean existsByCatalogCode(String catalogCode) {
            existsByCatalogCodeCalled = true;
            return existsResult;
        }

        @Override
        public List<Figure> findByStyle(FigureStyle style) {
            return figuresByStyle.getOrDefault(style, Collections.emptyList());
        }

        @Override
        public List<Figure> findByType(FigureType type) {
            return figuresByType.getOrDefault(type, Collections.emptyList());
        }

        @Override
        public List<Figure> findByCustomerId(Long customerId) {
            return figuresByCustomerId.getOrDefault(customerId, Collections.emptyList());
        }

        @Override
        public List<Figure> findPublicFigures() {
            return publicFigures;
        }

        @Override
        public List<Figure> findByAuthorizedUser(String userId) {
            return figuresByAuthorizedUser.getOrDefault(userId, Collections.emptyList());
        }

        @Override
        public void updateAuthorizedUsers(String catalogCode, Set<String> authorizedUsers) {
            Figure figure = figures.get(catalogCode);
            if (figure != null) {
                figure.setAuthorizedUsers(authorizedUsers);
            }
        }

        @Override
        public void addAuthorizedUser(String catalogCode, String userId) {
            Figure figure = figures.get(catalogCode);
            if (figure != null) {
                Set<String> users = figure.getAuthorizedUsers();
                users.add(userId);
                figure.setAuthorizedUsers(users);
            }
        }

        @Override
        public void removeAuthorizedUser(String catalogCode, String userId) {
            Figure figure = figures.get(catalogCode);
            if (figure != null) {
                Set<String> users = figure.getAuthorizedUsers();
                users.remove(userId);
                figure.setAuthorizedUsers(users);
            }
        }

        public boolean wasSaveCalled() {
            return saveCalled;
        }

        public boolean wasFindByCatalogCodeCalled() {
            return findByCatalogCodeCalled;
        }

        public boolean wasDeleteByCatalogCodeCalled() {
            return deleteByCatalogCodeCalled;
        }

        public boolean wasExistsByCatalogCodeCalled() {
            return existsByCatalogCodeCalled;
        }

        public String getLastCatalogCode() {
            return lastCatalogCode;
        }

        public String getLastDeletedCatalogCode() {
            return lastDeletedCatalogCode;
        }
    }

    private static class FigureMapperStub extends FigureMapper {
        private Figure figureToReturn;
        private FigureDTO dtoToReturn;
        private final Map<Figure, FigureDTO> dtoMappings = new HashMap<>();
        private boolean toEntityCalled = false;
        private boolean toDTOCalled = false;
        private boolean updateEntityFromDTOCalled = false;
        private FigureDTO lastFigureDTO;
        private Customer lastCustomer;
        private Figure lastExistingFigure;
        private Figure lastFigure;

        public void setFigureToReturn(Figure figure) {
            this.figureToReturn = figure;
        }

        public void setDtoToReturn(FigureDTO dto) {
            this.dtoToReturn = dto;
        }

        public void addDtoMapping(Figure figure, FigureDTO dto) {
            dtoMappings.put(figure, dto);
        }

        @Override
        public Figure toEntity(FigureDTO dto, Customer customer) {
            toEntityCalled = true;
            lastFigureDTO = dto;
            lastCustomer = customer;
            return figureToReturn;
        }

        @Override
        public FigureDTO toDTO(Figure figure) {
            toDTOCalled = true;
            lastFigure = figure;
            if (dtoMappings.containsKey(figure)) {
                return dtoMappings.get(figure);
            }
            return dtoToReturn;
        }

        @Override
        public void updateEntityFromDTO(Figure existingFigure, FigureDTO dto, Customer customer) {
            updateEntityFromDTOCalled = true;
            lastExistingFigure = existingFigure;
            lastFigureDTO = dto;
            lastCustomer = customer;
        }

        public boolean wasToEntityCalled() {
            return toEntityCalled;
        }

        public boolean wasToDTOCalled() {
            return toDTOCalled;
        }

        public boolean wasUpdateEntityFromDTOCalled() {
            return updateEntityFromDTOCalled;
        }

        public FigureDTO getLastFigureDTO() {
            return lastFigureDTO;
        }

        public Customer getLastCustomer() {
            return lastCustomer;
        }

        public Figure getLastExistingFigure() {
            return lastExistingFigure;
        }

        public Figure getLastFigure() {
            return lastFigure;
        }
    }

    private static class CustomerStub extends Customer {
        private final String id;

        public CustomerStub(String id) {
            this.id = id;
        }

        @Override
        public Long getInternID() {
            return Long.valueOf(id);
        }

        @Override
        public String toString() {
            return "CustomerStub{id='" + id + "'}";
        }
    }
}