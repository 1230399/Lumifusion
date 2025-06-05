package domainDTO;


import domain.showProposal.ProposalStatus;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

/**
 * DTO for transporting data to create a ShowProposal.
 */
public class ShowProposalDTO {
    public Long showProposalId;
    public ShowRequestDTO requestDTO;
    public int numberOfDrones;
    public int duration;
    public double longitude;
    public double latitude;
    public List<FigureDTO> figures;
    public LocalDate proposalDate;
    public LocalTime startTime;
    public ProposalStatus status;
    public Map<DroneModelDTO, Integer> modelQuantities;
    public Map<DroneModelDTO, List<String>> typeModelAssociation;
    public String templateName;
    public String videoUrl;
    public double price;
    public String reportId;
    public String rejectReason;

    public ShowProposalDTO(Long showProposalId, ShowRequestDTO requestDTO, int numberOfDrones, int duration,
                           double longitude, double latitude, LocalDate proposalDate, LocalTime startTime,
                           ProposalStatus status, List<FigureDTO> figureIds, Map<DroneModelDTO, Integer> modelQuantity, Map<DroneModelDTO, List<String>> association, String templateName, String videoUrl,
                           double price, String reportId, String rejectReason) {
        this.showProposalId = showProposalId;
        this.requestDTO = requestDTO;
        this.numberOfDrones = numberOfDrones;
        this.duration = duration;
        this.longitude = longitude;
        this.latitude = latitude;
        this.proposalDate = proposalDate;
        this.startTime = startTime;
        this.status = status;
        this.figures = figureIds;
        this.modelQuantities = modelQuantity;
        this.typeModelAssociation = association;
        this.templateName = templateName;
        this.videoUrl = videoUrl;
        this.price = price;
        this.reportId = reportId;
        this.rejectReason = rejectReason;
    }

    public String getLocation() {
        return String.format("Coordinates: (%.2f, %.2f)", longitude, latitude);
    }

    public String getSchedule() {
        return String.format("Date: %s | Time: %s", proposalDate.toString(), startTime.toString());
    }
}