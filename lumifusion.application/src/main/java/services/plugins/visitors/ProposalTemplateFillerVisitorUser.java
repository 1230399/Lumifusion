package services.plugins.visitors;

import controller.AuthController;
import domain.catalogue.Figure;
import domain.plugin.Plugin;
import domain.showProposal.DroneModelQuantity;
import domain.showProposal.ShowProposal;
import domain.valueObjects.G4File;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.RuleNode;
import org.antlr.v4.runtime.tree.TerminalNode;
import services.plugins.core.PluginCompiler;
import utils.UnauthorizedException;

import java.io.FileWriter;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * This class is responsible for filling proposal templates with data from a {@link ShowProposal} object.
 * It replaces placeholders in the template with actual values, such as company name, date, time, drone lists, etc.
 * The class supports additional custom fields and handles both single-value and list placeholders.
 */
public class ProposalTemplateFillerVisitorUser {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    /**
     * Fills the given template with data from the provided {@link ShowProposal}.
     * Placeholders in the template will be replaced with corresponding values.
     *
     * @param show the show proposal with data to fill the template
     * @return the filled template as a string
     */
    public static String fillTemplate(ShowProposal show) {
        try {
            return fillProposalTemplate(show);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Fills a Proposal template using the associated plugin and showProposal data.
     * Uses the generated Visitor class (no custom visitor code).
     *
     * @param show The ShowProposal domain object
     * @return The filled proposal content as String
     */
    public static String fillProposalTemplate(ShowProposal show) throws Exception {
        // 1. Get the plugin and grammar
        Plugin plugin = show.getTemplate().getPluginCode();
        G4File g4File = plugin.getG4File();
        String grammarName = g4File.getGrammarName();

        // 2. Compile plugin and get classes with a visitor
        PluginCompiler compiler = new PluginCompiler(createTempDirAndFiles(plugin), grammarName) {
            @Override
            public String getEntryPointMethodName() {
                return "proposta"; // Entry point as in grammar
            }
        };

        String templateContent = show.getTemplate().getContent();

        // 3. Create Lexer and Parser
        Object[] lexerAndParser = compiler.createLexerAndParser(templateContent);
        Lexer lexer = (Lexer) lexerAndParser[0];
        Parser parser = (Parser) lexerAndParser[1];

        // 4. Get the entry point method (proposta)
        Method entryPoint = parser.getClass().getMethod("proposta");
        ParserRuleContext tree = (ParserRuleContext) entryPoint.invoke(parser);

        // 5. Prepare data map for placeholders
        Map<String, String> dataMap = buildPlaceholderMap(show);

        // 6. Create the visitor dynamically
        // We'll use the generated BaseVisitor class and proxy/override visitTerminal to swap placeholders
        Class<?> baseVisitorClass = compiler.getVisitorClass();
        StringBuilder sb = new StringBuilder();

        Object visitor = java.lang.reflect.Proxy.newProxyInstance(
            baseVisitorClass.getClassLoader(),
            new Class<?>[]{baseVisitorClass},
            (proxy, method, args) -> {
                // We only care about visitTerminal for leaf nodes
                if (method.getName().equals("visitTerminal") && args.length == 1) {
                    TerminalNode node = (TerminalNode) args[0];
                    String text = node.getText();
                    // Check if it's a placeholder
                    Matcher m = Pattern.compile("\\[(.+?)\\]").matcher(text);
                    if (m.matches()) {
                        String rawKey = m.group(1);
                        String normalizedKey = rawKey.trim().toLowerCase();
                        String replacement = resolvePlaceholder(normalizedKey, show, dataMap);
                        if (replacement == null) replacement = text;
                        sb.append(replacement);
                    } else {
                        sb.append(text);
                    }
                    return null; // As visitor returns generic Object
                }
                // For other methods (non-terminals), traverse children
                if (method.getName().startsWith("visit") && args.length == 1 && args[0] instanceof RuleNode) {
                    RuleNode ruleNode = (RuleNode) args[0];
                    for (int i = 0; i < ruleNode.getChildCount(); i++) {
                        ruleNode.getChild(i).accept((org.antlr.v4.runtime.tree.ParseTreeVisitor<?>) proxy);
                    }
                    return null;
                }
                return null;
            }
        );

        // 7. Traverse the tree (visit)
        tree.accept((org.antlr.v4.runtime.tree.ParseTreeVisitor<?>) visitor);

        String filled = sb.toString();

        // Substitui a lista de drones se existir bloco do género "[model] – [quantity] units."
        Pattern linePattern = Pattern.compile("(?m)^.*\\[model\\].*\\[quantity\\].*?(units\\.|unidades\\.).*?$", Pattern.CASE_INSENSITIVE);
        Matcher matcher = linePattern.matcher(filled);
        if (matcher.find() && show.getDroneModelQuantities() != null) {
            String lineTemplate = matcher.group(0);
            StringBuilder lista = new StringBuilder();
            for (DroneModelQuantity dmq : show.getDroneModelQuantities()) {
                String linha = lineTemplate
                        .replace("[model]", dmq.getDroneModel() != null && dmq.getDroneModel().getName() != null ?
                                dmq.getDroneModel().getName().getName() : "")
                        .replace("[quantity]", String.valueOf(dmq.getQuantity()));
                lista.append(linha).append("\n");
            }
            filled = filled.replaceFirst(Pattern.quote(lineTemplate), lista.toString().trim());
        }

        // Substitui a lista de figuras se existir placeholder
        filled = filled.replace("[position in show] – [figure name]", buildFigureList(show.getFigures()));

        // Remove placeholders não preenchidos (opcional)
        filled = filled.replaceAll("\\[[^\\]]+\\]", "");

        return filled;
    }

    /**
     * Build a map of placeholder keys to values using the show proposal.
     * This must match the placeholders (case, spaces) used in the template.
     */
    private static Map<String, String> buildPlaceholderMap(ShowProposal show) throws UnauthorizedException {
        Map<String, String> map = new HashMap<>();
        // Company name
        map.put("company name", show.getShowRequest().getCustomer().getName() != null ? show.getShowRequest().getCustomer().getName().getFullName() : "");
        // Date (current date in dd/MM/yyyy)
        map.put("date", LocalDate.now().format(DATE_FORMAT));
        // CRM manager name
        map.put("crm manager name", AuthController.getCurrentUser() != null && AuthController.getCurrentUser().getName() != null ? AuthController.getCurrentUser().getName().getFullName() : "");
        map.put("crm name", AuthController.getCurrentUser() != null && AuthController.getCurrentUser().getName() != null ? AuthController.getCurrentUser().getName().getFullName() : "");

        // Customer representative name
        map.put("customer representative name", show.getShowRequest().getCustomer().getName() != null ? show.getShowRequest().getCustomer().getName().getFullName() : "");
        map.put("customer rep name", show.getShowRequest().getCustomer().getName() != null ? show.getShowRequest().getCustomer().getName().getFullName() : "");

        // Address/Postal Code/Country
        if (show.getShowRequest().getCustomer().getAddress() != null) {
            var addr = show.getShowRequest().getCustomer().getAddress();
            String zip = addr.getZipCode() != null ? addr.getZipCode().getZip() : "";
            String country = addr.getCountry() != null ? addr.getCountry().toString() : "";
            map.put("address postal", (country + " " + zip).trim());
            map.put("postal address", (country + " " + zip).trim());
            map.put("address", (country + " " + zip).trim());
            map.put("postal", zip);
            map.put("country", country);
        }

        // VAT
        if (show.getShowRequest().getCustomer().getVatNumber() != null) {
            map.put("vat", show.getShowRequest().getCustomer().getVatNumber().getVat());
            map.put("vat number", show.getShowRequest().getCustomer().getVatNumber().getVat());
        }

        // Proposal number/reference
        if (show.getShowProposalIdentifier() != null) {
            map.put("proposal number", String.valueOf(show.getShowProposalIdentifier().getId()));
            map.put("reference", String.valueOf(show.getShowProposalIdentifier().getId()));
            map.put("reference code", String.valueOf(show.getShowProposalIdentifier().getId()));
        }

        // Show date/time
        if (show.getSchedule() != null) {
            if (show.getSchedule().getDate() != null) {
                map.put("data", show.getSchedule().getDate().format(DATE_FORMAT));
                map.put("show date", show.getSchedule().getDate().format(DATE_FORMAT));
            }
            if (show.getSchedule().getTime() != null) {
                map.put("hora", show.getSchedule().getTime().format(TIME_FORMAT));
                map.put("show time", show.getSchedule().getTime().format(TIME_FORMAT));
                map.put("time", show.getSchedule().getTime().format(TIME_FORMAT));
            }
        }

        // Duration
        if (show.getDuration() != null) {
            map.put("duration", String.valueOf(show.getDuration().getMinutes()));
            map.put("duração", String.valueOf(show.getDuration().getMinutes()));
        }

        // Video link
        if (show.getVideo() != null && show.getVideo().getVideoPath() != null) {
            map.put("link video", show.getVideo().getVideoPath());
            map.put("video link", show.getVideo().getVideoPath());
            map.put("link", show.getVideo().getVideoPath());
        } else {
            map.put("link video", "N/A");
            map.put("video link", "N/A");
            map.put("link", "N/A");
        }

        // Insurance/price
        if (show.getPrice() != null) {
            map.put("insurance", show.getPrice().getPrice() + " €");
            map.put("seguro", show.getPrice().getPrice() + " €");
            map.put("valor do seguro", show.getPrice().getPrice() + " €");
            map.put("insurance amount", show.getPrice().getPrice() + " €");
            map.put("amount", show.getPrice().getPrice() + " €");
        }

        // GPS/location
        if (show.getLocation() != null) {
            map.put("gps", show.getLocation().toString());
            map.put("location", show.getLocation().toString());
        }

        // Lista de drones (string pronta para substituir o bloco "[model] – [quantity] units.")
        if (show.getDroneModelQuantities() != null && !show.getDroneModelQuantities().isEmpty()) {
            StringBuilder droneList = new StringBuilder();
            for (DroneModelQuantity dmq : show.getDroneModelQuantities()) {
                String model = dmq.getDroneModel() != null && dmq.getDroneModel().getName() != null ?
                        dmq.getDroneModel().getName().getName() : "";
                String quantity = String.valueOf(dmq.getQuantity());
                droneList.append(model).append(" – ").append(quantity).append(" units.").append("\n");
            }
            map.put("drone list", droneList.toString().trim());
        }

        // Lista de figuras (string pronta para substituir o bloco "[position in show] – [figure name]")
        if (show.getFigures() != null && !show.getFigures().isEmpty()) {
            map.put("figure list", buildFigureList(show.getFigures()));
        }

        return map;
    }

    /**
     * Resolve a placeholder key to its corresponding value from the show proposal or extra fields.
     * If not found, returns null (so the placeholder is kept in the template).
     */
    private static String resolvePlaceholder(String key, ShowProposal show, Map<String, String> dataMap) {
        if (dataMap.containsKey(key)) return dataMap.get(key);

        // Fallbacks as in ProposalTemplateFillerVisitor
        try {
            switch (key) {
                case "company name":
                    return show.getShowRequest().getCustomer().getName() != null ? show.getShowRequest().getCustomer().getName().getFullName() : "";
                case "date":
                    return LocalDate.now().format(DATE_FORMAT);
                case "crm manager name":
                case "crm name":
                    return AuthController.getCurrentUser() != null && AuthController.getCurrentUser().getName() != null
                            ? AuthController.getCurrentUser().getName().getFullName()
                            : "";
            }

            if (key.contains("customer representative name") || key.equals("customer rep name")) {
                return show.getShowRequest().getCustomer().getName() != null ? show.getShowRequest().getCustomer().getName().getFullName() : "";
            }
            if (key.contains("address") && key.contains("postal")) {
                var addr = show.getShowRequest().getCustomer().getAddress();
                String zip = addr.getZipCode() != null ? addr.getZipCode().getZip() : "";
                String country = addr.getCountry() != null ? addr.getCountry().toString() : "";
                return (country + " " + zip).trim();
            }
            if (key.contains("vat")) {
                return show.getShowRequest().getCustomer().getVatNumber() != null ?
                        show.getShowRequest().getCustomer().getVatNumber().getVat() : "";
            }
            if (key.contains("proposal number") || key.contains("reference")) {
                return show.getShowProposalIdentifier() != null ?
                        String.valueOf(show.getShowProposalIdentifier().getId()) : "";
            }
            if (key.equals("data") || key.contains("date")) {
                return show.getSchedule() != null && show.getSchedule().getDate() != null ?
                        show.getSchedule().getDate().format(DATE_FORMAT) : "";
            }
            if (key.equals("hora") || key.contains("time")) {
                return show.getSchedule() != null && show.getSchedule().getTime() != null ?
                        show.getSchedule().getTime().format(TIME_FORMAT) : "";
            }
            if (key.contains("duration") || key.contains("duração")) {
                return show.getDuration() != null ? String.valueOf(show.getDuration().getMinutes()) : "";
            }
            if (key.contains("link") && key.contains("video")) {
                var video = show.getVideo();
                return (video != null && video.getVideoPath() != null) ? video.getVideoPath() : "N/A";
            }
            if (key.contains("insurance") || key.contains("seguro") || key.contains("valor do seguro")) {
                return show.getPrice() != null ? show.getPrice().getPrice() + " €" : "";
            }
            if (key.contains("gps")) {
                return show.getLocation() != null ? show.getLocation().toString() : "";
            }
        } catch (Exception e) {
            // fallback
            return "";
        }
        return null;
    }

    /**
     * Builds a string representation of the figures list.
     *
     * @param figures the list of figures
     * @return the formatted list as a string
     */
    private static String buildFigureList(List<Figure> figures) {
        if (figures == null || figures.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        int pos = 1;
        for (Figure f : figures) {
            sb.append(pos++)
                    .append(" – ")
                    .append(f.getCatalogCode() != null ? f.getCatalogCode().getCcode() : (f.getDescription() != null ? f.getDescription().getText() : ""))
                    .append("\n");
        }
        return sb.toString();
    }

    /**
     * Creates temporary directory and grammar files required for ANTLR compilation.
     */
    private static String createTempDirAndFiles(Plugin plugin) {
        try {
            Path testDir = Paths.get("testPluginGrammarFiles");
            if (!Files.exists(testDir)) {
                Files.createDirectories(testDir);
            }

            String grammarContent = plugin.getG4File().getCode();

            String fileName = plugin.getG4File().getGrammarName() + ".g4";
            Path g4Path = testDir.resolve(fileName);

            try (FileWriter writer = new FileWriter(g4Path.toFile())) {
                writer.write(grammarContent);
            }

            return g4Path.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}