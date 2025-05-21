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
    private Customer customer;
    private NumberOfDrones drones;
    private Duration duration;
    private Schedule schedule;
    private Geolocation location;
    private List<Figure> figures;
    private Description description;
    private ExclusivityEndDate endDate;
    private Description newFigureDesc;

    @BeforeEach
    void setUp() {
        identifier = ShowRequestIdentifier.generateCustomIdentifier(1, 2025);
        customer = new Customer(); // assuming default constructor
        drones = new NumberOfDrones(5);
        duration = new Duration(3600);
        schedule = new Schedule(LocalDate.now().plusDays(1), LocalTime.NOON);
        location = new Geolocation(10.0, 20.0);
        figures = Collections.singletonList(new Figure());
        description = new Description("Standard show");
        endDate = new ExclusivityEndDate(LocalDate.now().plusMonths(1));
        newFigureDesc = new Description("New heart-shaped formation");
    }

    @Test
    void constructor_validWithoutNewFigure_createsObject() {
        ShowRequest request = new ShowRequest(
                identifier,
                customer,
                drones,
                duration,
                schedule,
                location,
                figures,
                description,
                false,
                null,
                false,
                null,
                null
        );

        assertEquals(identifier, request.getShowRequestIdentifier());
        assertEquals(customer, request.getCustomer());
        assertEquals(drones, request.getNumberOfDrones());
        assertEquals(duration, request.getDuration());
        assertEquals(schedule, request.getSchedule());
        assertEquals(location, request.getLocation());
        assertEquals(figures, request.getFigures());
        assertEquals(description, request.getDescription());
        assertFalse(request.isHasNewFigure());
        assertEquals(Status.WITHOUT_PROPOSAL, request.getStatus());
    }

    @Test
    void constructor_newFigureMissingDescription_throws() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            new ShowRequest(
                    identifier,
                    customer,
                    drones,
                    duration,
                    schedule,
                    location,
                    figures,
                    description,
                    true,
                    false,
                    false,
                    endDate,
                    null
            );
        });
        assertEquals("New figure is selected, but description is missing.", ex.getMessage());
    }

    @Test
    void constructor_exclusivityWithoutFigure_throws() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            new ShowRequest(
                    identifier,
                    customer,
                    drones,
                    duration,
                    schedule,
                    location,
                    figures,
                    description,
                    false,
                    true,
                    false,
                    null,
                    null
            );
        });
        assertEquals("Figure exclusivity cannot be set when no new figure exists.", ex.getMessage());
    }

    @Test
    void constructor_lifetimeExclusivityMissing_throws() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            new ShowRequest(
                    identifier,
                    customer,
                    drones,
                    duration,
                    schedule,
                    location,
                    figures,
                    description,
                    true,
                    true,
                    null,
                    null,
                    newFigureDesc
            );
        });
        assertEquals("Lifetime exclusivity option must be specified.", ex.getMessage());
    }

    @Test
    void constructor_lifetimeExclusivityWithEndDate_throws() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            new ShowRequest(
                    identifier,
                    customer,
                    drones,
                    duration,
                    schedule,
                    location,
                    figures,
                    description,
                    true,
                    true,
                    true,
                    endDate,
                    newFigureDesc
            );
        });
        assertEquals("Lifetime exclusivity cannot have a specific duration.", ex.getMessage());
    }

    @Test
    void editMethods_updateFieldsCorrectly() {
        ShowRequest request = new ShowRequest(
                identifier,
                customer,
                drones,
                duration,
                schedule,
                location,
                figures,
                description,
                false,
                null,
                false,
                null,
                null
        );

        NumberOfDrones newDrones = new NumberOfDrones(10);
        request.editNumberOfDrones(newDrones);
        assertEquals(newDrones, request.getNumberOfDrones());

        Duration newDuration = new Duration(1800);
        request.editDuration(newDuration);
        assertEquals(newDuration, request.getDuration());

        Schedule newSchedule = new Schedule(LocalDate.now().plusDays(2), LocalTime.MIDNIGHT);
        request.editSchedule(newSchedule);
        assertEquals(newSchedule, request.getSchedule());

        Geolocation newLocation = new Geolocation(-45.0, 60.0);
        request.editLocation(newLocation);
        assertEquals(newLocation, request.getLocation());

        List<Figure> newFigures = Collections.emptyList();
        request.setFigures(newFigures);
        assertEquals(newFigures, request.getFigures());

        Description newDesc = new Description("Updated show");
        request.editDescription(newDesc);
        assertEquals(newDesc, request.getDescription());

        request.editStatus(Status.WITH_PROPOSAL);
        assertEquals(Status.WITH_PROPOSAL, request.getStatus());

        request.setHasNewFigure(true);
        assertTrue(request.isHasNewFigure());

        request.changeExclusivity(false);
        assertFalse(request.getFigureExclusive());

        request.setLifetimeExclusivity(true);
        assertTrue(request.getLifetimeExclusivity());

        ExclusivityEndDate newEnd = new ExclusivityEndDate(LocalDate.now().plusDays(10));
        request.changeExclusivityEndDate(newEnd);
        assertEquals(newEnd, request.getExclusivityEndDate());

        Description newFigDesc = new Description("Star shape");
        request.editNewFigureDescription(newFigDesc);
        assertEquals(newFigDesc, request.getNewFigureDescription());
    }

    @Test
    void equalsAndHashCode_identifierBasedEquality() {
        ShowRequest req1 = new ShowRequest(
                identifier,
                customer,
                drones,
                duration,
                schedule,
                location,
                figures,
                description,
                false,
                null,
                false,
                null,
                null
        );
        ShowRequest req2 = new ShowRequest(
                identifier,
                customer,
                drones,
                duration,
                schedule,
                location,
                figures,
                description,
                false,
                null,
                false,
                null,
                null
        );

        assertEquals(req1, req2);
        assertEquals(req1.hashCode(), req2.hashCode());
    }

    @Test
    void hashCode_differentIdentifiers_differentHashCodes() {
        ShowRequestIdentifier id2 = ShowRequestIdentifier.generateCustomIdentifier(2, 2025);

        ShowRequest req1 = new ShowRequest(
                identifier, customer, drones, duration, schedule, location, figures,
                description, false, null, false, null, null
        );
        ShowRequest req2 = new ShowRequest(
                id2, customer, drones, duration, schedule, location, figures,
                description, false, null, false, null, null
        );

        assertNotEquals(req1.hashCode(), req2.hashCode());
    }

    @Test
    void equals_nullAndDifferentType_returnsFalse() {
        ShowRequest req = new ShowRequest(
                identifier, customer, drones, duration, schedule, location, figures,
                description, false, null, false, null, null
        );

        assertNotEquals(req, null);
        assertNotEquals(req, "Not a ShowRequest");
    }

    @Test
    void constructor_newFigureWithoutExclusivity_valid() {
        ShowRequest request = new ShowRequest(
                identifier,
                customer,
                drones,
                duration,
                schedule,
                location,
                figures,
                description,
                true,
                false,
                false,
                null,
                newFigureDesc
        );

        assertTrue(request.isHasNewFigure());
        assertFalse(request.getFigureExclusive());
        assertNull(request.getExclusivityEndDate());
    }

    @Test
    void getId_initiallyNull() {
        ShowRequest request = new ShowRequest(
                identifier,
                customer,
                drones,
                duration,
                schedule,
                location,
                figures,
                description,
                false,
                null,
                false,
                null,
                null
        );

        assertNull(request.getId());
    }

    @Test
    void getters_returnCorrectValues() {
        ShowRequest request = new ShowRequest(
                identifier,
                customer,
                drones,
                duration,
                schedule,
                location,
                figures,
                description,
                true,
                true,
                false,
                endDate,
                newFigureDesc
        );

        assertNull(request.getId());
        assertEquals(identifier, request.getShowRequestIdentifier());
        assertEquals(customer, request.getCustomer());
        assertEquals(drones, request.getNumberOfDrones());
        assertEquals(duration, request.getDuration());
        assertEquals(schedule, request.getSchedule());
        assertEquals(location, request.getLocation());
        assertEquals(figures, request.getFigures());
        assertEquals(description, request.getDescription());
        assertEquals(Status.WITHOUT_PROPOSAL, request.getStatus());
        assertTrue(request.isHasNewFigure());
        assertTrue(request.getFigureExclusive());
        assertFalse(request.getLifetimeExclusivity());
        assertEquals(endDate, request.getExclusivityEndDate());
        assertEquals(newFigureDesc, request.getNewFigureDescription());
    }

}
