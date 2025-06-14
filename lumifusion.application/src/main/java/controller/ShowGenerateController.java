package controller;

import domain.catalogue.Figure;
import domain.plugin.Plugin;
import domain.showProposal.ShowProposal;
import factory.PluginFactory;
import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeListener;
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import repository.ShowProposalRepository;
import services.plugins.core.PluginCompiler;
import services.plugins.strategy.ExecutionStrategy;

import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Consumer;

/**
 * Controller responsible for generating a show DSL (Domain-Specific Language) description based on a given show proposal.
 * <p>
 * This class retrieves show proposals, analyzes their figures using dynamic ANTLR listeners,
 * extracts relevant drone types, and generates a complete DSL block representing the show, including timeline,
 * fleet, and figure definitions. It dynamically compiles and validates the show DSL using the plugin's grammar.
 * </p>
 * <ul>
 *     <li>Retrieves a {@link ShowProposal} by ID and checks for the presence of figures.</li>
 *     <li>Compiles the associated plugin's grammar and creates a parser for analyzing figures' DSL content.</li>
 *     <li>Extracts drone types from each figure using both dynamic ANTLR listeners and fallback regex parsing.</li>
 *     <li>Generates the final DSL including Timeline, Fleet, and individual Figure blocks.</li>
 *     <li>Validates the resulting DSL using the associated plugin's {@link ExecutionStrategy}.</li>
 *     <li>Handles errors gracefully, providing fallback analysis and user-friendly error messages.</li>
 * </ul>
 * <p>
 * This controller is central to the process of transforming domain figures and plugins into a valid, executable show DSL.
 * </p>
 */
public class ShowGenerateController {
    private final ShowProposalRepository showProposalRepository;

    /**
     * Constructs a new ShowGenerateController with its own instance of ShowProposalRepository.
     */
    public ShowGenerateController() {
        this.showProposalRepository = new ShowProposalRepository();
    }

    /**
     * Generates a DSL description for a given show proposal.
     *
     * @param showProposalId The ID of the show proposal.
     * @return The generated DSL code, or an error message if the proposal is not found or invalid.
     * @throws RuntimeException if an error occurs during the generation or validation process.
     */
    public String generateShowDescription(Long showProposalId) {
        ShowProposal showProposal = null;
        try {
            showProposal = showProposalRepository.findById(showProposalId);
        } catch (Exception ignored) {
        }
        if (showProposal == null)
            return "Show proposal not found with ID: " + showProposalId;

        if (showProposal.getFigures() == null || showProposal.getFigures().isEmpty())
            return "Cannot generate show DSL: no figures defined in show proposal";

        String code;
        try {
            String grammarFilePath = createTempGrammarFile(showProposal.getPlugin());
            PluginCompiler compiler = new PluginCompiler(grammarFilePath, showProposal.getPlugin().getG4File().getGrammarName()) {
                @Override
                public String getEntryPointMethodName() {
                    return "prog";
                }
            };

            List<EnhancedFigureAnalysis> figureAnalyses = new ArrayList<>();
            Set<String> allDroneTypes = new LinkedHashSet<>();

            for (int i = 0; i < showProposal.getFigures().size(); i++) {
                Figure figure = showProposal.getFigures().get(i);
                EnhancedFigureAnalysis analysis = analyzeFigureDynamically(figure, i, compiler);
                analysis.result.droneTypes.addAll(extractDroneTypesFromDsl(figure.getDslCode() != null ? figure.getDslCode().getCode() : ""));
                allDroneTypes.addAll(analysis.result.droneTypes);
                figureAnalyses.add(analysis);
            }

            code = generateCompleteDSL(figureAnalyses, allDroneTypes);

            PluginFactory pluginFactory = new PluginFactory();
            ExecutionStrategy strategy = pluginFactory.getStrategy(showProposal.getPlugin());
            if (strategy.validate(showProposal.getPlugin(), code)) {
                return code;
            } else {
                throw new RuntimeException("Plugin validation failed");
            }
        } catch (Exception e) {
            throw new RuntimeException("Error generating show DSL: " + e.getMessage());
        }
    }

