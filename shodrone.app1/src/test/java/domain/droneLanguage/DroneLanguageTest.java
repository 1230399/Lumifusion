package domain.droneLanguage;

import domain.droneModel.DroneModel;
import domain.droneModel.DroneType;
import domain.droneModel.WindTolerance;
import domain.droneModel.WindToleranceLevel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DroneLanguageTest {

    private DroneLanguage droneLanguage;
    private DroneModel droneModel;

    @BeforeEach
    void setUp() {
        // Criar DroneModel para testes
        DroneType droneType = new DroneType();
        droneType.setId(1L);
        droneType.setName("Quadcopter");

        List<WindToleranceLevel> levels = new ArrayList<>();
        levels.add(new WindToleranceLevel(5.0, 2.0));
        WindTolerance windTolerance = new WindTolerance(levels);

        droneModel = new DroneModel("Model X", "Testing model", windTolerance, droneType);
        droneModel.setId(1L);

        // Criar DroneLanguage
        droneLanguage = new DroneLanguage("Python", "3.9");
    }

    @Test
    void testDefaultConstructor() {
        DroneLanguage language = new DroneLanguage();
        assertNull(language.getId());
        assertNull(language.getLanguageName());
        assertNull(language.getVersion());
        assertNull(language.getDroneModel());
    }

    @Test
    void testConstructorWithParameters() {
        assertEquals("Python", droneLanguage.getLanguageName());
        assertEquals("3.9", droneLanguage.getVersion());
        assertNull(droneLanguage.getDroneModel());
    }

    @Test
    void testGettersAndSetters() {
        // Testar ID
        Long id = 123L;
        droneLanguage.setId(id);
        assertEquals(id, droneLanguage.getId());

        // Testar LanguageName
        String languageName = "Java";
        droneLanguage.setLanguageName(languageName);
        assertEquals(languageName, droneLanguage.getLanguageName());

        // Testar Version
        String version = "17";
        droneLanguage.setVersion(version);
        assertEquals(version, droneLanguage.getVersion());

        // Testar DroneModel
        droneLanguage.setDroneModel(droneModel);
        assertEquals(droneModel, droneLanguage.getDroneModel());
    }

    @Test
    void testEquals() {
        // Criar objetos para comparação
        DroneLanguage language1 = new DroneLanguage("Python", "3.9");
        DroneLanguage language2 = new DroneLanguage("Python", "3.9");
        DroneLanguage language3 = new DroneLanguage("Java", "3.9");
        DroneLanguage language4 = new DroneLanguage("Python", "3.8");

        // Mesmos valores devem ser iguais
        assertEquals(language1, language2);

        // Valores diferentes devem ser diferentes
        assertNotEquals(language1, language3); // Linguagem diferente
        assertNotEquals(language1, language4); // Versão diferente

        // Mesmo objeto deve ser igual a si mesmo
        assertEquals(language1, language1);

        // Comparação com null deve retornar false
        assertNotEquals(null, language1);

        // Comparação com outro tipo deve retornar false
        assertNotEquals(language1, "String");
    }

    @Test
    void testHashCode() {
        DroneLanguage language1 = new DroneLanguage("Python", "3.9");
        DroneLanguage language2 = new DroneLanguage("Python", "3.9");
        DroneLanguage language3 = new DroneLanguage("Java", "3.9");

        // Mesmos valores devem ter o mesmo hashCode
        assertEquals(language1.hashCode(), language2.hashCode());

        // Valores diferentes devem ter hashCodes diferentes
        assertNotEquals(language1.hashCode(), language3.hashCode());
    }
}