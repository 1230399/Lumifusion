package domainDTO.mapper;

import domain.catalogue.Figure;
import domain.droneModel.DroneModel;
import domain.showProposal.ShowProposal;
import domainDTO.DroneModelDTO;
import domainDTO.FigureDTO;
import domainDTO.ShowProposalDTO;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public abstract class ShowProposalMapper {


    public static ShowProposalDTO toDTO(ShowProposal sr) {
        if (sr == null) {
            return null;
        }
        List<Figure> figures = sr.getFigures();
        List<FigureDTO> figureDTOs = figures.stream().map(FigureMapper::toDTO).toList();

        Map<DroneModel, Integer> droneModelMap = sr.getDroneModelQuantityMap();
        Map<DroneModelDTO, Integer> a = new HashMap<>();

        for (Map.Entry<DroneModel, Integer> entry : droneModelMap.entrySet()) {
            a.put(DroneModelMapper.toDTO(entry.getKey()), entry.getValue());
        }

        Map<DroneModel, List<String>> association = sr.getTypeModelMap();
        Map<DroneModelDTO, List<String>> b = new HashMap<>();

        for (Map.Entry<DroneModel, List<String>> entry : association.entrySet()) {
            b.put(DroneModelMapper.toDTO(entry.getKey()), entry.getValue());
        }

        double price = sr.getPrice();

        String videoUrl;
        if (sr.getVideo() != null) {
            videoUrl = sr.getVideo().getVideoPath();
        } else {
            videoUrl = null;
        }

        String simulationReport;
        if (sr.getSimulationReport() != null) {
            simulationReport = sr.getSimulationReport().toString();
        } else {
            simulationReport = null;
        }

        LocalDate date = sr.getSchedule().getDate();
        LocalTime time = sr.getSchedule().getTime();


        return new ShowProposalDTO(
                sr.getId(),
                ShowRequestMapper.toDTO(sr.getShowRequest()),
                sr.getNumberOfDrones().numberCount(),
                sr.getDuration().getSeconds(),
                sr.getLocation().getLongitude(),
                sr.getLocation().getLatitude(),
                date,
                time,
                sr.getProposalStatus(),
                figureDTOs,
                a,
                b,
                sr.getTemplate().getName(),
                videoUrl,
                price,
                simulationReport,
                sr.getRejectionReason()
        );

    }

    public static List<ShowProposalDTO> toDTOList(List<ShowProposal> srs) {
        return srs.stream().map(ShowProposalMapper::toDTO).collect(Collectors.toList());
    }
}

