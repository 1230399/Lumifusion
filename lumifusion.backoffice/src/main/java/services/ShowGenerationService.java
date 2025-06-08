package services;

import domain.catalogue.Figure;
import domain.showProposal.ShowProposal;
import domain.valueObjects.DSLCode;
import domain.valueObjects.DSLVersion;
import domain.valueObjects.Duration;
import factory.DomainFactory;
import services.plugins.DSLValidatorFactory;
import services.plugins.figureDSL.FigureDSLAnalyzer;
import services.plugins.plugin.Plugin;
import services.plugins.plugin.PluginController;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Service responsible for generating drone show DSL code.
 * This service handles the compilation of individual figure descriptions
 * into a complete show description using the appropriate DSL version.
 */
public class ShowGenerationService {

    private final PluginController pluginController;

    /**
     * Constructs a new ShowGenerationService with the specified plugin controller.
     *
     * @param pluginController the controller for managing DSL plugins
     */
    public ShowGenerationService(PluginController pluginController) {
        this.pluginController = pluginController;
    }

    /**
     * Generates the high-level DSL description for a complete show from its constituent figures.
     * Validates the show proposal, compiles the figures, and calculates the total duration.
     *
     * @param showProposal the show proposal containing figures and version information
     * @return DSLCode object containing the generated show description
     * @throws IllegalArgumentException if the show proposal is null or contains no figures
     */
    public DSLCode generateShowDSL(ShowProposal showProposal) {
        if (showProposal == null || showProposal.getFigures() == null || showProposal.getFigures().isEmpty()) {
            throw new IllegalArgumentException("Show proposal must contain at least one figure");
        }

        List<Figure> figures = showProposal.getFigures();

        // Generate the show DSL code
        String showDSLCode = generateShowDSLCode(figures, showProposal.getVersionShow());

        return DomainFactory.createShowDSL(new DSLCode(showDSLCode));
    }

    /**
     * Generates the show DSL code by combining multiple figure descriptions.
     *
     * @param figures the list of figures to include in the show
     * @param version the DSL version to use for code generation
     * @return generated show DSL code as a string
     */
    private String generateShowDSLCode(List<Figure> figures, DSLVersion version) {
        try {
            StringBuilder showDSL = new StringBuilder();

            // DSL version declaration
            showDSL.append("DSL version ").append(version.getVersion()).append(";\n\n");

            // Generate Timeline block
            showDSL.append(generateTimelineBlock(figures));
            showDSL.append("\n\n");

            // Generate Fleet block
            showDSL.append(generateFleetBlock(figures));
            showDSL.append("\n\n");

            // Generate Figure blocks
            showDSL.append(generateFigureBlocks(figures));

            return showDSL.toString();

        } catch (Exception e) {
            throw new RuntimeException("Error generating show DSL code", e);
        }
    }

    /**
     * Generates the Timeline block with execute statements for each figure and extracted pauses.
     */
    private String generateTimelineBlock(List<Figure> figures) throws Exception {
        StringBuilder timeline = new StringBuilder();
        timeline.append("Timeline {\n");

        for (int i = 0; i < figures.size(); i++) {
            Figure figure = figures.get(i);
            String figureName = generateFigureName(figure, i);

            timeline.append("    execute ").append(figureName).append(";\n");

            // Extract pause from figure if exists
            List<String> pauses = extractPausesFromFigure(figure);
            if (!pauses.isEmpty()) {
                // Add the first pause found
                timeline.append("    pause(").append(pauses.get(0)).append(");\n");
            }
        }

        timeline.append("}");
        return timeline.toString();
    }

    /**
     * Generates the Fleet block with all drone types used across all figures.
     */
    private String generateFleetBlock(List<Figure> figures) throws Exception {
        Set<String> allDroneTypes = new LinkedHashSet<>();

        for (Figure figure : figures) {
            Plugin plugin = pluginController.getPluginByVersion(figure.getDslVersion());
            if (plugin == null) {
                throw new IllegalStateException("Plugin not found for version: " + figure.getDslVersion().getVersion());
            }

            FigureDSLAnalyzer analyzer = DSLValidatorFactory.createFigureDSLAnalyzer(plugin);
            List<String> figureDroneTypes = analyzer.extractElements(figure.getDslCode().getCode(), "drones");
            allDroneTypes.addAll(figureDroneTypes);
        }

        StringBuilder fleet = new StringBuilder();
        fleet.append("Fleet {\n");

        for (String droneType : allDroneTypes) {
            fleet.append("    DroneType ").append(droneType).append(";\n");
        }

        fleet.append("}");
        return fleet.toString();
    }

