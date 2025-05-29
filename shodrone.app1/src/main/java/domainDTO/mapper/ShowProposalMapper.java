package domainDTO.mapper;

import domain.catalogue.Figure;
import domain.droneModel.DroneModel;
import domain.showProposal.ShowProposal;
import domainDTO.DroneModelDTO;
import domainDTO.FigureDTO;
import domainDTO.ShowProposalDTO;

import java.util.List;
import java.util.stream.Collectors;

public abstract class ShowProposalMapper {


    public static ShowProposalDTO toDTO(ShowProposal sr) {
        if (sr == null) {
            return null;
        }
        ShowProposalDTO dto;

        List<Figure> figures = sr.getFigures();
        List<FigureDTO> figureDTOs = figures.stream().map(FigureMapper::toDTO).toList();

        List<DroneModel> models = sr.getDroneModels();
        List<DroneModelDTO> modelDTOs = models.stream().map(DroneModelMapper::toDTO).toList();

        double price = sr.getPrice();


        String videoUrl;
        if (sr.getVideo() != null) {
            videoUrl = sr.getVideo().getUrl();
        } else {
            videoUrl = null;
        }

        String simulationReport;
        if (sr.getSimulationReport() != null) {
            simulationReport = sr.getSimulationReport().toString();
        } else {
            simulationReport = null;
        }


        return new ShowProposalDTO(sr.getId(), ShowRequestMapper.toDTO(sr.getShowRequest()), sr.getNumberOfDrones().hashCode(), sr.getSchedule().getDate(),
                sr.getSchedule().getTime(), sr.getProposalStatus(), figureDTOs, modelDTOs, sr.getTemplate().getName(),videoUrl ,price, simulationReport );

    }

    public static List<ShowProposalDTO> toDTOList(List<ShowProposal> srs) {
        return srs.stream().map(ShowProposalMapper::toDTO).collect(Collectors.toList());
    }


}
