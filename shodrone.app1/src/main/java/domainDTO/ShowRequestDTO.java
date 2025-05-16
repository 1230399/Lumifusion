package domainDTO;

import domain.showRequest.Status;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Data Transfer Object for ShowRequest entity.
 */
public class ShowRequestDTO {
    public Long id;
    public String showRequestIdentifier;
    public String customerVatNumber;
    public Integer numberOfDrones;
    public double duration;
    public String schedule;
    public String location;
    public List<String> figures;
    public String description;
    public String status;
    public boolean hasNewFigure;
    public Boolean figureExclusive;
    public Boolean lifetimeExclusivity;
    public LocalDate exclusivityEndDate;
    public String newFigureDescription;

    public ShowRequestDTO() {}

    /**
     * Full constructor for creating a ShowRequestDTO.
     *
     * @param id                   the internal ID
     * @param showRequestIdentifier the show request identifier
     * @param customerVatNumber    the customer's VAT number
     * @param numberOfDrones       number of drones requested
     * @param duration             duration in hours
     * @param schedule             schedule as a date-time string
     * @param location             location as "lat:..., lon:..."
     * @param description          description of the show
     * @param status               current status
     * @param hasNewFigure         if a new figure is included
     * @param figureExclusive      if the new figure is exclusive
     * @param lifetimeExclusivity  if the exclusivity is lifetime
     * @param exclusivityEndDate   exclusivity expiration date
     * @param newFigureDescription description of the new figure
     */
    public ShowRequestDTO(Long id,
                          String showRequestIdentifier,
                          String customerVatNumber,
                          Integer numberOfDrones,
                          double duration,
                          String schedule,
                          String location,
                          List<String> figures,
                          String description,
                          String status,
                          boolean hasNewFigure,
                          Boolean figureExclusive,
                          Boolean lifetimeExclusivity,
                          LocalDate exclusivityEndDate,
                          String newFigureDescription) {
        this.id = id;
        this.showRequestIdentifier = showRequestIdentifier;
        this.customerVatNumber = customerVatNumber;
        this.numberOfDrones = numberOfDrones;
        this.duration = duration;
        this.schedule = schedule;
        this.location = location;
        this.figures = figures;
        this.description = description;
        this.status = status;
        this.hasNewFigure = hasNewFigure;
        this.figureExclusive = figureExclusive;
        this.lifetimeExclusivity = lifetimeExclusivity;
        this.exclusivityEndDate = exclusivityEndDate;
        this.newFigureDescription = newFigureDescription;
    }
}
