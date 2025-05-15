package domainDTO.mapper;

import domain.showRequest.ShowRequest;
import domain.costumer.VatNumber;
import domainDTO.ShowRequestDTO;

import java.util.List;
import java.util.stream.Collectors;

public abstract class ShowRequestMapper {

    /**
     * Converte uma ShowRequest em ShowRequestDTO.
     */
    public static ShowRequestDTO toDTO(ShowRequest sr) {
        if (sr == null) {
            return null;
        }

        Integer drones = Integer.valueOf(sr.getNumberOfDrones().toString());

        double dur = sr.getDuration().getMinutes();

        String sched = sr.getSchedule().toString();
        String loc = sr.getLocation().toString();

        String desc = sr.getDescription().getText();
        String newFigDesc = sr.getNewFigureDescription() != null
                ? sr.getNewFigureDescription().getText()
                : null;

        Integer exclDur = sr.getExclusivityDuration() != null
                ? sr.getExclusivityDuration().getMonths()
                : null;

        VatNumber vat = sr.getCustomer().getVatNumber();
        String vatStr = vat != null ? vat.getVat() : null;

        return new ShowRequestDTO(
                sr.getId(),
                sr.getShowRequestIdentifier() != null ? sr.getShowRequestIdentifier().toString() : null,
                vatStr,
                drones,
                dur,
                sched.toString(),
                loc.toString(),
                desc,
                sr.getStatus().toString(),
                sr.isHasNewFigure(),
                sr.getFigureExclusive(),
                exclDur,
                newFigDesc
        );
    }

    /**
     * Converte uma lista de ShowRequest em lista de DTOs.
     */
    public static List<ShowRequestDTO> toDTOList(List<ShowRequest> list) {
        return list.stream()
                .map(ShowRequestMapper::toDTO)
                .collect(Collectors.toList());
    }
}