    /**
     * Generates all Figure blocks by extracting and combining all declarations and statements.
     */
    private String generateFigureBlocks(List<Figure> figures) throws Exception {
        StringBuilder figureBlocks = new StringBuilder();

        for (int i = 0; i < figures.size(); i++) {
            Figure figure = figures.get(i);
            String figureName = generateFigureName(figure, i);

            figureBlocks.append("Figure ").append(figureName).append(" {\n");

            // Extract and add all declarations
            addDeclarations(figureBlocks, figure);

            // Add a blank line between declarations and statements
            figureBlocks.append("\n");

            // Extract and add all statements
            addStatements(figureBlocks, figure);

            figureBlocks.append("}\n");

            if (i < figures.size() - 1) {
                figureBlocks.append("\n");
            }
        }

        return figureBlocks.toString();
    }

    /**
     * Adds all declarations (positions, velocities, distances, shapes) to the figure block.
     */
    private void addDeclarations(StringBuilder figureContent, Figure figure) {
        String figureDslCode = figure.getDslCode().getCode();

        // Parse declarations directly from DSL code
        addPositionDeclarations(figureContent, figureDslCode);
        addVelocityDeclarations(figureContent, figureDslCode);
        addDistanceDeclarations(figureContent, figureDslCode);
        addShapeDeclarations(figureContent, figureDslCode);
    }

    /**
     * Extracts and adds position declarations from DSL code.
     */
    private void addPositionDeclarations(StringBuilder figureContent, String figureDslCode) {
        Pattern positionPattern = Pattern.compile("Position\\s+(\\w+)\\s*=\\s*([^;]+);");
        Matcher matcher = positionPattern.matcher(figureDslCode);

        while (matcher.find()) {
            String positionName = matcher.group(1);
            String positionValue = matcher.group(2).trim();
            figureContent.append("    Position ").append(positionName).append(" = ").append(positionValue).append(";\n");
        }
    }

    /**
     * Extracts and adds velocity declarations from DSL code.
     */
    private void addVelocityDeclarations(StringBuilder figureContent, String figureDslCode) {
        Pattern velocityPattern = Pattern.compile("Velocity\\s+(\\w+)\\s*=\\s*([^;]+);");
        Matcher matcher = velocityPattern.matcher(figureDslCode);

        while (matcher.find()) {
            String velocityName = matcher.group(1);
            String velocityValue = matcher.group(2).trim();
            figureContent.append("    Velocity ").append(velocityName).append(" = ").append(velocityValue).append(";\n");
        }
    }

    /**
     * Extracts and adds distance declarations from DSL code.
     */
    private void addDistanceDeclarations(StringBuilder figureContent, String figureDslCode) {
        Pattern distancePattern = Pattern.compile("Distance\\s+(\\w+)\\s*=\\s*([^;]+);");
        Matcher matcher = distancePattern.matcher(figureDslCode);

        while (matcher.find()) {
            String distanceName = matcher.group(1);
            String distanceValue = matcher.group(2).trim();
            figureContent.append("    Distance ").append(distanceName).append(" = ").append(distanceValue).append(";\n");
        }
    }