    /**
     * Analyzes a figure's DSL code using a dynamic ANTLR listener constructed at runtime.
     * This method extracts drone types used in the figure for fleet generation.
     *
     * @param figure   The figure to analyze.
     * @param index    The index of the figure in the proposal.
     * @param compiler The plugin compiler for dynamic parsing.
     * @return An {@link EnhancedFigureAnalysis} containing the analysis results.
     */
    private EnhancedFigureAnalysis analyzeFigureDynamically(Figure figure, int index, PluginCompiler compiler) {
        try {
            String figureContent = figure.getDslCode() != null ? figure.getDslCode().getCode() : "";
            Object[] lexerParser = compiler.createLexerAndParser(figureContent);
            Parser parser = (Parser) lexerParser[1];
            parser.removeErrorListeners();
            parser.addErrorListener(new org.antlr.v4.runtime.BaseErrorListener() {
                @Override
                public void syntaxError(org.antlr.v4.runtime.Recognizer<?, ?> recognizer,
                                        Object offendingSymbol,
                                        int line, int charPositionInLine,
                                        String msg, org.antlr.v4.runtime.RecognitionException e) {
                }
            });
            Method entryPoint = parser.getClass().getMethod(compiler.getEntryPointMethodName());
            ParseTree tree = (ParseTree) entryPoint.invoke(parser);

            FigureAnalysisResult result = new FigureAnalysisResult();

            Map<String, Consumer<ParserRuleContext>> callbacks = new HashMap<>();
            callbacks.put("enterDroneTypeDeclaration", ctx -> {
                try {
                    String droneType = ctx.getChild(1).getText();
                    result.droneTypes.add(droneType);
                } catch (Exception e) {
                    throw new RuntimeException("Error parsing droneType declaration: " + e.getMessage());
                }
            });

            Class<?> listenerClass = compiler.getListenerClass();
            ParseTreeListener listener = (ParseTreeListener) Proxy.newProxyInstance(
                    listenerClass.getClassLoader(),
                    new Class<?>[]{listenerClass},
                    (proxy, method, args) -> {
                        try {
                            Consumer<ParserRuleContext> cb = callbacks.get(method.getName());
                            if (cb != null && args.length > 0 && args[0] instanceof ParserRuleContext) {
                                cb.accept((ParserRuleContext) args[0]);
                            }
                        } catch (Exception ignored) {
                        }
                        return null;
                    }
            );

            ParseTreeWalker walker = new ParseTreeWalker();
            try {
                walker.walk(listener, tree);
            } catch (Exception ignored) {
            }

            EnhancedFigureAnalysis analysis = new EnhancedFigureAnalysis();
            analysis.figureName = figure.getCatalogCode() != null
                    ? figure.getCatalogCode().getCcode()
                    : "Figure" + (index + 1);
            analysis.result = result;
            analysis.originalContent = figureContent;
            return analysis;
        } catch (Exception ignored) {
            return createFallbackAnalysis(figure, index);
        }
    }

    /**
     * Generates the complete DSL code for the show, including Timeline, Fleet, and all Figure blocks.
     *
     * @param analyses      The analyses of all figures in the show.
     * @param allDroneTypes The set of all drone types required for the fleet.
     * @return The complete show DSL code as a String.
     */
    private String generateCompleteDSL(List<EnhancedFigureAnalysis> analyses, Set<String> allDroneTypes) {
        StringBuilder dsl = new StringBuilder();
        dsl.append(generateTimelineBlock(analyses)).append("\n\n");
        dsl.append(generateFleetBlock(allDroneTypes)).append("\n\n");
        for (EnhancedFigureAnalysis analysis : analyses) {
            dsl.append(generateFigureBlock(analysis)).append("\n\n");
        }
        return dsl.toString().trim();
    }

    /**
     * Generates the Timeline block for the DSL, listing the execution order of figures.
     *
     * @param analyses The analyses of all figures.
     * @return The Timeline DSL block.
     */
    private String generateTimelineBlock(List<EnhancedFigureAnalysis> analyses) {
        StringBuilder timeline = new StringBuilder();
        timeline.append("Timeline {\n");
        for (EnhancedFigureAnalysis analysis : analyses) {
            timeline.append("    execute ").append(analysis.figureName).append(";\n");
        }
        timeline.append("}");
        return timeline.toString();
    }

