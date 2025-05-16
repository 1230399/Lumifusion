package controller;

import domain.costumer.Customer;
import domain.costumer.VatNumber;
import domain.representative.Representative;
import domain.showRequest.Schedule;
import domain.showRequest.Status;
import domain.users.Role;
import domain.valueObjects.*;
import domainDTO.ShowRequestDTO;
import domainDTO.mapper.ShowRequestMapper;
import factory.DomainFactory;
import repository.CustomerRepository;
import repository.ShowRequestRepository;
import domain.showRequest.ShowRequest;
import utils.NotificationService;

import java.time.LocalDate;
import java.time.LocalDateTime;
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
    public boolean registerShowRequest(Long cId, Integer numberOfDrones,
                                       Integer duration,
                                       LocalDate schedule,
                                       LocalTime time,
                                       double latitude,
                                       double longitude,
                                       String description,
                                       boolean hasNewFigure,
                                       boolean figureExclusive,
                                       boolean lifeTimeExclusive,
                                       LocalDate exclusivityEndDate,
                                       String newFigureDescription) {

        try {
            Customer c = customerRepo.findById(cId);
            int order = showReqRepo.getNextOrderNumberForYear(schedule.getYear());

            ShowRequest sR = DomainFactory.createShowRequest(c, numberOfDrones, duration, schedule, time, latitude, longitude, description, hasNewFigure, figureExclusive, lifeTimeExclusive, exclusivityEndDate, newFigureDescription, order);
            showReqRepo.save(sR);

            return true;
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
            return false;
        }
    }

    public List<ShowRequestDTO> getAllShowRequests() {
        return showReqRepo.findAll().stream()
                .map(ShowRequestMapper::toDTO)
                .toList();
    }

    public boolean updateShowRequest(ShowRequestDTO dto) {
        try {
            ShowRequest existing = showReqRepo.findById(dto.id);
            if (existing == null) {
                NotificationService.error("Show Request not found by id=" + dto.id);
                return false;
            }

            existing.setNumberOfDrones(new NumberOfDrones(dto.numberOfDrones));

            existing.setDuration(Duration.fromMinutes((int) dto.duration));

            String[] parts = dto.location
                    .replace("lat:", "")
                    .replace("lon:", "")
                    .split(",");
            double lat = Double.parseDouble(parts[0].trim());
            double lon = Double.parseDouble(parts[1].trim());
            existing.setLocation(new Geolocation(lat, lon));

            existing.setDescription(new Description(dto.description));

            existing.setStatus(Status.valueOf(dto.status));

            LocalDateTime dateTime = LocalDateTime.parse(dto.schedule, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            existing.setSchedule(new Schedule(dateTime.toLocalDate(), dateTime.toLocalTime()));

            existing.setHasNewFigure(dto.hasNewFigure);
            existing.setFigureExclusive(dto.figureExclusive != null && dto.figureExclusive);
            existing.setLifetimeExclusivity(dto.lifetimeExclusivity != null && dto.lifetimeExclusivity);

            if (dto.exclusivityEndDate != null) {
                existing.setExclusivityEndDate(new ExclusivityEndDate(dto.exclusivityEndDate));
            } else {
                existing.setExclusivityEndDate(new ExclusivityEndDate());
            }

            if (dto.newFigureDescription != null && !dto.newFigureDescription.isBlank()) {
                existing.setNewFigureDescription(new Description(dto.newFigureDescription));
            } else {
                existing.setNewFigureDescription(null);
            }

            showReqRepo.save(existing);
            return true;

        } catch (Exception e) {
            NotificationService.error("Error editing Show Request: " + e.getMessage());
            return false;
        }
    }



}