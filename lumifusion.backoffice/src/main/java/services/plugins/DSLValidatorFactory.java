package services.plugins;


import domain.droneLanguage.DroneLanguage;
import domain.proposalTemplate.Document;
import domain.valueObjects.G4File;
import services.plugins.droneLanguageValidator.DroneLanguageAnalyzer;
import services.plugins.droneLanguageValidator.DroneLanguageValidator;
import services.plugins.figureDSL.FigureDSLAnalyzer;
import services.plugins.figureDSL.FigureDSLValidator;
import services.plugins.plugin.Plugin;
import services.plugins.proposalTemplate.ProposalTemplateAnalyzer;
import services.plugins.proposalTemplate.ProposalTemplateValidator;

/**
 * Factory class for creating DSL validators and analyzers.
 * Provides both generic and specific implementations for different DSL types.
 */
public class DSLValidatorFactory {

    // ===========================================
    // FIGURE DSL SPECIFIC METHODS
    // ===========================================

    public static FigureDSLValidator createFigureDSLValidator(Plugin plugin) throws Exception {
        G4File grammar = plugin.grammar();
        return new FigureDSLValidator(grammar.getGrammarName(), grammar.getCode());
    }

    public static FigureDSLValidator createFigureDSLValidator(G4File grammar) throws Exception {
        return new FigureDSLValidator(grammar.getGrammarName(), grammar.getCode());
    }

    public static FigureDSLAnalyzer createFigureDSLAnalyzer(Plugin plugin) throws Exception {
        G4File grammar = plugin.grammar();
        return new FigureDSLAnalyzer(grammar.getGrammarName(), grammar.getCode());
    }

    public static FigureDSLAnalyzer createFigureDSLAnalyzer(G4File grammar) throws Exception {
        return new FigureDSLAnalyzer(grammar.getGrammarName(), grammar.getCode());
    }

    // ===========================================
    // SHOW PROPOSAL TEMPLATE SPECIFIC METHODS
    // ===========================================

    public static ProposalTemplateValidator createShowProposalValidator(Document document) throws Exception {
        G4File grammar = document.getPluginCode();
        return new ProposalTemplateValidator(grammar.getGrammarName(), grammar.getCode());
    }

    public static ProposalTemplateValidator createShowProposalValidator(G4File grammar) throws Exception {
        return new ProposalTemplateValidator(grammar.getGrammarName(), grammar.getCode());
    }

    public static ProposalTemplateAnalyzer createShowProposalAnalyzer(Document document) throws Exception {
        G4File grammar = document.getPluginCode();
        return new ProposalTemplateAnalyzer(grammar.getGrammarName(), grammar.getCode());
    }

    public static ProposalTemplateAnalyzer createShowProposalAnalyzer(G4File grammar) throws Exception {
        return new ProposalTemplateAnalyzer(grammar.getGrammarName(), grammar.getCode());
    }

    // ===========================================
    // DRONE LANGUAGE SPECIFIC METHODS
    // ===========================================

    public static DroneLanguageValidator createDroneLanguageValidator(DroneLanguage language) throws Exception {
        String grammarName = language.getPluginCode().getGrammarName();
        String grammarCode = language.getPluginCode().getCode();
        return new DroneLanguageValidator(grammarName, grammarCode);
    }

    public static DroneLanguageAnalyzer createDroneLanguageAnalyzer(DroneLanguage language) throws Exception {
        String grammarName = language.getPluginCode().getGrammarName();
        String grammarCode = language.getPluginCode().getCode();
        return new DroneLanguageAnalyzer(grammarName, grammarCode);
    }

    // ===========================================
    // GENERIC METHODS (for backward compatibility)
    // ===========================================

    public static DSLValidator createFromPlugin(Plugin plugin, String entryPoint) throws Exception {
        G4File grammar = plugin.grammar();
        return new GenericDSLValidator(grammar.getGrammarName(), grammar.getCode(), entryPoint);
    }

    public static DSLValidator createFromDocument(Document document, String entryPoint) throws Exception {
        G4File grammar = document.getPluginCode();
        return new GenericDSLValidator(grammar.getGrammarName(), grammar.getCode(), entryPoint);
    }

    public static DSLAnalyzer createAnalyzerFromPlugin(Plugin plugin, String entryPoint) throws Exception {
        G4File grammar = plugin.grammar();
        return new GenericDSLValidator(grammar.getGrammarName(), grammar.getCode(), entryPoint);
    }

    public static DSLAnalyzer createAnalyzerFromDocument(Document document, String entryPoint) throws Exception {
        G4File grammar = document.getPluginCode();
        return new GenericDSLValidator(grammar.getGrammarName(), grammar.getCode(), entryPoint);
    }


}