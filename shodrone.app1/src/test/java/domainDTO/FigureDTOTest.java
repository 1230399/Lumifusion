package domainDTO;

import org.junit.jupiter.api.Test;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class FigureDTOTest {

    @Test
    void testSettersAndGetters() {
        FigureDTO dto = new FigureDTO();
        dto.setCatalogCode("C001");
        dto.setVersion("v1");
        dto.setStyle("MODERN");
        dto.setType("PRIVATE");
        dto.setDescription("desc");
        dto.setDurationInSeconds(300);
        dto.setDslCode("DSL");
        dto.setDslVersion("1.2");
        dto.setPublic(true);
        dto.setEvaluator(false);
        dto.setCustomerId("42");
        dto.setAuthorizedUsers(Set.of("user1", "user2"));

        assertEquals("C001", dto.getCatalogCode());
        assertEquals("v1", dto.getVersion());
        assertEquals("MODERN", dto.getStyle());
        assertEquals("PRIVATE", dto.getType());
        assertEquals("desc", dto.getDescription());
        assertEquals(300, dto.getDurationInSeconds());
        assertEquals("DSL", dto.getDslCode());
        assertEquals("1.2", dto.getDslVersion());
        assertTrue(dto.isPublic());
        assertFalse(dto.isEvaluator());
        assertEquals("42", dto.getCustomerId());
        assertEquals(2, dto.getAuthorizedUsers().size());
    }
}