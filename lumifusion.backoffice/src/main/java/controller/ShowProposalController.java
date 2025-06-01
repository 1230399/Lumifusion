package controller;

import domain.catalogue.Figure;
import domain.proposalTemplate.Document;
import domain.showProposal.ShowProposal;
import domain.showRequest.ShowRequest;
import domainDTO.DocumentDTO;
import domainDTO.ShowProposalDTO;
import domainDTO.mapper.ShowProposalMapper;
import domainDTO.mapper.ShowProposalTemplateMapper;
import factory.DomainFactory;
import repository.DroneModelRepository;
import repository.FigureRepository;
import repository.ShowProposalRepository;
import repository.ShowRequestRepository;
import services.auditLog.ActionHistoryService;
import utils.NotificationService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class ShowProposalController {
    public ShowProposalRepository showProposalRepository;
    public ShowRequestRepository showRequestRepository;
    public FigureRepository figureRepository;
    public DroneModelRepository droneModelRepository;
    public ShowProposalTemplateController showProposalTemplateController;
    private final ActionHistoryService actionHistoryService;

    public ShowProposalController() {
        showProposalRepository = new ShowProposalRepository();
        showRequestRepository = new ShowRequestRepository();
        figureRepository = new FigureRepository();
        droneModelRepository = new DroneModelRepository();
        showProposalTemplateController = new ShowProposalTemplateController();
        actionHistoryService = new ActionHistoryService();
    }

    public List<ShowProposalDTO> getAllProposals() {
        return ShowProposalMapper.toDTOList(showProposalRepository.findAll());

    }

    public boolean createShowProposal(Long showRequestId,
                                      DocumentDTO templatedto, int numberDrones, LocalDate date, LocalTime time, int duration, double price, double latitude, double longitude) {

        ShowRequest showRequest = showRequestRepository.findById(showRequestId);
        Document template = showProposalTemplateController.findById(templatedto.id);
        List<Figure> figures = showRequest.getFigures();

        if (showRequest == null || template == null) {
            return false;
        }

        ShowProposal proposal = DomainFactory.createShowProposal(showRequest,
                numberDrones, date, time, template, duration, price, latitude,
                longitude, figures);

        if (proposal == null) {
            return false;
        }

        showProposalRepository.save(proposal);
        actionHistoryService.logAction("CREATE", "SHOW PROPOSAL", "Show Proposal (associated to " + proposal.getShowRequest().getShowRequestIdentifier() + ") created.");
        return true;
    }


    public void updateVideoUrl(String url, Long showProposalId) {
        try {
            ShowProposal proposal = showProposalRepository.findById(showProposalId);
            proposal.updateVideoUrl(url);
            showProposalRepository.save(proposal);
            actionHistoryService.logAction("UPDATE", "SHOW PROPOSAL", "Show Proposal video (associated to " + proposal.getShowRequest().getShowRequestIdentifier() + ") updated.");
        } catch (Exception e) {
            NotificationService.error("Error updating video URL: " + e.getMessage());
        }
    }

    public List<DocumentDTO> getDocumentDTOs() {
        return ShowProposalTemplateMapper.toDTOList(showProposalTemplateController.getAllTemplates());
    }

    public List<ShowProposalDTO> getClientShowsAccepted(Long cID) {
        return ShowProposalMapper.toDTOList(showProposalRepository.findByCustomerIdInProduction(cID));
    }

    public List<ShowProposalDTO> getClientShowsWaitingForAnswer(Long cID) {
        return ShowProposalMapper.toDTOList(showProposalRepository.findByCustomerIdAndWaitingForAnswer(cID));
    }
}
