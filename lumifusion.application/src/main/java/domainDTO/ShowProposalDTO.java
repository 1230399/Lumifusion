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
    public String showProposalIdentifier;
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
    public List<AssociatedFigureDTO> typeModelAssociation;
    public String templateName;
    public String videoUrl;
    public double price;
    public String reportId;
    public String rejectReason;
    public String description;
    public String costumerName;
    public String proposalText;

    public ShowProposalDTO(Long showProposalId, String showProposalIdentifier, ShowRequestDTO requestDTO, int numberOfDrones, int duration,
                           double longitude, double latitude, LocalDate proposalDate, LocalTime startTime,
                           ProposalStatus status, List<FigureDTO> figureIds, Map<DroneModelDTO, Integer> modelQuantity, List<AssociatedFigureDTO> association, String templateName, String videoUrl,
                           double price, String reportId, String rejectReason,  String description, String costumerName, String proposalText) {
        this.showProposalId = showProposalId;
        this.showProposalIdentifier = showProposalIdentifier;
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
        this.description = description;
        this.costumerName = costumerName;
        this.proposalText = proposalText;
    }

    public String getLocation() {
        return String.format("(%f, %f)", longitude, latitude);
    }

    public String getSchedule() {
        return String.format("%s, %sh", proposalDate.toString(), startTime.toString());
    }
}