    /**
     * Generates the Fleet block for the DSL, defining all required drone types.
     *
     * @param allDroneTypes The set of all drone type names.
     * @return The Fleet DSL block.
     */
    private String generateFleetBlock(Set<String> allDroneTypes) {
        StringBuilder fleet = new StringBuilder();
        fleet.append("Fleet {\n");
        for (String droneType : allDroneTypes) {
            fleet.append("    DroneType ").append(droneType).append(";\n");
        }
        fleet.append("}");
        return fleet.toString();
    }

    /**
     * Generates a Figure block for the DSL, omitting the DSL version and DroneType lines.
     *
     * @param analysis The analysis of the figure to generate.
     * @return The Figure DSL block.
     */
    private String generateFigureBlock(EnhancedFigureAnalysis analysis) {
        StringBuilder figure = new StringBuilder();
        figure.append("Figure ").append(analysis.figureName).append(" {\n");

        String dsl = analysis.originalContent != null ? analysis.originalContent : "";
        String[] lines = dsl.split("\n");
        boolean skipFirstDslLine = false;
        for (String line : lines) {
            String trimmed = line.trim();
            if (!skipFirstDslLine && trimmed.startsWith("DSL version")) {
                skipFirstDslLine = true;
                continue;
            }
            if (trimmed.startsWith("DroneType ")) {
                continue;
            }
            figure.append(line).append("\n");
        }
        figure.append("}");
        return figure.toString();
    }

    /**
     * Provides a fallback analysis in case the parser fails, preserving the original DSL content.
     *
     * @param figure The figure to analyze.
     * @param index  The index of the figure.
     * @return An {@link EnhancedFigureAnalysis} with only the original content and catalog code.
     */
    private EnhancedFigureAnalysis createFallbackAnalysis(Figure figure, int index) {
        EnhancedFigureAnalysis analysis = new EnhancedFigureAnalysis();
        analysis.figureName = figure.getCatalogCode() != null ? figure.getCatalogCode().getCcode() : "Figure" + (index + 1);
        analysis.result = new FigureAnalysisResult();
        analysis.originalContent = figure.getDslCode() != null ? figure.getDslCode().getCode() : "";
        return analysis;
    }

    /**
     * Extracts all DroneType declarations from the DSL code using a simple regex-based approach.
     * Used as a fallback to ensure the Fleet block contains all required drone types.
     *
     * @param dsl The DSL code to search for DroneType declarations.
     * @return A set of drone type names found in the DSL.
     */
    private Set<String> extractDroneTypesFromDsl(String dsl) {
        Set<String> droneTypes = new LinkedHashSet<>();
        if (dsl == null) return droneTypes;
        String[] lines = dsl.split("\n");
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.startsWith("DroneType ")) {
                String[] parts = trimmed.split("\\s+");
                if (parts.length >= 2) {
                    String droneType = parts[1].replace(";", "");
                    droneTypes.add(droneType);
                }
            }
        }
        return droneTypes;
    }

    /**
     * Creates a temporary file containing the plugin's grammar code for use by the plugin compiler.
     *
     * @param plugin The plugin whose grammar file is to be created.
     * @return The file path to the generated grammar file.
     * @throws IOException if file creation fails.
     */
    private String createTempGrammarFile(Plugin plugin) throws IOException {
        return createTempDirAndFiles(plugin);
    }

    /**
     * Creates a temporary directory and writes the plugin grammar file within it.
     *
     * @param plugin The plugin whose grammar file is to be created.
     * @return The file path to the created grammar file.
     * @throws IOException if directory or file creation fails.
     */
    private String createTempDirAndFiles(Plugin plugin) throws IOException {
        Path tempDir = Files.createTempDirectory("dsl_plugin_");
        String grammarContent = plugin.getG4File().getCode();
        Path grammarFile = tempDir.resolve(plugin.getG4File().getGrammarName() + ".g4");
        Files.write(grammarFile, grammarContent.getBytes());
        return grammarFile.toString();
    }

    /**
     * Structure for holding the analysis result of each figure,
     * including its name, analysis result, and original DSL content.
     */
    private static class EnhancedFigureAnalysis {
        String figureName;
        FigureAnalysisResult result;
        String originalContent;
    }

    /**
     * Result structure for dynamic figure analysis. Currently used to store detected drone types.
     */
    public static class FigureAnalysisResult {
        public Set<String> droneTypes = new LinkedHashSet<>();
    }
}