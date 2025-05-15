package domainDTO;

import domain.showRequest.Status;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Data Transfer Object for ShowRequest entity.
 */
public class ShowRequestDTO {
    public Long id;
    public String showRequestIdentifier;
    public String customerVatNumber;
    public Integer numberOfDrones;
    public Integer duration;               // ex: duração em horas
    public String schedule;                // ex: "2025-06-01T20:00"
    public String location;                // ex: "lat:..., lon:..."
    public String description;
    public String status;
    public boolean hasNewFigure;
    public Boolean figureExclusive;
    public Integer exclusivityDuration;    // ex: dias de exclusividade
    public String newFigureDescription;

    public ShowRequestDTO() {}

    public ShowRequestDTO(Long id,
                          String showRequestIdentifier,
                          String customerVatNumber,
                          Integer numberOfDrones,
                          Integer duration,
                          String schedule,
                          String location,
                          String description,
                          String status,
                          boolean hasNewFigure,
                          Boolean figureExclusive,
                          Integer exclusivityDuration,
                          String newFigureDescription) {
        this.id = id;
        this.showRequestIdentifier = showRequestIdentifier;
        this.customerVatNumber = customerVatNumber;
        this.numberOfDrones = numberOfDrones;
        this.duration = duration;
        this.schedule = schedule;
        this.location = location;
        this.description = description;
        this.status = status;
        this.hasNewFigure = hasNewFigure;
        this.figureExclusive = figureExclusive;
        this.exclusivityDuration = exclusivityDuration;
        this.newFigureDescription = newFigureDescription;
    }
}
