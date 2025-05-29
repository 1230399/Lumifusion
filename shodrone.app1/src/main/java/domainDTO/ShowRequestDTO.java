package domainDTO;

import java.util.List;

/**
 * Data Transfer Object for ShowRequest entity.
 */
public class ShowRequestDTO {
    public Long id;
    public String showRequestIdentifier;
    public String customerVatNumber;
    public Integer numberOfDrones;
    public int duration;
    public String schedule;
    public double longitude;
    public double latitude;
    public List<String> figures;
    public String description;
    public String status;
    public boolean hasNewFigure;
    public String newFigureDescription;

    public ShowRequestDTO() {
    }

    /**
     * Full constructor for creating a ShowRequestDTO.
     *
     * @param id                    the internal ID
     * @param showRequestIdentifier the show request identifier
     * @param customerVatNumber     the customer's VAT number
     * @param numberOfDrones        number of drones requested
     * @param duration              duration in hours
     * @param schedule              schedule as a date-time string
     * @param longitude              longitude as "lat:..., lon:..."
     * @param description           description of the show
     * @param hasNewFigure          if a new figure is included
     * @param newFigureDescription  description of the new figure
     */
    public ShowRequestDTO(Long id,
                          String showRequestIdentifier,
                          String customerVatNumber,
                          Integer numberOfDrones,
                          int duration,
                          String schedule,
                          double longitude,
                          double latitude,
                          List<String> figures,
                          String description,
                          boolean hasNewFigure,
                          String newFigureDescription) {
        this.id = id;
        this.showRequestIdentifier = showRequestIdentifier;
        this.customerVatNumber = customerVatNumber;
        this.numberOfDrones = numberOfDrones;
        this.duration = duration;
        this.schedule = schedule;
        this.longitude =longitude;
        this.latitude = latitude;
        this.figures = figures;
        this.description = description;
        this.status = status;
        this.hasNewFigure = hasNewFigure;
        this.newFigureDescription = newFigureDescription;
    }

    public String getLocation() {
        return "lat: " + latitude + ", lon: " + longitude;
    }
}
