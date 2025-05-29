package domainDTO;


import domain.showProposal.ProposalStatus;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**

DTO for transporting data to create a ShowProposal.
*/
public class ShowProposalDTO {
public Long showProposalId;
public ShowRequestDTO requestDTO;
public int numberOfDrones;
public LocalDate proposalDate;
public LocalTime startTime;
public ProposalStatus status;
public List<FigureDTO> figureIds;
public List<DroneModelDTO> droneModelDTOS;
public String templateName;
public String videoUrl;
public double price;
public String reportId;

    public ShowProposalDTO(Long showProposalId, ShowRequestDTO requestDTO, int numberOfDrones, LocalDate proposalDate, LocalTime startTime, ProposalStatus status, List<FigureDTO> figureIds, List<DroneModelDTO> droneModelIds, String templateName, String videoUrl, double price, String reportId) {
        this.showProposalId = showProposalId;
        this.requestDTO = requestDTO;
        this.numberOfDrones = numberOfDrones;
        this.proposalDate = proposalDate;
        this.startTime = startTime;
        this.status = status;
        this.figureIds = figureIds;
        this.droneModelDTOS = droneModelIds;
        this.templateName = templateName;
        this.videoUrl = videoUrl;
        this.price = price;
        this.reportId = reportId;
    }
}