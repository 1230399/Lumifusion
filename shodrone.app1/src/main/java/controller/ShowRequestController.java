package controller;

import domain.costumer.Customer;
import domain.costumer.StatusCostumer;
import domain.showRequest.ShowRequest;
import domain.showRequest.Status;
import domainDTO.ShowRequestDTO;
import domainDTO.mapper.ShowRequestMapper;
import repository.CustomerRepository;
import repository.ShowRequestRepository;
import utils.NotificationService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

/**
 * Controller for managing show requests.
 */
public class ShowRequestController {

    private final CustomerRepository customerRepository;
    private final ShowRequestRepository showRequestRepository;

    /**
     * Constructs a ShowRequestController and initializes repositories.
     */
    public ShowRequestController() {
        this.customerRepository = new CustomerRepository();
        this.showRequestRepository = new ShowRequestRepository();
    }

    /**
     * Registers a show request based on the provided DTO.
     *
     * @param dto the ShowRequestDTO containing request data
     */
    public void registerShowRequest(ShowRequestDTO dto) {
        try {
            Customer customer = customerRepository.findByVatNumber(dto.getCustomerId().toString());
            if (customer == null) {
                NotificationService.warning("Cliente não encontrado com o VAT fornecido.");
                return;
            }

            if (customer.getStatus() == StatusCostumer.DELETED ||
                    customer.getStatus() == StatusCostumer.INFRINGEMENT) {
                NotificationService.error("Não é possível criar um show request para um cliente excluído ou em infração.");
                return;
            }

            // Generate identifier and default status if missing
            if (dto.getShowRequestIdentifier() == null || dto.getShowRequestIdentifier().isEmpty()) {
                dto.setShowRequestIdentifier(generateShowRequestId());
            }
            if (dto.getStatus() == null) {
                dto.setStatus(Status.NOT_SIMULATED);
            }

            // Map to entity and persist
            ShowRequest request = ShowRequestMapper.toEntity(dto, customer);
            showRequestRepository.save(request);

            // Show only one notification with the ID
            NotificationService.info("Show request registrado com sucesso. ID: " + request.getShowRequestIdentifier());
        } catch (Exception e) {
            NotificationService.error("Falha ao registrar show request: " + e.getMessage());
        }
    }

    /**
     * Lists all show requests.
     *
     * @return list of ShowRequestDTO
     */
    public List<ShowRequestDTO> listAllShowRequests() {
        List<ShowRequest> requests = showRequestRepository.findAll();
        return ShowRequestMapper.toDTOList(requests);
    }

    /**
     * Lists all show requests for a given customer's VAT.
     *
     * @param vatNumber the VAT number of the customer
     * @return list of ShowRequestDTO for the customer
     */
    public List<ShowRequestDTO> listShowRequestsByCustomer(String vatNumber) {
        if (vatNumber == null || vatNumber.isBlank()) {
            return listAllShowRequests();
        }
        Customer customer = customerRepository.findByVatNumber(vatNumber);
        if (customer == null) {
            NotificationService.warning("Cliente não encontrado.");
            return List.of();
        }
        List<ShowRequest> requests = showRequestRepository.findByCustomerId(customer.getInternID());
        return ShowRequestMapper.toDTOList(requests);
    }

    /**
     * Edits an existing show request based on a DTO.
     *
     * @param dto the ShowRequestDTO with updated data
     */
    public void editShowRequest(ShowRequestDTO dto) {
        ShowRequest existingRequest = showRequestRepository.findById(dto.getId());
        if (existingRequest == null) {
            NotificationService.warning("Show request não encontrado.");
            return;
        }
        if (!existingRequest.isEditable()) {
            NotificationService.error("Este show request já possui uma proposta e não pode ser editado.");
            return;
        }
        try {
            ShowRequest updatedRequest = ShowRequestMapper.updateEntity(existingRequest, dto);
            showRequestRepository.save(updatedRequest);
            NotificationService.info("Show request atualizado com sucesso.");
        } catch (Exception e) {
            NotificationService.error("Falha ao atualizar show request: " + e.getMessage());
        }
    }

    /**
     * Overloaded edit: edits using primitive parameters.
     *
     * @param showRequestId        the show request ID
     * @param numberOfDrones       number of drones
     * @param durationMinutes      duration in minutes
     * @param descriptionText      description
     * @param latitude             latitude
     * @param longitude            longitude
     * @param date                 scheduled date
     * @param time                 scheduled time
     * @param hasNewFigure         whether it has a new figure
     * @param figureExclusive      whether the figure is exclusive
     * @param exclusivityMonths    exclusivity duration in months
     * @param newFigureDescription description of the new figure
     */
    public void editShowRequest(
            long showRequestId,
            int numberOfDrones,
            int durationMinutes,
            String descriptionText,
            double latitude,
            double longitude,
            LocalDate date,
            LocalTime time,
            boolean hasNewFigure,
            boolean figureExclusive,
            int exclusivityMonths,
            String newFigureDescription
    ) {
        ShowRequest existingRequest = showRequestRepository.findById(showRequestId);
        if (existingRequest == null) {
            NotificationService.warning("Show request não encontrado.");
            return;
        }
        ShowRequestDTO dto = ShowRequestMapper.toDTO(existingRequest);
        dto.setNumberOfDrones(numberOfDrones);
        dto.setDurationSeconds(durationMinutes * 60);
        dto.setDescription(descriptionText);
        dto.setLatitude(latitude);
        dto.setLongitude(longitude);
        dto.setScheduleDate(date);
        dto.setScheduleTime(time);

        dto.setHasNewFigure(hasNewFigure);
        dto.setFigureExclusive(figureExclusive);
        if (hasNewFigure && figureExclusive) {
            dto.setExclusivityDurationMonths(exclusivityMonths);
        }
        dto.setNewFigureDescription(newFigureDescription);

        editShowRequest(dto);
    }

    /**
     * Generates a unique identifier for a show request.
     *
     * @return a unique show request identifier string
     */
    private String generateShowRequestId() {
        return "SR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
