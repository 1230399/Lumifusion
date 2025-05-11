package domainDTO.mapper;

import domain.catalogue.*;
import domain.costumer.*;
import domain.representative.Representative;
import domain.representative.Position;
import domain.valueObjects.*;
import domainDTO.FigureDTO;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class FigureMapperTest {

    private final FigureMapper mapper = new FigureMapper();

    private Customer createCustomer() {
        Name companyName = new Name("Empresa", "Alpha");
        PhoneNumber phone = new PhoneNumber("911111111");
        VatNumber vat = new VatNumber("PT123456789");

        Address address = new Address(
                new Street("Rua das Flores 123"),
                new City("Lisboa"),
                new Country("Portugal"),
                new ZipCode("12009-4506")
        );

        Representative rep = new Representative(
                new Name("Ricardo", "Meireles"),
                new Position("CEO"),
                new Email("ric@gmail.com"),
                new PhoneNumber("917634152")
        );

        return new Customer(
                TypeCostumer.REGULAR,
                StatusCostumer.CREATED,
                vat,
                address,
                phone,
                companyName,
                List.of(rep)
        );
    }

    // Força o valor do internID usando reflexão (já que JPA não está ativo)
    private void injectCustomerId(Customer customer, Long id) {
        try {
            Field field = Customer.class.getDeclaredField("internID");
            field.setAccessible(true);
            field.set(customer, id);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testToDTO() {
        Customer customer = createCustomer();
        injectCustomerId(customer, 1L); // mocka ID para evitar null

        Figure figure = Figure.builder()
                .catalogCode(new CatalogCode("FIG-0001"))
                .version(new Version("1.0"))
                .style(FigureStyle.CLASSIC)
                .type(FigureType.PUBLIC)
                .description(new Description("A test figure"))
                .duration(new Duration(120))
                .dslCode(new DSLCode("MOVE X"))
                .dslVersion(new DSLVersion("v1"))
                .isEvaluator(true)
                .customer(customer)
                .authorizedUsers(Set.of("user1", "user2"))
                .build();

        FigureDTO dto = mapper.toDTO(figure);
        assertEquals("FIG-0001", dto.getCatalogCode());
        assertEquals("1.0", dto.getVersion());
        assertEquals("CLASSIC", dto.getStyle());
        assertEquals("PUBLIC", dto.getType());
        assertEquals("A test figure", dto.getDescription());
        assertEquals(120, dto.getDurationInSeconds());
        assertEquals("MOVE X", dto.getDslCode());
        assertEquals("v1", dto.getDslVersion());
        assertTrue(dto.isPublic());
        assertTrue(dto.isEvaluator());
        assertNotNull(dto.getCustomerId());  // agora deve passar
        assertEquals("1", dto.getCustomerId()); // mockado como 1L
        assertEquals(2, dto.getAuthorizedUsers().size());
    }

    @Test
    void testToEntity() {
        FigureDTO dto = new FigureDTO();
        dto.setCatalogCode("FIG-0001");
        dto.setVersion("1.0");
        dto.setStyle("CLASSIC");
        dto.setType("PUBLIC");
        dto.setDescription("Test figure");
        dto.setDurationInSeconds(100);
        dto.setDslCode("CODE");
        dto.setDslVersion("v1");
        dto.setEvaluator(false);
        dto.setAuthorizedUsers(Set.of("user1"));

        Customer customer = createCustomer();
        Figure figure = mapper.toEntity(dto, customer);

        assertEquals("FIG-0001", figure.getCatalogCode().getCode());
        assertEquals("1.0", figure.getVersion().toString());
        assertEquals(FigureStyle.CLASSIC, figure.getStyle());
        assertEquals(FigureType.PUBLIC, figure.getType());
        assertEquals("Test figure", figure.getDescription().toString());
        assertEquals(100, figure.getDuration().getSeconds());
        assertEquals("CODE", figure.getDslCode().toString());
        assertEquals("v1", figure.getDslVersion().toString());
        assertFalse(figure.isEvaluator());
        assertEquals(customer, figure.getCustomer());
    }
}
