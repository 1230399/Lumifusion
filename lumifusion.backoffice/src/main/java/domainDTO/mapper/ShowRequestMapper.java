package domainDTO.mapper;

import domain.costumer.VatNumber;
import domain.showRequest.Geolocation;
import domain.showRequest.ShowRequest;
import domainDTO.ShowRequestDTO;

import java.util.List;
import java.util.stream.Collectors;

public abstract class ShowRequestMapper {

    /**
     * Converts a ShowRequest entity into a ShowRequestDTO.
     *
     * @param sr the ShowRequest domain entity
     * @return a corresponding ShowRequestDTO
     */
    public static ShowRequestDTO toDTO(ShowRequest sr) {
        if (sr == null) {
            return null;
        }

        Integer drones = Integer.valueOf(sr.getNumberOfDrones().toString());

        int dur = (int) sr.getDuration().getMinutes();

        String sched = sr.getSchedule().toString();
        Geolocation loc = sr.getLocation();
        List<String> figDes = sr.getFigures() != null
                ? sr.getFigures().stream()
                .map(f -> f.getCatalogCode().toString() + ": " + f.getDescription()) // ou `.getDescription().getText()`
                .collect(Collectors.toList())
                : null;

        String desc = sr.getDescription().getText();
        String newFigDesc = sr.getNewFigureDescription() != null
                ? sr.getNewFigureDescription().getText()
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
                loc.getLongitude(),
                loc.getLongitude(),
                figDes,
                desc,
                sr.isHasNewFigure(),
                newFigDesc
        );
    }

    /**
     * Converts a list of ShowRequest entities into a list of ShowRequestDTOs.
     *
     * @param list the list of ShowRequest entities
     * @return list of ShowRequestDTOs
     */
    public static List<ShowRequestDTO> toDTOList(List<ShowRequest> list) {
        return list.stream()
                .map(ShowRequestMapper::toDTO)
                .collect(Collectors.toList());
    }
}