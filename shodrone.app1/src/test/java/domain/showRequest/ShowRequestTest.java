package domain.showRequest;

import domain.catalogue.Figure;
import domain.costumer.Customer;
import domain.valueObjects.Description;
import domain.valueObjects.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ShowRequestTest {

    private ShowRequestIdentifier identifier;
    private Customer          customer;
    private NumberOfDrones    drones;
    private Duration          duration;
    private Schedule          schedule;
    private Geolocation       location;
    private List<Figure>      figures;
    private Description       description;
    private Description       newFigureDesc;

    @BeforeEach
    void setUp() {
        identifier     = ShowRequestIdentifier.generateCustomIdentifier(1, 2025);
        customer       = new Customer();                         // construtor vazio assumido
        drones         = new NumberOfDrones(5);
        duration       = new Duration(3_600);                    // 60 min
        schedule       = new Schedule(LocalDate.now().plusDays(1), LocalTime.NOON);
        location       = new Geolocation(10.0, 20.0);
        figures        = Collections.singletonList(new Figure());
        description    = new Description("Standard show");
        newFigureDesc  = new Description("New heart-shaped formation");
    }

    /* ---------- CONSTRUTOR ---------- */

    @Test
    void constructor_validWithoutNewFigure_createsObject() {
        ShowRequest req = new ShowRequest(
                identifier, customer, drones, duration, schedule,
                location, figures, description, false, null
        );

        assertEquals(identifier, req.getShowRequestIdentifier());
        assertEquals(customer,   req.getCustomer());
        assertEquals(drones,     req.getNumberOfDrones());
        assertEquals(duration,   req.getDuration());
        assertEquals(schedule,   req.getSchedule());
        assertEquals(location,   req.getLocation());
        assertEquals(figures,    req.getFigures());
        assertEquals(description,req.getDescription());
        assertFalse(req.isHasNewFigure());
    }

    @Test
    void constructor_newFigureMissingDescription_throws() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                new ShowRequest(
                        identifier, customer, drones, duration, schedule,
                        location, figures, description, true, null   // descrição em falta
                )
        );
        assertEquals("New figure is selected, but description is missing.", ex.getMessage());
    }

    @Test
    void constructor_newFigure_valid() {
        ShowRequest req = new ShowRequest(
                identifier, customer, drones, duration, schedule,
                location, figures, description, true, newFigureDesc
        );

        assertTrue(req.isHasNewFigure());
        assertEquals(newFigureDesc, req.getNewFigureDescription());
    }

    /* ---------- EDIT METHODS ---------- */

    @Test
    void editMethods_updateFieldsCorrectly() {
        ShowRequest req = new ShowRequest(
                identifier, customer, drones, duration, schedule,
                location, figures, description, false, null
        );

        NumberOfDrones newDrones = new NumberOfDrones(10);
        req.editNumberOfDrones(newDrones);
        assertEquals(newDrones, req.getNumberOfDrones());

        Duration newDur = new Duration(1_800);
        req.editDuration(newDur);
        assertEquals(newDur, req.getDuration());

        Schedule newSched = new Schedule(LocalDate.now().plusDays(2), LocalTime.MIDNIGHT);
        req.editSchedule(newSched);
        assertEquals(newSched, req.getSchedule());

        Geolocation newLoc = new Geolocation(-45.0, 60.0);
        req.editLocation(newLoc);
        assertEquals(newLoc, req.getLocation());

        List<Figure> newFigs = Collections.emptyList();
        req.setFigures(newFigs);
        assertEquals(newFigs, req.getFigures());

        Description newDesc = new Description("Updated show");
        req.editDescription(newDesc);
        assertEquals(newDesc, req.getDescription());

        req.setHasNewFigure(true);
        assertTrue(req.isHasNewFigure());

        Description anotherDesc = new Description("Star shape");
        req.editNewFigureDescription(anotherDesc);
        assertEquals(anotherDesc, req.getNewFigureDescription());
    }

    /* ---------- equals / hashCode ---------- */

    @Test
    void equalsAndHashCode_identifierBasedEquality() {
        ShowRequest r1 = new ShowRequest(
                identifier, customer, drones, duration, schedule,
                location, figures, description, false, null
        );
        ShowRequest r2 = new ShowRequest(
                identifier, customer, drones, duration, schedule,
                location, figures, description, false, null
        );

        assertEquals(r1, r2);
        assertEquals(r1.hashCode(), r2.hashCode());
    }

    @Test
    void hashCode_differentIdentifiers_differentHashCodes() {
        ShowRequestIdentifier id2 = ShowRequestIdentifier.generateCustomIdentifier(2, 2025);

        ShowRequest r1 = new ShowRequest(
                identifier, customer, drones, duration, schedule,
                location, figures, description, false, null
        );
        ShowRequest r2 = new ShowRequest(
                id2, customer, drones, duration, schedule,
                location, figures, description, false, null
        );

        assertNotEquals(r1.hashCode(), r2.hashCode());
    }

    @Test
    void equals_nullAndDifferentType_returnsFalse() {
        ShowRequest r = new ShowRequest(
                identifier, customer, drones, duration, schedule,
                location, figures, description, false, null
        );

        assertNotEquals(r, null);
        assertNotEquals(r, "not a ShowRequest");
    }

    /* ---------- GETTERS ---------- */

    @Test
    void getId_initiallyNull() {
        ShowRequest req = new ShowRequest(
                identifier, customer, drones, duration, schedule,
                location, figures, description, false, null
        );
        assertNull(req.getId());
    }

    @Test
    void getters_returnCorrectValues() {
        ShowRequest req = new ShowRequest(
                identifier, customer, drones, duration, schedule,
                location, figures, description, true, newFigureDesc
        );

        assertNull(req.getId());
        assertEquals(identifier,    req.getShowRequestIdentifier());
        assertEquals(customer,      req.getCustomer());
        assertEquals(drones,        req.getNumberOfDrones());
        assertEquals(duration,      req.getDuration());
        assertEquals(schedule,      req.getSchedule());
        assertEquals(location,      req.getLocation());
        assertEquals(figures,       req.getFigures());
        assertEquals(description,   req.getDescription());
        assertTrue(req.isHasNewFigure());
        assertEquals(newFigureDesc, req.getNewFigureDescription());
    }
}
