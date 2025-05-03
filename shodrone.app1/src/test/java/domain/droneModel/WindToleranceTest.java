package domain.droneModel;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class WindToleranceTest {

    private WindTolerance windTolerance;
    private List<WindToleranceLevel> levels;

    @BeforeEach
    void setUp() {
        // Criar níveis de tolerância ao vento
        levels = new ArrayList<>();
        levels.add(new WindToleranceLevel(5.0, 2.0));
        levels.add(new WindToleranceLevel(10.0, 5.0));
        levels.add(new WindToleranceLevel(15.0, 8.0));

        // Criar objeto WindTolerance
        windTolerance = new WindTolerance(levels);
    }

    @Test
    void testDefaultConstructor() {
        WindTolerance defaultTolerance = new WindTolerance();
        assertNotNull(defaultTolerance.getLevels());
        assertTrue(defaultTolerance.getLevels().isEmpty());
    }

    @Test
    void testConstructorWithParameters() {
        // Verificar se os níveis foram ordenados corretamente
        List<WindToleranceLevel> sortedLevels = windTolerance.getLevels();
        assertEquals(3, sortedLevels.size());
        assertEquals(5.0, sortedLevels.get(0).getMaxWindSpeed());
        assertEquals(10.0, sortedLevels.get(1).getMaxWindSpeed());
        assertEquals(15.0, sortedLevels.get(2).getMaxWindSpeed());
    }

    @Test
    void testConstructorWithUnsortedLevels() {
        // Criar níveis fora de ordem
        List<WindToleranceLevel> unsortedLevels = new ArrayList<>();
        unsortedLevels.add(new WindToleranceLevel(15.0, 8.0));
        unsortedLevels.add(new WindToleranceLevel(5.0, 2.0));
        unsortedLevels.add(new WindToleranceLevel(10.0, 5.0));

        WindTolerance unsortedTolerance = new WindTolerance(unsortedLevels);

        // Verificar se os níveis foram ordenados
        List<WindToleranceLevel> sortedLevels = unsortedTolerance.getLevels();
        assertEquals(3, sortedLevels.size());
        assertEquals(5.0, sortedLevels.get(0).getMaxWindSpeed());
        assertEquals(10.0, sortedLevels.get(1).getMaxWindSpeed());
        assertEquals(15.0, sortedLevels.get(2).getMaxWindSpeed());
    }

    @Test
    void testCalculateTolerance() {
        // Verificar tolerância para diferentes velocidades de vento
        assertEquals(2.0, windTolerance.calculateTolerance(3.0)); // Primeiro nível
        assertEquals(2.0, windTolerance.calculateTolerance(5.0)); // Limite do primeiro nível
        assertEquals(5.0, windTolerance.calculateTolerance(7.0)); // Segundo nível
        assertEquals(5.0, windTolerance.calculateTolerance(10.0)); // Limite do segundo nível
        assertEquals(8.0, windTolerance.calculateTolerance(12.0)); // Terceiro nível
        assertEquals(8.0, windTolerance.calculateTolerance(15.0)); // Limite do terceiro nível
        assertEquals(-1.0, windTolerance.calculateTolerance(20.0)); // Acima do máximo
    }

    @Test
    void testCalculateToleranceWithEmptyLevels() {
        WindTolerance emptyTolerance = new WindTolerance(new ArrayList<>());
        assertEquals(-1.0, emptyTolerance.calculateTolerance(5.0)); // Sem níveis, não é seguro voar
    }

    @Test
    void testGetMaxSafeWindSpeed() {
        // O máximo deve ser 15.0 (do último nível)
        assertEquals(15.0, windTolerance.getMaxSafeWindSpeed());
    }

    @Test
    void testGetMaxSafeWindSpeedWithEmptyLevels() {
        WindTolerance emptyTolerance = new WindTolerance(new ArrayList<>());
        assertEquals(0.0, emptyTolerance.getMaxSafeWindSpeed());
    }

    @Test
    void testGettersAndSetters() {
        // Testar getLevels
        List<WindToleranceLevel> retrievedLevels = windTolerance.getLevels();
        assertEquals(3, retrievedLevels.size());
        assertEquals(levels.get(0), retrievedLevels.get(0));
        assertEquals(levels.get(1), retrievedLevels.get(1));
        assertEquals(levels.get(2), retrievedLevels.get(2));

        // Testar setLevels
        List<WindToleranceLevel> newLevels = new ArrayList<>();
        newLevels.add(new WindToleranceLevel(8.0, 4.0));
        newLevels.add(new WindToleranceLevel(3.0, 1.0));

        windTolerance.setLevels(newLevels);

        // Verificar se os níveis foram ordenados
        List<WindToleranceLevel> sortedNewLevels = windTolerance.getLevels();
        assertEquals(2, sortedNewLevels.size());
        assertEquals(3.0, sortedNewLevels.get(0).getMaxWindSpeed());
        assertEquals(8.0, sortedNewLevels.get(1).getMaxWindSpeed());
    }
}