package controller;

import domain.costumer.Customer;
import domain.costumer.StatusCostumer;
import domain.showRequest.Schedule;
import domain.showRequest.ShowRequest;
import domain.showRequest.Status;
import domain.valueObjects.Description;
import domain.valueObjects.Duration;
import domain.valueObjects.Geolocation;
import domain.valueObjects.NumberOfDrones;
import domainDTO.ShowRequestDTO;
import domainDTO.mapper.ShowRequestMapper;
import repository.CustomerRepository;
import repository.ShowRequestRepository;
import utils.NotificationService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ShowRequestController {

    private final CustomerRepository customerRepository;
    private final ShowRequestRepository showRequestRepository;

    public ShowRequestController(CustomerRepository customerRepository, ShowRequestRepository showRequestRepository) {
        this.customerRepository = customerRepository;
        this.showRequestRepository = showRequestRepository;
    }

    public void registerShowRequest(ShowRequestDTO dto) {
        try {
            Customer customer = customerRepository.findByVatNumber(dto.getCustomerId().toString());
            if (customer == null) {
                NotificationService.warning("Cliente não encontrado com o VAT fornecido.");
                return;
            }

            if (customer.getStatus() == StatusCostumer.DELETED || customer.getStatus() == StatusCostumer.INFRINGEMENT) {
                NotificationService.error("Não é possível criar um show request para um cliente excluído ou em infração.");
                return;
            }

            if (dto.getShowRequestIdentifier() == null || dto.getShowRequestIdentifier().isEmpty()) {
                dto.setShowRequestIdentifier(generateShowRequestId());
            }

            if (dto.getStatus() == null) {
                dto.setStatus(Status.NOT_SIMULATED);
            }

            ShowRequest request = ShowRequestMapper.toEntity(dto, customer);

            showRequestRepository.save(request);

            NotificationService.info("Show request registrado com sucesso. ID: " + request.getShowRequestIdentifier());
            NotificationService.info("Status do show request: " + request.getStatus());

        } catch (Exception e) {
            NotificationService.error("Falha ao registrar show request: " + e.getMessage());
        }
    }

    public void registerShowRequest(
            String vatNumber,
            int numberOfDrones,
            int durationMinutes,
            String descriptionText,
            double latitude,
            double longitude,
            LocalDate date,
            LocalTime time
    ) {
        Customer customer = customerRepository.findByVatNumber(vatNumber);
        if (customer == null) {
            NotificationService.warning("Cliente não encontrado com o VAT fornecido.");
            return;
        }

        ShowRequestDTO dto = new ShowRequestDTO();
        dto.setCustomerId(customer.getInternID());
        dto.setCustomerName(customer.getName().toString());
        dto.setNumberOfDrones(numberOfDrones);
        dto.setDurationSeconds(durationMinutes * 60); // Convertendo para segundos
        dto.setDescription(descriptionText);
        dto.setLatitude(latitude);
        dto.setLongitude(longitude);
        dto.setScheduleDate(date);
        dto.setScheduleTime(time);
        dto.setShowRequestIdentifier(generateShowRequestId());
        dto.setStatus(Status.NOT_SIMULATED);
        registerShowRequest(dto);
    }

    public List<ShowRequestDTO> listShowRequestsByCustomer(String vatNumber) {
        Customer customer = customerRepository.findByVatNumber(vatNumber);
        if (customer == null) {
            NotificationService.warning("Cliente não encontrado.");
            return List.of();
        }
        List<ShowRequest> requests = showRequestRepository.findByCustomerId(customer.getInternID());
        return ShowRequestMapper.toDTOList(requests);
    }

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

    public void editShowRequest(
            long showRequestId,
            int numberOfDrones,
            int durationMinutes,
            String descriptionText,
            double latitude,
            double longitude,
            LocalDate date,
            LocalTime time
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

        editShowRequest(dto);
    }

    private String generateShowRequestId() {
        return "SR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}