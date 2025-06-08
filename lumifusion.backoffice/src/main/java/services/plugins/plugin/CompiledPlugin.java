package services.plugins.plugin;

import domain.valueObjects.DSLVersion;
import domain.valueObjects.G4File;
import services.plugins.DSLValidator;
import services.plugins.DSLAnalyzer;

/**
 * Representa um plugin compilado e pronto para uso.
 * Contém tanto o validator quanto o analyzer compilados.
 */
public class CompiledPlugin {

    private final Long id;
    private final String name;
    private final DSLVersion dslVersion;
    private final G4File grammar;
    private final DSLValidator validator;
    private final DSLAnalyzer analyzer;

    public CompiledPlugin(Long id, String name, DSLVersion dslVersion, G4File grammar,
                         DSLValidator validator, DSLAnalyzer analyzer) {
        this.id = id;
        this.name = name;
        this.dslVersion = dslVersion;
        this.grammar = grammar;
        this.validator = validator;
        this.analyzer = analyzer;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public DSLVersion getDslVersion() {
        return dslVersion;
    }

    public G4File getGrammar() {
        return grammar;
    }

    public DSLValidator getValidator() {
        return validator;
    }

    public DSLAnalyzer getAnalyzer() {
        return analyzer;
    }

    /**
     * Valida código DSL usando este plugin.
     */
    public boolean validate(String dslCode) {
        return validator.validate(dslCode);
    }

    /**
     * Analisa código DSL usando este plugin.
     */
    public void analyze(String dslCode) {
        validator.analyze(dslCode);
    }

    /**
     * Extrai elementos específicos do código DSL.
     */
    public java.util.List<String> extractElements(String dslCode, String elementType) {
        return analyzer.extractElements(dslCode, elementType);
    }

    /**
     * Extrai elementos chave-valor do código DSL.
     */
    public java.util.Map<String, String> extractKeyValueElements(String dslCode, String elementType) {
        return analyzer.extractKeyValueElements(dslCode, elementType);
    }
}
