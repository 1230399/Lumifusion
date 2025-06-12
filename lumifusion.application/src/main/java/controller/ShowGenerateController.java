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

public class ShowGenerateController {
    private final ShowProposalRepository showProposalRepository;

    public ShowGenerateController() {
        this.showProposalRepository = new ShowProposalRepository();
    }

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
     * Analisa uma figura usando um listener dinâmico construído com Proxy
     * Apenas extrai os droneTypes para o Fleet.
     */
    private EnhancedFigureAnalysis analyzeFigureDynamically(Figure figure, int index, PluginCompiler compiler) {
        try {
            String figureContent = figure.getDslCode() != null ? figure.getDslCode().getCode() : "";
            Object[] lexerParser = compiler.createLexerAndParser(figureContent);
            Parser parser = (Parser) lexerParser[1];
            parser.removeErrorListeners();
            // Opcional: adiciona um listener que ignora tudo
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

    // --- Geração do DSL ---

    private String generateCompleteDSL(List<EnhancedFigureAnalysis> analyses, Set<String> allDroneTypes) {
        StringBuilder dsl = new StringBuilder();
        dsl.append(generateTimelineBlock(analyses)).append("\n\n");
        dsl.append(generateFleetBlock(allDroneTypes)).append("\n\n");
        for (EnhancedFigureAnalysis analysis : analyses) {
            dsl.append(generateFigureBlock(analysis)).append("\n\n");
        }
        return dsl.toString().trim();
    }

    private String generateTimelineBlock(List<EnhancedFigureAnalysis> analyses) {
        StringBuilder timeline = new StringBuilder();
        timeline.append("Timeline {\n");
        for (EnhancedFigureAnalysis analysis : analyses) {
            timeline.append("    execute ").append(analysis.figureName).append(";\n");
        }
        timeline.append("}");
        return timeline.toString();
    }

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
     * Imprime o DSL da figura (removendo a linha DSL version e DroneType).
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
     * fallback: só para evitar nulls se parser falhar, pega o DSL original
     */
    private EnhancedFigureAnalysis createFallbackAnalysis(Figure figure, int index) {
        EnhancedFigureAnalysis analysis = new EnhancedFigureAnalysis();
        analysis.figureName = figure.getCatalogCode() != null ? figure.getCatalogCode().getCcode() : "Figure" + (index + 1);
        analysis.result = new FigureAnalysisResult();
        analysis.originalContent = figure.getDslCode() != null ? figure.getDslCode().getCode() : "";
        return analysis;
    }

    // Fallback: extrai todos os DroneTypes via regex simples para garantir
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

    // Cria ficheiro temporário para a gramática do plugin
    private String createTempGrammarFile(Plugin plugin) throws IOException {
        return createTempDirAndFiles(plugin);
    }

    private String createTempDirAndFiles(Plugin plugin) throws IOException {
        Path tempDir = Files.createTempDirectory("dsl_plugin_");
        String grammarContent = plugin.getG4File().getCode();
        Path grammarFile = tempDir.resolve(plugin.getG4File().getGrammarName() + ".g4");
        Files.write(grammarFile, grammarContent.getBytes());
        return grammarFile.toString();
    }

    /**
     * Estrutura para guardar análise extraída de cada figura
     */
    private static class EnhancedFigureAnalysis {
        String figureName;
        FigureAnalysisResult result;
        String originalContent;
    }

    /**
     * Estrutura de resultado para análise dinâmica (só para droneTypes neste caso)
     */
    public static class FigureAnalysisResult {
        public Set<String> droneTypes = new LinkedHashSet<>();
    }
}