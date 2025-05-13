package domainDTO.mapper;

import domain.costumer.Customer;
import domain.showRequest.ShowRequest;
import domain.valueObjects.Description;
import domain.valueObjects.Duration;
import domain.valueObjects.Geolocation;
import domain.valueObjects.NumberOfDrones;
import domain.showRequest.Schedule;
import domainDTO.ShowRequestDTO;

import java.util.List;
import java.util.stream.Collectors;

public abstract class ShowRequestMapper {

    /**
     * Maps a ShowRequest entity to a ShowRequestDTO
     *
     * @param showRequest The ShowRequest entity to map
     * @return The corresponding ShowRequestDTO
     */
    public static ShowRequestDTO toDTO(ShowRequest showRequest) {
        if (showRequest == null) {
            return null;
        }

        Customer customer = showRequest.getCustomer();
        String customerName = customer != null ? customer.getName().toString() : "";
        Long customerId = customer != null ? customer.getInternID() : null;

        ShowRequestDTO dto = new ShowRequestDTO(
                showRequest.identity(),
                showRequest.getShowRequestIdentifier(),
                customerId,
                customerName,
                Integer.parseInt(showRequest.getNumberOfDrones().toString()),
                showRequest.getDuration().getSeconds(),
                showRequest.getSchedule().getDate(),
                showRequest.getSchedule().getTime(),
                showRequest.getLocation().getLatitude(),
                showRequest.getLocation().getLongitude(),
                showRequest.getDescription().getText(),
                showRequest.getStatus(),
                showRequest.hasProposal()
        );

        // map new-figure fields
        dto.setHasNewFigure(showRequest.isHasNewFigure());
        dto.setFigureExclusive(showRequest.getFigureExclusive() != null && showRequest.getFigureExclusive());
        dto.setExclusivityDurationSeconds(
                showRequest.getExclusivityDurationSeconds() != null ? showRequest.getExclusivityDurationSeconds() : 0
        );
        dto.setNewFigureDescription(
                showRequest.getNewFigureDescription() != null
                        ? showRequest.getNewFigureDescription().getText()
                        : null
        );

        return dto;
    }

    /**
     * Maps a list of ShowRequest entities to a list of ShowRequestDTOs
     *
     * @param showRequests The list of ShowRequest entities to map
     * @return The corresponding list of ShowRequestDTOs
     */
    public static List<ShowRequestDTO> toDTOList(List<ShowRequest> showRequests) {
        return showRequests.stream()
                .map(ShowRequestMapper::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Creates a new ShowRequest entity from the data in the ShowRequestDTO
     * Note: This method is intended for creating new entities and doesn't set the ID
     *
     * @param dto The ShowRequestDTO containing the data
     * @param customer The associated Customer entity
     * @return A new ShowRequest entity
     */
    public static ShowRequest toEntity(ShowRequestDTO dto, Customer customer) {
        if (dto == null) {
            return null;
        }

        NumberOfDrones numberOfDrones = new NumberOfDrones(dto.getNumberOfDrones());
        Duration duration = new Duration(dto.getDurationSeconds());
        Schedule schedule = new Schedule(dto.getScheduleDate(), dto.getScheduleTime());
        Geolocation location = new Geolocation(dto.getLatitude(), dto.getLongitude());
        Description description = new Description(dto.getDescription());

        ShowRequest showRequest = new ShowRequest(
                customer,
                numberOfDrones,
                duration,
                schedule,
                location,
                description
        );

        showRequest.setShowRequestIdentifier(dto.getShowRequestIdentifier());
        showRequest.setStatus(dto.getStatus());

        if (dto.isHasProposal()) {
            showRequest.markProposalCreated();
        }

        // handle new-figure fields
        showRequest.setHasNewFigure(dto.isHasNewFigure());
        if (dto.isHasNewFigure()) {
            showRequest.setFigureExclusive(dto.isFigureExclusive());
            showRequest.setExclusivityDurationSeconds(dto.getExclusivityDurationSeconds());
            if (dto.getNewFigureDescription() != null) {
                showRequest.setNewFigureDescription(new Description(dto.getNewFigureDescription()));
            }
        }

        return showRequest;
    }

    /**
     * Updates an existing ShowRequest entity with data from a ShowRequestDTO
     *
     * @param existingShowRequest The ShowRequest entity to update
     * @param dto The ShowRequestDTO containing the updated data
     * @return The updated ShowRequest entity
     */
    public static ShowRequest updateEntity(ShowRequest existingShowRequest, ShowRequestDTO dto) {
        if (existingShowRequest == null || dto == null) {
            return existingShowRequest;
        }

        // Only update if the show request is editable
        if (existingShowRequest.isEditable()) {
            existingShowRequest.setNumberOfDrones(new NumberOfDrones(dto.getNumberOfDrones()));
            existingShowRequest.setDuration(new Duration(dto.getDurationSeconds()));
            existingShowRequest.setSchedule(new Schedule(dto.getScheduleDate(), dto.getScheduleTime()));
            existingShowRequest.setLocation(new Geolocation(dto.getLatitude(), dto.getLongitude()));
            existingShowRequest.setDescription(new Description(dto.getDescription()));

            // new-figure fields when editable
            existingShowRequest.setHasNewFigure(dto.isHasNewFigure());
            if (dto.isHasNewFigure()) {
                existingShowRequest.setFigureExclusive(dto.isFigureExclusive());
                existingShowRequest.setExclusivityDurationSeconds(dto.getExclusivityDurationSeconds());
                if (dto.getNewFigureDescription() != null) {
                    existingShowRequest.setNewFigureDescription(new Description(dto.getNewFigureDescription()));
                }
            }
        }

        // These fields can always be updated regardless of editable status
        existingShowRequest.setStatus(dto.getStatus());
        existingShowRequest.setShowRequestIdentifier(dto.getShowRequestIdentifier());

        return existingShowRequest;
    }
}
