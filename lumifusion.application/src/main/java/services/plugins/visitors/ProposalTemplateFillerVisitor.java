package services.plugins.visitors;

import controller.AuthController;
import domain.catalogue.Figure;
import domain.showProposal.DroneModelQuantity;
import domain.showProposal.ShowProposal;
import services.plugins.core.PluginCompiler;
import utils.UnauthorizedException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * This class is responsible for filling proposal templates with data from a {@link ShowProposal} object.
 * It replaces placeholders in the template with actual values, such as company name, date, time, drone lists, etc.
 * The class supports additional custom fields and handles both single-value and list placeholders.
 * <p>
 * Usage example:
 * <pre>
 *     ProposalTemplateFillerVisitor visitor = new ProposalTemplateFillerVisitor(compiler);
 *     String filled = visitor.fillTemplate(template, showProposal);
 * </pre>
 */
public class ProposalTemplateFillerVisitor {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    private final PluginCompiler compiler;

    /**
     * Constructs a ProposalTemplateFillerVisitor with the given plugin compiler.
     *
     * @param compiler the plugin compiler to use
     */
    public ProposalTemplateFillerVisitor(PluginCompiler compiler) {
        this.compiler = compiler;
    }

    /**
     * Fills the given template with data from the provided {@link ShowProposal}.
     * Placeholders in the template will be replaced with corresponding values.
     *
     * @param template the template string containing placeholders
     * @param show     the show proposal with data to fill the template
     * @return the filled template as a string
     * @throws UnauthorizedException if the user is not authorized
     */
    public String fillTemplate(String template, ShowProposal show) throws UnauthorizedException {
        return fillTemplate(template, show, Collections.emptyMap());
    }