    /**
     * Extracts shape declarations from the original DSL code.
     */
    private void addShapeDeclarations(StringBuilder figureContent, String figureDslCode) {
        String[] lines = figureDslCode.split("\n");

        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.startsWith("Line ") || trimmed.startsWith("Rectangle ") ||
                    trimmed.startsWith("Circle ") || trimmed.startsWith("Circumference ")) {
                figureContent.append("    ").append(trimmed).append("\n");
            }
        }
    }

    /**
     * Adds all statements to the figure block in the correct order.
     */
    private void addStatements(StringBuilder figureContent, Figure figure) throws Exception {
        String figureDslCode = figure.getDslCode().getCode();

        Plugin plugin = pluginController.getPluginByVersion(figure.getDslVersion());
        if (plugin == null) {
            throw new IllegalStateException("Plugin not found for version: " + figure.getDslVersion().getVersion());
        }

        FigureDSLAnalyzer analyzer = DSLValidatorFactory.createFigureDSLAnalyzer(plugin);

        // Extract blocks using the analyzer
        Map<String, String> blocks = analyzer.extractKeyValueElements(figureDslCode, "blocks");

        // Add before statements first
        addBlockStatements(figureContent, blocks, "before");

        // Add group statements
        addGroupStatements(figureContent, blocks);

        // Add main statements (those not in before/after/group blocks)
        addMainStatements(figureContent, figureDslCode, blocks);

        // Add after statements last
        addBlockStatements(figureContent, blocks, "after");
    }

    /**
     * Adds statements from a specific block type (before/after).
     */
    private void addBlockStatements(StringBuilder figureContent, Map<String, String> blocks, String blockType) {
        blocks.entrySet().stream()
                .filter(entry -> entry.getKey().startsWith(blockType + "_"))
                .forEach(entry -> {
                    String[] statements = entry.getValue().split(";");
                    for (String statement : statements) {
                        String trimmed = statement.trim();
                        if (!trimmed.isEmpty()) {
                            figureContent.append("    ").append(trimmed).append(";\n");
                        }
                    }
                    figureContent.append("\n");
                });
    }

    /**
     * Adds group statements with proper formatting.
     */
    private void addGroupStatements(StringBuilder figureContent, Map<String, String> blocks) {
        blocks.entrySet().stream()
                .filter(entry -> entry.getKey().startsWith("group_"))
                .forEach(entry -> {
                    figureContent.append("    group\n");
                    String[] statements = entry.getValue().split(";");
                    for (String statement : statements) {
                        String trimmed = statement.trim();
                        if (!trimmed.isEmpty()) {
                            figureContent.append("    ").append(trimmed).append(";\n");
                        }
                    }
                    figureContent.append("    endgroup\n\n");
                });
    }

    /**
     * Adds main statements that are not part of any block.
     */
    private void addMainStatements(StringBuilder figureContent, String figureDslCode, Map<String, String> blocks) {
        // Get all statements that are not part of blocks
        String[] lines = figureDslCode.split("\n");
        boolean inBlock = false;

        for (String line : lines) {
            String trimmed = line.trim();

            // Skip empty lines and declarations
            if (trimmed.isEmpty() || isDeclaration(trimmed)) {
                continue;
            }

            // Check if entering or exiting a block
            if (trimmed.equals("before") || trimmed.equals("after") || trimmed.equals("group")) {
                inBlock = true;
                continue;
            }
            if (trimmed.equals("endbefore") || trimmed.equals("endafter") || trimmed.equals("endgroup")) {
                inBlock = false;
                continue;
            }

            // Add statement if not in a block
            if (!inBlock && isStatement(trimmed)) {
                figureContent.append("    ").append(trimmed).append("\n");
            }
        }
    }

    /**
     * Checks if a line is a declaration.
     */
    private boolean isDeclaration(String line) {
        return line.startsWith("Position ") || line.startsWith("Velocity ") ||
               line.startsWith("Distance ") || line.startsWith("Line ") ||
               line.startsWith("Rectangle ") || line.startsWith("Circle ") ||
               line.startsWith("Circumference ");
    }

    /**
     * Checks if a line is a statement (method call or pause).
     */
    private boolean isStatement(String line) {
        return line.contains(".") || line.startsWith("pause(");
    }

    /**
     * Extracts pauses from a figure using the analyzer.
     */
    private List<String> extractPausesFromFigure(Figure figure) throws Exception {
        Plugin plugin = pluginController.getPluginByVersion(figure.getDslVersion());
        if (plugin == null) {
            return new ArrayList<>();
        }

        FigureDSLAnalyzer analyzer = DSLValidatorFactory.createFigureDSLAnalyzer(plugin);
        return analyzer.extractElements(figure.getDslCode().getCode(), "pauses");
    }

    /**
     * Generates a figure name based on the figure's catalog code or position.
     */
    private String generateFigureName(Figure figure, int index) {
        if (figure.getCatalogCode() != null && figure.getCatalogCode().getCcode() != null) {
            // Use catalog code as figure name, making it a valid identifier
            String catalogCode = figure.getCatalogCode().getCcode();
            return catalogCode.replaceAll("[^a-zA-Z0-9]", "");
        } else {
            // Fallback to Figure + index
            return "Figure" + (index + 1);
        }
    }
}