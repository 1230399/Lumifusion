package controller;

import domain.catalogue.Figure;
import domain.plugin.Plugin;
import domain.showProposal.ShowProposal;
import factory.PluginFactory;
import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import repository.ShowProposalRepository;
import services.plugins.visitors.FigureAnalysisListener;
import services.plugins.core.PluginCompiler;
import services.plugins.strategy.ExecutionStrategy;

import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Enhanced ShowGenerateController using ANTLR Listeners for robust DSL generation
 */
public class ShowGenerateController {
    private final ShowProposalRepository showProposalRepository;

    public ShowGenerateController() {
        this.showProposalRepository = new ShowProposalRepository();
    }

    /**
     * Generate show high-level description using ANTLR listeners for analysis
     */
    public String generateShowDescription(Long showProposalId) {
        ShowProposal showProposal = showProposalRepository.findById(showProposalId);
        if (showProposal == null) {
            throw new IllegalArgumentException("Show proposal not found with ID: " + showProposalId);
        }

        if (showProposal.getFigures() == null || showProposal.getFigures().isEmpty()) {
            throw new IllegalStateException("Cannot generate show DSL: no figures defined in show proposal");
        }

        try {
            // Create a temporary compiler for the plugin grammar
            String grammarFilePath = createTempGrammarFile(showProposal.getPlugin());
            PluginCompiler compiler = new PluginCompiler(grammarFilePath, showProposal.getPlugin().getG4File().getGrammarName()) {
                @Override
                public String getEntryPointMethodName() {
                    return "figureContent"; // Entry point for figure fragments
                }
            };

            // Analyze all figures
            List<EnhancedFigureAnalysis> figureAnalyses = new ArrayList<>();
            for (int i = 0; i < showProposal.getFigures().size(); i++) {
                Figure figure = showProposal.getFigures().get(i);
                EnhancedFigureAnalysis analysis = analyzeFigureWithListener(figure, i, compiler);
                figureAnalyses.add(analysis);
            }

            // Generate complete DSL
            String code = generateCompleteDSL(showProposal, figureAnalyses);

            PluginFactory pluginFactory = new PluginFactory();
            ExecutionStrategy strategy = pluginFactory.getStrategy(showProposal.getPlugin());

            if (strategy.validate(showProposal.getPlugin(), code)) {
                return code;
            } else {
                throw new RuntimeException("Plugin validation failed");
            }

        } catch (Exception e) {
            throw new RuntimeException("Error generating show DSL: " + e.getMessage(), e);
        }
    }

    /**
     * Analyze a figure using ANTLR listener
     */
    private EnhancedFigureAnalysis analyzeFigureWithListener(Figure figure, int index, PluginCompiler compiler) {
        try {
            // Get figure DSL content
            String figureContent = figure.getDslCode().getCode();

            // Create lexer and parser using PluginCompiler
            Object[] lexerParser = compiler.createLexerAndParser(figureContent);
            Parser parser = (Parser) lexerParser[1];

            parser.removeErrorListeners(); // Remove o error listener padrão
            parser.addErrorListener(new org.antlr.v4.runtime.BaseErrorListener() {
                @Override
                public void syntaxError(org.antlr.v4.runtime.Recognizer<?, ?> recognizer,
                                        Object offendingSymbol,
                                        int line, int charPositionInLine,
                                        String msg, org.antlr.v4.runtime.RecognitionException e) {
                }
            });

            // Invoke the parser's figureContent method using reflection
            Method figureContentMethod = compiler.getParserClass().getMethod("figureContent");
            ParseTree tree = (ParseTree) figureContentMethod.invoke(parser);

            // Create and use the listener
            FigureAnalysisListener listener = new FigureAnalysisListener();
            ParseTreeWalker walker = new ParseTreeWalker();
            walker.walk(listener, tree);

            // Get analysis result
            FigureAnalysisListener.FigureAnalysisResult result = listener.getResult();

            // Create enhanced analysis
            EnhancedFigureAnalysis analysis = new EnhancedFigureAnalysis();
            analysis.figureName = figure.getCatalogCode() != null ? figure.getCatalogCode().getCcode() : "Figure" + (index + 1);
            analysis.result = result;
            analysis.originalContent = figureContent;

            return analysis;

        } catch (Exception e) {
            // Fallback to basic analysis if parsing fails
            return createFallbackAnalysis(figure, index);
        }
    }

