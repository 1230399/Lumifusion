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
    public Long customerId;
    public String customerName;
    public int numberOfDrones;
    public int durationSeconds;
    public LocalDate scheduleDate;
    public LocalTime scheduleTime;
    public double latitude;
    public double longitude;
    public String description;
    public Status status;
    public boolean hasProposal;
    private boolean hasNewFigure;
    private boolean figureExclusive;
    private int exclusivityDurationMonths;
    private String newFigureDescription;

    /**
     * Default constructor.
     */
    public ShowRequestDTO() {
    }

    /**
     * Constructs a ShowRequestDTO.
     *
     * @param id                    the show request ID
     * @param showRequestIdentifier the identifier
     * @param customerId            the customer ID
     * @param customerName          the customer name
     * @param numberOfDrones        number of drones
     * @param durationSeconds       duration in seconds
     * @param scheduleDate          scheduled date
     * @param scheduleTime          scheduled time
     * @param latitude              latitude
     * @param longitude             longitude
     * @param description           description
     * @param status                status
     * @param hasProposal           whether it has a proposal
     */
    public ShowRequestDTO(Long id, String showRequestIdentifier, Long customerId, String customerName,
                          int numberOfDrones, int durationSeconds, LocalDate scheduleDate, LocalTime scheduleTime,
                          double latitude, double longitude, String description,
                          Status status, boolean hasProposal) {
        this.id = id;
        this.showRequestIdentifier = showRequestIdentifier;
        this.customerId = customerId;
        this.customerName = customerName;
        this.numberOfDrones = numberOfDrones;
        this.durationSeconds = durationSeconds;
        this.scheduleDate = scheduleDate;
        this.scheduleTime = scheduleTime;
        this.latitude = latitude;
        this.longitude = longitude;
        this.description = description;
        this.status = status;
        this.hasProposal = hasProposal;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getShowRequestIdentifier() {
        return showRequestIdentifier;
    }

    public void setShowRequestIdentifier(String showRequestIdentifier) {
        this.showRequestIdentifier = showRequestIdentifier;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public int getNumberOfDrones() {
        return numberOfDrones;
    }

    public void setNumberOfDrones(int numberOfDrones) {
        this.numberOfDrones = numberOfDrones;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(int durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public LocalDate getScheduleDate() {
        return scheduleDate;
    }

    public void setScheduleDate(LocalDate scheduleDate) {
        this.scheduleDate = scheduleDate;
    }

    public LocalTime getScheduleTime() {
        return scheduleTime;
    }

    public void setScheduleTime(LocalTime scheduleTime) {
        this.scheduleTime = scheduleTime;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public boolean isHasProposal() {
        return hasProposal;
    }

    public void setHasProposal(boolean hasProposal) {
        this.hasProposal = hasProposal;
    }

    public boolean isHasNewFigure() {
        return hasNewFigure;
    }

    public void setHasNewFigure(boolean hasNewFigure) {
        this.hasNewFigure = hasNewFigure;
    }

    public boolean isFigureExclusive() {
        return figureExclusive;
    }

    public void setFigureExclusive(boolean figureExclusive) {
        this.figureExclusive = figureExclusive;
    }

    public int getExclusivityDurationMonths() {
        return exclusivityDurationMonths;
    }

    public void setExclusivityDurationMonths(int exclusivityDurationMonths) {
        this.exclusivityDurationMonths = exclusivityDurationMonths;
    }

    public String getNewFigureDescription() {
        return newFigureDescription;
    }

    public void setNewFigureDescription(String newFigureDescription) {
        this.newFigureDescription = newFigureDescription;
    }
}