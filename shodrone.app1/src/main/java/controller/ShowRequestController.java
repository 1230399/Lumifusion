package controller;

import domain.catalogue.Figure;
import domain.costumer.Customer;
import domain.showRequest.*;
import domain.valueObjects.Description;
import domain.valueObjects.Duration;
import domainDTO.FigureDTO;
import domainDTO.ShowRequestDTO;
import domainDTO.mapper.ShowRequestMapper;
import factory.DomainFactory;
import repository.CustomerRepository;
import repository.FigureRepository;
import repository.ShowRequestRepository;
import utils.NotificationService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller for managing show requests.
 */
public class ShowRequestController {
    private final CustomerRepository customerRepo;
    private final ShowRequestRepository showReqRepo;
    private final FigureRepository figureRepo;

    public ShowRequestController() {
        this.customerRepo = new CustomerRepository();
        this.showReqRepo = new ShowRequestRepository();
        this.figureRepo = new FigureRepository();
    }

    /**
     * Registers a new show request based on the provided input parameters.
     *
     * @param cId                  ID of the customer requesting the show.
     * @param numberOfDrones       Number of drones to be used in the show.
     * @param duration             Duration of the show in minutes.
     * @param schedule             Date when the show is scheduled.
     * @param time                 Time when the show is scheduled.
     * @param latitude             Latitude of the show location.
     * @param longitude            Longitude of the show location.
     * @param description          Description of the show.
     * @param hasNewFigure         Whether the show includes a new figure.
     * @param figureExclusive      Whether the figure is exclusive to the customer.
     * @param lifeTimeExclusive    Whether the exclusivity lasts for a lifetime.
     * @param exclusivityEndDate   Date when the exclusivity ends (if applicable).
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
                                       boolean figureExclusive,
                                       boolean lifeTimeExclusive,
                                       LocalDate exclusivityEndDate,
                                       String newFigureDescription) {

        try {
            Customer c = customerRepo.findById(cId);
            int order = showReqRepo.getNextOrderNumberForYear(schedule.getYear());

            ShowRequest sR = DomainFactory.createShowRequest(c, numberOfDrones, duration, schedule, time, latitude, longitude, figures, description, hasNewFigure, figureExclusive, lifeTimeExclusive, exclusivityEndDate, newFigureDescription, order);
            showReqRepo.save(sR);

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

            if (existing.getStatus() == Status.WITH_PROPOSAL) {
                NotificationService.error("Cannot edit a Show Request with status 'WITH_PROPOSAL'.");
                return false;
            }

            existing.editNumberOfDrones(new NumberOfDrones(dto.numberOfDrones));

            existing.editDuration(Duration.fromMinutes((int) dto.duration));

            String[] parts = dto.location
                    .replace("lat:", "")
                    .replace("lon:", "")
                    .split(",");
            double lat = Double.parseDouble(parts[0].trim());
            double lon = Double.parseDouble(parts[1].trim());
            existing.editLocation(new Geolocation(lat, lon));

            existing.editDescription(new Description(dto.description));

            existing.editStatus(Status.valueOf(dto.status));

            LocalDateTime dateTime = LocalDateTime.parse(dto.schedule, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            existing.editSchedule(new Schedule(dateTime.toLocalDate(), dateTime.toLocalTime()));

            existing.setHasNewFigure(dto.hasNewFigure);
            existing.changeExclusivity(dto.figureExclusive != null && dto.figureExclusive);
            existing.setLifetimeExclusivity(dto.lifetimeExclusivity != null && dto.lifetimeExclusivity);

            if (dto.exclusivityEndDate != null) {
                existing.changeExclusivityEndDate(new ExclusivityEndDate(dto.exclusivityEndDate));
            } else {
                existing.changeExclusivityEndDate(new ExclusivityEndDate());
            }

            if (dto.newFigureDescription != null && !dto.newFigureDescription.isBlank()) {
                existing.editNewFigureDescription(new Description(dto.newFigureDescription));
            } else {
                existing.editNewFigureDescription(null);
            }

            // Update the figures with the new selection using FigureCatalogueController
            if (dto.figures != null) {
                // Use FigureCatalogueController to get figures by codes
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
            return true;

        } catch (Exception e) {
            NotificationService.error("Error editing Show Request: " + e.getMessage());
            //e.printStackTrace(); // For debugging
            return false;
        }
    }
}