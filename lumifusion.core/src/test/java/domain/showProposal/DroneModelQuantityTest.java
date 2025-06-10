package domain.showProposal;

import domain.droneModel.DroneModel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DroneModelQuantityTest {

    @Test
    void constructor_ValidParameters_ShouldCreateInstance() {
        DroneModel droneModel = new DummyDroneModel(1L);
        int quantity = 5;
        DroneModelQuantity dmq = new DroneModelQuantity(droneModel, quantity);

        assertEquals(droneModel, dmq.getDroneModel());
        assertEquals(quantity, dmq.getQuantity());
    }

    @Test
    void constructor_NullDroneModel_ShouldThrowException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            new DroneModelQuantity(null, 5);
        });
        assertEquals("Invalid drone model, quantity or proposal", ex.getMessage());
    }

    @Test
    void constructor_QuantityZeroOrLess_ShouldThrowException() {
        DroneModel droneModel = new DummyDroneModel(1L);

        IllegalArgumentException ex1 = assertThrows(IllegalArgumentException.class, () -> {
            new DroneModelQuantity(droneModel, 0);
        });
        assertEquals("Invalid drone model, quantity or proposal", ex1.getMessage());

        IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class, () -> {
            new DroneModelQuantity(droneModel, -1);
        });
        assertEquals("Invalid drone model, quantity or proposal", ex2.getMessage());
    }

    @Test
    void getDroneModel_ShouldReturnCorrectDroneModel() {
        DroneModel droneModel = new DummyDroneModel(2L);
        DroneModelQuantity dmq = new DroneModelQuantity(droneModel, 3);

        assertSame(droneModel, dmq.getDroneModel());
    }

    @Test
    void getQuantity_ShouldReturnCorrectQuantity() {
        DroneModel droneModel = new DummyDroneModel(3L);
        DroneModelQuantity dmq = new DroneModelQuantity(droneModel, 7);

        assertEquals(7, dmq.getQuantity());
    }

    @Test
    void setQuantity_ValidValue_ShouldUpdateQuantity() {
        DroneModel droneModel = new DummyDroneModel(4L);
        DroneModelQuantity dmq = new DroneModelQuantity(droneModel, 2);

        dmq.setQuantity(10);
        assertEquals(10, dmq.getQuantity());
    }

    @Test
    void setQuantity_ZeroOrNegative_ShouldThrowException() {
        DroneModel droneModel = new DummyDroneModel(5L);
        DroneModelQuantity dmq = new DroneModelQuantity(droneModel, 2);

        IllegalArgumentException ex1 = assertThrows(IllegalArgumentException.class, () -> {
            dmq.setQuantity(0);
        });
        assertEquals("Quantity must be positive", ex1.getMessage());

        IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class, () -> {
            dmq.setQuantity(-5);
        });
        assertEquals("Quantity must be positive", ex2.getMessage());
    }

    @Test
    void testEquals_SameObject_ShouldBeTrue() {
        DroneModel droneModel = new DummyDroneModel(6L);
        DroneModelQuantity dmq = new DroneModelQuantity(droneModel, 3);

        assertEquals(dmq, dmq);
    }

    @Test
    void testEquals_EqualObjects_ShouldBeTrue() {
        DroneModel droneModel1 = new DummyDroneModel(7L);
        DroneModel droneModel2 = new DummyDroneModel(7L);

        DroneModelQuantity dmq1 = new DroneModelQuantity(droneModel1, 4);
        DroneModelQuantity dmq2 = new DroneModelQuantity(droneModel2, 4);

        assertEquals(dmq1, dmq2);
    }

    @Test
    void testEquals_DifferentDroneModels_ShouldBeFalse() {
        DroneModel droneModel1 = new DummyDroneModel(8L);
        DroneModel droneModel2 = new DummyDroneModel(9L);

        DroneModelQuantity dmq1 = new DroneModelQuantity(droneModel1, 4);
        DroneModelQuantity dmq2 = new DroneModelQuantity(droneModel2, 4);

        assertNotEquals(dmq1, dmq2);
    }

    @Test
    void testEquals_DifferentQuantity_ShouldBeFalse() {
        DroneModel droneModel = new DummyDroneModel(10L);

        DroneModelQuantity dmq1 = new DroneModelQuantity(droneModel, 4);
        DroneModelQuantity dmq2 = new DroneModelQuantity(droneModel, 5);

        assertNotEquals(dmq1, dmq2);
    }

    @Test
    void testEquals_NullOrDifferentClass_ShouldBeFalse() {
        DroneModel droneModel = new DummyDroneModel(11L);
        DroneModelQuantity dmq = new DroneModelQuantity(droneModel, 3);

        assertNotEquals(null, dmq);
        assertNotEquals("some string", dmq);
    }

    @Test
    void testHashCode_EqualObjects_ShouldHaveSameHashCode() {
        DroneModel droneModel1 = new DummyDroneModel(12L);
        DroneModel droneModel2 = new DummyDroneModel(12L);

        DroneModelQuantity dmq1 = new DroneModelQuantity(droneModel1, 3);
        DroneModelQuantity dmq2 = new DroneModelQuantity(droneModel2, 3);

        assertEquals(dmq1.hashCode(), dmq2.hashCode());
    }

    @Test
    void testHashCode_DifferentObjects_ShouldHaveDifferentHashCode() {
        DroneModel droneModel1 = new DummyDroneModel(13L);
        DroneModel droneModel2 = new DummyDroneModel(14L);

        DroneModelQuantity dmq1 = new DroneModelQuantity(droneModel1, 3);
        DroneModelQuantity dmq2 = new DroneModelQuantity(droneModel2, 3);

        assertNotEquals(dmq1.hashCode(), dmq2.hashCode());
    }

    private static class DummyDroneModel extends DroneModel {
        private final Long id;

        DummyDroneModel(Long id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof DummyDroneModel that)) return false;
            return id.equals(that.id);
        }

        @Override
        public int hashCode() {
            return id.hashCode();
        }
    }
}
