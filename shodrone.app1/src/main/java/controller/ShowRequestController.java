package controller;

import domain.costumer.VatNumber;
import domain.showRequest.Schedule;
import domain.valueObjects.Duration;
import domain.valueObjects.ExclusivityDuration;
import domain.valueObjects.Geolocation;
import domain.valueObjects.NumberOfDrones;
import domainDTO.ShowRequestDTO;
import domainDTO.mapper.ShowRequestMapper;
import repository.CustomerRepository;
import repository.ShowRequestRepository;
import domain.showRequest.ShowRequest;
import utils.NotificationService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

/**
 * Controller for managing show requests.
 */
public class ShowRequestController {
    private final CustomerRepository customerRepo;
    private final ShowRequestRepository showReqRepo;

    public ShowRequestController() {
        this.customerRepo = new CustomerRepository();
        this.showReqRepo = new ShowRequestRepository();
    }

    /**
     * Registers a show request based on the provided DTO.
     */
    public void registerShowRequest(ShowRequestDTO dto) {
        try {
            // Parse schedule
            LocalDate date = LocalDate.parse(dto.schedule.substring(0,10));
            LocalTime time = LocalTime.parse(dto.schedule.substring(11));
            Schedule sched = new Schedule(date, time);

            // Build VO objects
            VatNumber vat = new VatNumber(dto.customerVatNumber);
            NumberOfDrones nod = new NumberOfDrones(dto.numberOfDrones);
            Duration dur = Duration.fromMinutes(dto.duration);
            Geolocation loc = new Geolocation(
                    Double.parseDouble(dto.location.split(",")[0]),
                    Double.parseDouble(dto.location.split(",")[1])
            );
            ExclusivityDuration excl = dto.exclusivityDuration != null
                    ? new ExclusivityDuration(dto.exclusivityDuration)
                    : null;

            ShowRequest sr = ShowRequest.createShowRequest(
                    vat,
                    customerRepo,
                    UUID.randomUUID().toString(),
                    nod,
                    dur,
                    sched,
                    loc,
                    new domain.valueObjects.Description(dto.description),
                    dto.hasNewFigure,
                    dto.figureExclusive,
                    excl,
                    dto.newFigureDescription != null
                            ? new domain.valueObjects.Description(dto.newFigureDescription)
                            : null
            );

            showReqRepo.save(sr);
            NotificationService.info("ShowRequest created successfully");
        } catch (Exception e) {
            NotificationService.error("Failed to create ShowRequest: " + e.getMessage());
        }
    }

    public List<ShowRequestDTO> getAllShowRequests() {
        return showReqRepo.findAll().stream()
                .map(ShowRequestMapper::toDTO)
                .toList();
    }

}