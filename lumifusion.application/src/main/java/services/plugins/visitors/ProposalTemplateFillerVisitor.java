package services.plugins.visitors;

import controller.AuthController;
import domain.showProposal.ShowProposal;
import domain.showProposal.DroneModelQuantity;
import domain.catalogue.Figure;
import services.plugins.core.PluginCompiler;
import utils.UnauthorizedException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.List;

public class ProposalTemplateFillerVisitor {

    private final PluginCompiler compiler;

    public ProposalTemplateFillerVisitor(PluginCompiler compiler) {
        this.compiler = compiler;
    }

    public String fillTemplate(String template, ShowProposal show) throws UnauthorizedException {
        String result = template;

        if (AuthController.getCurrentUser() == null) {
            throw new IllegalArgumentException("Current user is null");
        }

        // Substituições simples
        result = result.replace("[Company name]", show.getShowRequest().getCustomer().getName().getFullName());
        result = result.replace("[Address with postal code and country]",  show.getShowRequest().getCustomer().getAddress().getCity().getCity() + " " + show.getShowRequest().getCustomer().getAddress().getZipCode().getZip());
        result = result.replace("[VAT Number]", show.getShowRequest().getCustomer().getVatNumber().getVat());
        result = result.replace("[proposal number]", String.valueOf(show.getShowProposalIdentifier().getId()));
        result = result.replace("[date]", LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        result = result.replace("[link to show's simulation video]", show.getVideo() != null  ? show.getVideo().getVideoPath() : "N/A");
        result = result.replace("[valor do seguro]", show.getPrice().getPrice() + " €" );
        result = result.replace("[CRM Manager Name]", AuthController.getCurrentUser().getName().getFullName());
        result = result.replace("[show proposal number]", String.valueOf(show.getShowProposalIdentifier().getId()));
        result = result.replace("[GPS coordinates of the location]", String.format("%.6f, %.6f", show.getLocation().getLatitude() + 'º', show.getLocation().getLongitude())+ 'º');
        result = result.replace("[date of the event]", show.getSchedule().getDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        result = result.replace("[time]", String.valueOf(show.getSchedule().getTime().format(DateTimeFormatter.ofPattern("HH:mm"))));
        result = result.replace("[duration]", String.valueOf(show.getDuration().getMinutes()));

        // Substituir apenas as linhas de modelos de drone e figuras, mantendo o resto do template
        result = result.replace("[model] – [quantity]", buildDroneList(show.getDroneModelQuantities()).trim());
        result = result.replace("[position in show] – [figure name]", buildFigureList(show.getFigures()).trim());

        // Substituição genérica para campos não tratados
        Pattern pattern = Pattern.compile("\\[(.+?)\\]");
        Matcher matcher = pattern.matcher(result);
        while (matcher.find()) {
            result = result.replace(matcher.group(0), "");
        }

        return result;
    }

    private String buildDroneList(List<DroneModelQuantity> droneModelQuantities) {
        if (droneModelQuantities == null || droneModelQuantities.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (DroneModelQuantity dmq : droneModelQuantities) {
            sb.append(dmq.getDroneModel().getName().getName())
                    .append(" – ").append(dmq.getQuantity()).append("\n");
        }
        return sb.toString();
    }

    private String buildFigureList(List<Figure> figures) {
        if (figures == null || figures.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        int pos = 1;
        for (Figure f : figures) {
            sb.append(pos++)
              .append(" – ")
              .append(f.getCatalogCode() != null ? f.getCatalogCode().getCcode() : f.getDescription().getText())
              .append("\n");
        }
        return sb.toString();
    }
}