    /**
     * Generate complete DSL with Timeline, Fleet, and Figure blocks
     */
    private String generateCompleteDSL(ShowProposal showProposal, List<EnhancedFigureAnalysis> analyses) {
        StringBuilder dsl = new StringBuilder();

        // Generate Timeline block
        dsl.append(generateTimelineBlock(analyses)).append("\n\n");

        // Generate Fleet block
        dsl.append(generateFleetBlock(analyses)).append("\n\n");

        // Generate Figure blocks
        for (EnhancedFigureAnalysis analysis : analyses) {
            dsl.append(generateFigureBlock(analysis)).append("\n\n");
        }

        return dsl.toString().trim();
    }

    /**
     * Generate Timeline block
     */
    private String generateTimelineBlock(List<EnhancedFigureAnalysis> analyses) {
        StringBuilder timeline = new StringBuilder();
        timeline.append("Timeline {\n");

        for (int i = 0; i < analyses.size(); i++) {
            EnhancedFigureAnalysis analysis = analyses.get(i);
            timeline.append("    execute ").append(analysis.figureName).append(";\n");

            // Add pause between figures (except after the last one)
            if (i < analyses.size() - 1) {
                String pauseValue = analysis.result.pauseStatement != null ?
                        extractPauseValue(analysis.result.pauseStatement) : "15";
                timeline.append("    pause(").append(pauseValue).append(");\n");
            }
        }

        timeline.append("}");
        return timeline.toString();
    }

