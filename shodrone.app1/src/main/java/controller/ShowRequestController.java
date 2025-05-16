package controller;

import domain.costumer.Customer;
import domain.costumer.VatNumber;
import domain.representative.Representative;
import domain.showRequest.Schedule;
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

}