package controller;

import domain.catalogue.Figure;
import domain.costumer.Customer;
import domain.showRequest.Geolocation;
import domain.showRequest.NumberOfDrones;
import domain.showRequest.Schedule;
import domain.showRequest.ShowRequest;
import domain.valueObjects.Description;
import domain.valueObjects.Duration;
import domainDTO.FigureDTO;
import domainDTO.ShowRequestDTO;
import domainDTO.mapper.ShowRequestMapper;
import factory.DomainFactory;
import repository.CustomerRepository;
import repository.FigureRepository;
import repository.ShowRequestRepository;
import services.auditLog.ActionHistoryService;
import utils.NotificationService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller responsible for managing show requests in the system.
 * This class handles:
 * - Creation and management of customer show requests
 * - Request validation and processing
 * - Management of show request lifecycle
 * - Coordination with customer and figure repositories
 * <p>
 * All significant operations are logged through the ActionHistoryService for audit purposes.
 */
public class ShowRequestController {
    private final CustomerRepository customerRepo;
    private final ShowRequestRepository showReqRepo;
    private final FigureRepository figureRepo;
    private final ActionHistoryService actionHistoryService;
    private final CustomerController customerController;

    /**
     * Constructs a new ShowRequestController.
     * Initializes all required repositories and services for request management.
     */
    public ShowRequestController() {
        this.customerRepo = new CustomerRepository();
        this.showReqRepo = new ShowRequestRepository();
        this.figureRepo = new FigureRepository();
        this.actionHistoryService = new ActionHistoryService();
        this.customerController = new CustomerController();
    }

    /**
     * Registers a new show request based on the provided input parameters.
     *
     * @param cId                  ID of the customer requesting the show.
     * @param numberOfDrones       Number of drones to be used in the show.
     * @param duration             Duration of the show in minutes.
     * @param schedule             Date when the show is scheduled.
     * @param time                 Time when the show is scheduled.
     * @param latitude             Latitude of the show longitude.
     * @param longitude            Longitude of the show longitude.
     * @param description          Description of the show.
     * @param hasNewFigure         Whether the show includes a new figure.
     * @param newFigureDescription Description of the new figure (if applicable).
     * @return true if the show request was successfully registered; false otherwise.
     */
    public boolean registerShowRequest(Long cId, Integer numberOfDrones,
                                       Integer duration,
                                       LocalDate schedule,
                                       LocalTime time,
                                       double latitude,
                                       double longitude,
                                       List<Figure> figures,
                                       String description,
                                       boolean hasNewFigure,
                                       String newFigureDescription) {

        try {
            Customer c = customerRepo.findById(cId);
            if (!customerController.isCustomerValidForOperations(c.getInternID())) {
                NotificationService.error("Customer deleted or in Infringement to the company.");
                return false;
            }
            int order = showReqRepo.getNextOrderNumberForYear(schedule.getYear());

            ShowRequest sR = DomainFactory.createShowRequest(c, numberOfDrones, duration, schedule, time, latitude, longitude, figures, description, hasNewFigure, newFigureDescription, order);
            showReqRepo.save(sR);
            if (sR != null)
                actionHistoryService.logAction("CREATE", "SHOW REQUEST", "Show Request (" + sR.getShowRequestIdentifier() + ") created.");

            return true;
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
            return false;
        }
    }

    /**
     * Retrieves all registered show requests.
     *
     * @return A list of {@link ShowRequestDTO} representing all show requests.
     */
    public List<ShowRequestDTO> getAllShowRequests() {
        return showReqRepo.findAll().stream()
                .map(ShowRequestMapper::toDTO)
                .toList();
    }


    /**
     * Updates an existing show request based on the data provided in the DTO.
     *
     * @param dto A {@link ShowRequestDTO} containing the updated show request data.
     * @return true if the update was successful; false otherwise.
     */
    public boolean updateShowRequest(ShowRequestDTO dto) {
        try {
            ShowRequest existing = showReqRepo.findById(dto.id);

            if (existing == null) {
                NotificationService.error("Show Request not found by id=" + dto.id);
                return false;
            }

            if (!canModifyShowRequest(existing.getId())) {
                NotificationService.error("Customer deleted or in Infringement to the company.");
                return false;
            }

            existing.editNumberOfDrones(new NumberOfDrones(dto.numberOfDrones));

            existing.editDuration(new Duration(dto.duration));

            double lat = dto.latitude;
            double lon = dto.longitude;
            existing.editLocation(new Geolocation(lat, lon));

            existing.editDescription(new Description(dto.description));


            LocalDateTime dateTime = LocalDateTime.parse(dto.schedule, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            existing.editSchedule(new Schedule(dateTime.toLocalDate(), dateTime.toLocalTime()));

            existing.setHasNewFigure(dto.hasNewFigure);

            if (dto.newFigureDescription != null && !dto.newFigureDescription.isBlank()) {
                existing.editNewFigureDescription(new Description(dto.newFigureDescription));
            } else {
                existing.editNewFigureDescription(null);
            }

            if (dto.figures != null) {
                FigureCatalogueController figureCatalogueController = new FigureCatalogueController();
                List<FigureDTO> updatedFiguresDto = figureCatalogueController.getFiguresByCode(dto.figures);
                List<Figure> domainFigures = new ArrayList<>();
                for (FigureDTO f : updatedFiguresDto) {
                    domainFigures.add(figureRepo.findById(f.internID));
                }
                existing.setFigures(domainFigures);
            } else {
                existing.setFigures(new ArrayList<>());
            }

            showReqRepo.save(existing);
            actionHistoryService.logAction("UPDATE", "SHOW REQUEST", "Show Request (" + existing.getShowRequestIdentifier() + ") updated.");
            return true;

        } catch (Exception e) {
            NotificationService.error("Error editing Show Request: " + e.getMessage());
            return false;
        }
    }

    /**
     * Checks whether a given {@link ShowRequest} can be modified based on customer validation rules.
     *
     * <p>The method retrieves the {@link ShowRequest} by its ID and checks if the associated customer's
     * internal ID is valid for operations using the {@code customerController}.</p>
     *
     * @param srID the ID of the {@link ShowRequest} to check.
     * @return {@code true} if the request can be modified; {@code false} otherwise.
     */
    public boolean canModifyShowRequest(Long srID) {
        return customerController.isCustomerValidForOperations(showReqRepo.findById(srID).getCustomer().getInternID());
    }

    /**
     * Retrieves a {@link ShowRequest} entity by its unique identifier.
     *
     * @param showRequestId the ID of the {@link ShowRequest} to retrieve.
     * @return the {@link ShowRequest} associated with the given ID.
     */
    public ShowRequest findRequestById(Long showRequestId) {
        return showReqRepo.findById(showRequestId);
    }
}