    /**
     * Generate Fleet block with all drone types
     */
    private String generateFleetBlock(List<EnhancedFigureAnalysis> analyses) {
        Set<String> allDroneTypes = new LinkedHashSet<>();

        // Collect all drone types from all figures
        for (EnhancedFigureAnalysis analysis : analyses) {
            allDroneTypes.addAll(analysis.result.droneTypes);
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
     * Generate individual Figure block
     */
    private String generateFigureBlock(EnhancedFigureAnalysis analysis) {
        StringBuilder figure = new StringBuilder();
        figure.append("Figure ").append(analysis.figureName).append(" {\n");

        // Add declarations
        addDeclarations(figure, analysis.result);

        // Add shape declarations
        addShapeDeclarations(figure, analysis.result);

        // Add before statements
        addStatements(figure, analysis.result.beforeStatements, 1);

        // Add main statements
        addStatements(figure, analysis.result.mainStatements, 1);

        // Add after statements
        addStatements(figure, analysis.result.afterStatements, 1);

        figure.append("}");
        return figure.toString();
    }

    /**
     * Add variable declarations to figure
     */
    private void addDeclarations(StringBuilder figure, FigureAnalysisListener.FigureAnalysisResult result) {
        // Add positions
        for (Map.Entry<String, String> entry : result.positions.entrySet()) {
            figure.append("    Position ").append(entry.getKey())
                    .append(" = ").append(entry.getValue()).append(";\n");
        }
        figure.append("\n");

        // Add velocities
        for (Map.Entry<String, String> entry : result.velocities.entrySet()) {
            figure.append("    Velocity ").append(entry.getKey())
                    .append(" = ").append(entry.getValue()).append(";\n");
        }
        figure.append("\n");


        // Add distances
        for (Map.Entry<String, String> entry : result.distances.entrySet()) {
            figure.append("    Distance ").append(entry.getKey())
                    .append(" = ").append(entry.getValue()).append(";\n");
        }


        // Add blank line if there were declarations
        if (!result.positions.isEmpty() || !result.velocities.isEmpty() || !result.distances.isEmpty()) {
            figure.append("\n");
        }

    }

    /**
     * Add shape declarations to figure
     */
    private void addShapeDeclarations(StringBuilder figure, FigureAnalysisListener.FigureAnalysisResult result) {
        for (String shape : result.shapes) {
            figure.append("    ").append(shape).append("\n");
        }
        figure.append("\n");

        if (!result.shapes.isEmpty()) {
            figure.append("\n");
        }
    }

    /**
     * Add statements to figure with proper indentation
     */
    private void addStatements(StringBuilder figure, List<String> statements, int indentLevel) {
        String indent = "    ".repeat(indentLevel);

        for (String statement : statements) {
            // Handle group blocks specially
            if (statement.trim().equals("group")) {
                figure.append(indent).append("group\n");
            } else if (statement.trim().equals("endgroup")) {
                figure.append(indent).append("endgroup\n");
            } else {
                figure.append(indent).append(statement).append("\n");
            }
        }
        figure.append("\n");
    }

    /**
     * Extract pause value from pause statement
     */
    private String extractPauseValue(String pauseStatement) {
        if (pauseStatement != null && pauseStatement.contains("(") && pauseStatement.contains(")")) {
            int start = pauseStatement.indexOf("(") + 1;
            int end = pauseStatement.indexOf(")");
            if (start < end) {
                return pauseStatement.substring(start, end).trim();
            }
        }
        return "10"; // default value
    }

    /**
     * Create fallback analysis when ANTLR parsing fails
     */
    private EnhancedFigureAnalysis createFallbackAnalysis(Figure figure, int index) {
        EnhancedFigureAnalysis analysis = new EnhancedFigureAnalysis();
        analysis.figureName = figure.getCatalogCode() != null ? figure.getCatalogCode().getCcode() : "Figure" + (index + 1);
        analysis.result = new FigureAnalysisListener.FigureAnalysisResult();
        analysis.originalContent = figure.getDslCode() != null ? figure.getDslCode().getCode() : "";

        // Basic parsing fallback
        parseBasicContent(analysis.originalContent, analysis.result);

        return analysis;
    }

    /**
     * Basic content parsing when ANTLR fails
     */
    private void parseBasicContent(String content, FigureAnalysisListener.FigureAnalysisResult result) {
        if (content == null) return;

        String[] lines = content.split("\n");
        for (String line : lines) {
            line = line.trim();

            if (line.contains("DSL;") || line.contains("version")) {
                continue;
            }

            if (line.startsWith("Position ")) {
                parsePositionLine(line, result);
            } else if (line.startsWith("Velocity ")) {
                parseVelocityLine(line, result);
            } else if (line.startsWith("Distance ")) {
                parseDistanceLine(line, result);
            } else if (line.startsWith("Line ") || line.startsWith("Rectangle ") ||
                    line.startsWith("Circle ") || line.startsWith("Circumference ")) {
                result.shapes.add(line.endsWith(";") ? line : line + ";");
                extractDroneTypeFromLine(line, result);
            } else if (line.contains(".") && (line.contains("move") || line.contains("rotate") ||
                    line.contains("lightsOn") || line.contains("lightsOff"))) {
                result.mainStatements.add(line.endsWith(";") ? line : line + ";");
            } else if (line.startsWith("pause(")) {
                result.pauseStatement = line.endsWith(";") ? line : line + ";";
            }
        }
    }

    private void parsePositionLine(String line, FigureAnalysisListener.FigureAnalysisResult result) {
        String[] parts = line.split("=");
        if (parts.length == 2) {
            String name = parts[0].replace("Position", "").trim();
            String value = parts[1].replace(";", "").trim();
            result.positions.put(name, value);
        }
    }

    private void parseVelocityLine(String line, FigureAnalysisListener.FigureAnalysisResult result) {
        String[] parts = line.split("=");
        if (parts.length == 2) {
            String name = parts[0].replace("Velocity", "").trim();
            String value = parts[1].replace(";", "").trim();
            result.velocities.put(name, value);
        }
    }

    private void parseDistanceLine(String line, FigureAnalysisListener.FigureAnalysisResult result) {
        String[] parts = line.split("=");
        if (parts.length == 2) {
            String name = parts[0].replace("Distance", "").trim();
            String value = parts[1].replace(";", "").trim();
            result.distances.put(name, value);
        }
    }

    private void extractDroneTypeFromLine(String line, FigureAnalysisListener.FigureAnalysisResult result) {
        // Extract the last parameter from shape declaration
        if (line.contains("(") && line.contains(")")) {
            String params = line.substring(line.indexOf("(") + 1, line.lastIndexOf(")"));
            String[] paramArray = params.split(",");
            if (paramArray.length > 0) {
                String lastParam = paramArray[paramArray.length - 1].trim();
                if (lastParam.matches("[a-zA-Z][a-zA-Z0-9]*")) {
                    result.droneTypes.add(lastParam);
                }
            }
        }
    }

    /**
     * Create temporary grammar file for compilation
     */
    private String createTempGrammarFile(Plugin plugin) throws IOException {
        return createTempDirAndFiles(plugin);
    }

    /**
     * Creates temporary directory and files needed for plugin compilation
     */
    private String createTempDirAndFiles(Plugin plugin) throws IOException {
        // Create temporary directory
        Path tempDir = Files.createTempDirectory("dsl_plugin_");

        // Get the grammar content from the plugin
        String grammarContent = plugin.getG4File().getCode();


        // Create grammar file
        Path grammarFile = tempDir.resolve(plugin.getG4File().getGrammarName() + ".g4");
        Files.write(grammarFile, grammarContent.getBytes());

        return grammarFile.toString();
    }

    /**
     * Enhanced figure analysis result
     */
    private static class EnhancedFigureAnalysis {
        String figureName;
        FigureAnalysisListener.FigureAnalysisResult result;
        String originalContent;
    }
}