    /**
     * Fills the given template with data from the provided {@link ShowProposal} and extra fields.
     * Placeholders in the template will be replaced with corresponding values.
     *
     * @param template    the template string containing placeholders
     * @param show        the show proposal with data to fill the template
     * @param extraFields a map of additional fields to use for placeholder replacement
     * @return the filled template as a string
     * @throws UnauthorizedException if the user is not authorized
     */
    public String fillTemplate(String template, ShowProposal show, Map<String, String> extraFields) throws UnauthorizedException {
        if (AuthController.getCurrentUser() == null) {
            throw new IllegalArgumentException("Current user is null");
        }

        Map<String, String> extraNorm = new HashMap<>();
        if (extraFields != null) {
            extraFields.forEach((k, v) -> {
                if (k != null) extraNorm.put(k.trim().toLowerCase(), v);
            });
        }

        Pattern pattern = Pattern.compile("\\[(.+?)\\]");
        Matcher matcher = pattern.matcher(template);
        StringBuffer sb = new StringBuffer();

        while (matcher.find()) {
            String rawKey = matcher.group(1);
            String normalizedKey = rawKey.trim().toLowerCase();

            String replacement = null;
            if (!isListPlaceholder(normalizedKey)) {
                replacement = resolvePlaceholder(normalizedKey, show, extraNorm);
            }
            if (replacement == null) {
                replacement = matcher.group(0);
            }
            matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(sb);
        String result = sb.toString();

        result = replaceDroneListBlock(result, show.getDroneModelQuantities());
        result = replaceListPlaceholder(result, "[position in show] – [figure name]", buildFigureList(show.getFigures()));

        matcher = pattern.matcher(result);
        sb = new StringBuffer();
        while (matcher.find()) {
            matcher.appendReplacement(sb, "");
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    /**
     * Checks if the given key corresponds to a list placeholder.
     *
     * @param key the normalized placeholder key
     * @return true if it is a list placeholder, false otherwise
     */
    private boolean isListPlaceholder(String key) {
        return key.equals("model") || key.equals("quantity") || key.equals("position in show") || key.equals("figure name");
    }

    /**
     * Resolves a placeholder key to its corresponding value from the show proposal or extra fields.
     *
     * @param key       the normalized placeholder key
     * @param show      the show proposal
     * @param extraNorm the map of extra fields
     * @return the value to replace the placeholder, or null if not found
     */
    private String resolvePlaceholder(String key, ShowProposal show, Map<String, String> extraNorm) {
        if (extraNorm.containsKey(key)) return extraNorm.get(key);

        try {
            switch (key) {
                case "company name":
                    return safe(show.getShowRequest().getCustomer().getName().getFullName());
                case "date":
                    return LocalDate.now().format(DATE_FORMAT);
                case "crm manager name":
                case "crm name":
                    return safe(AuthController.getCurrentUser().getName().getFullName());
            }

            if (key.contains("customer representative name") || key.equals("customer rep name")) {
                return safe(show.getShowRequest().getCustomer().getName().getFullName());
            }
            if (key.contains("address") && key.contains("postal")) {
                var addr = show.getShowRequest().getCustomer().getAddress();
                String zip = safe(addr.getZipCode().getZip());
                String country = safe(addr.getCountry().toString());
                return (country + " " + zip).trim();
            }
            if (key.contains("vat")) {
                return safe(show.getShowRequest().getCustomer().getVatNumber().getVat());
            }
            if (key.contains("proposal number") || key.contains("reference")) {
                return String.valueOf(show.getShowProposalIdentifier().getId());
            }
            if (key.equals("data") || key.contains("date")) {
                return show.getSchedule().getDate().format(DATE_FORMAT);
            }
            if (key.equals("hora") || key.contains("time")) {
                return show.getSchedule().getTime().format(TIME_FORMAT);
            }
            if (key.contains("duration") || key.contains("duração")) {
                return String.valueOf(show.getDuration().getMinutes());
            }
            if (key.contains("link") && key.contains("video")) {
                var video = show.getVideo();
                return (video != null && video.getVideoPath() != null) ? video.getVideoPath() : "N/A";
            }
            if (key.contains("insurance") || key.contains("seguro") || key.contains("valor do seguro")) {
                return show.getPrice().getPrice() + " €";
            }
            if (key.contains("gps")) {
                return safe(show.getLocation().toString());
            }
        } catch (Exception e) {
            return "";
        }
        return null;
    }

    /**
     * Replaces a list placeholder in the text with the provided list string.
     *
     * @param text        the template text
     * @param placeholder the placeholder to replace
     * @param list        the list string to insert
     * @return the text with the placeholder replaced
     */
    private String replaceListPlaceholder(String text, String placeholder, String list) {
        list = list.trim();
        return text.replace(placeholder, list.isEmpty() ? "" : list);
    }


    private String replaceDroneListBlock(String template, List<DroneModelQuantity> droneModelQuantities) {
        // Detecta a linha de repetição (ex: "[model] – [quantity] units.", "[model] – [quantity] unidades.")
        Pattern linePattern = Pattern.compile("(?m)^.*\\[model\\].*\\[quantity\\].*?(units\\.|unidades\\.).*?$", Pattern.CASE_INSENSITIVE);
        Matcher matcher = linePattern.matcher(template);

        if (!matcher.find()) return template; // Não encontrou o bloco, retorna igual

        String lineTemplate = matcher.group(0); // ex: "[model] – [quantity] units."
        StringBuilder lista = new StringBuilder();

        for (DroneModelQuantity dmq : droneModelQuantities) {
            String linha = lineTemplate
                    .replace("[model]", safe(dmq.getDroneModel().getName().getName()))
                    .replace("[quantity]", String.valueOf(dmq.getQuantity()));
            lista.append(linha).append("\n");
        }

        // Substitui a PRIMEIRA ocorrência do bloco original pela lista gerada
        return template.replaceFirst(Pattern.quote(lineTemplate), lista.toString().trim());
    }

    /**
     * Builds a string representation of the figures list.
     *
     * @param figures the list of figures
     * @return the formatted list as a string
     */
    private String buildFigureList(List<Figure> figures) {
        if (figures == null || figures.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        int pos = 1;
        for (Figure f : figures) {
            sb.append(pos++)
                    .append(" – ")
                    .append(f.getCatalogCode() != null ? safe(f.getCatalogCode().getCcode()) : safe(f.getDescription().getText()))
                    .append("\n");
        }
        return sb.toString();
    }

    /**
     * Returns a non-null string value.
     *
     * @param value the input string
     * @return the input string if not null, otherwise an empty string
     */
    private String safe(String value) {
        return value != null ? value : "";
    }
}
