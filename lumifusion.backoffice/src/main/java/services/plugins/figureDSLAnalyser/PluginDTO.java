package services.plugins.figureDSLAnalyser;

/**
 * Data Transfer Object for Plugin entity.
 */
public class PluginDTO {
    public Long id;
    public String name;
    public String dslVersion;
    public String grammarName;
    public String grammar;

    public PluginDTO(Long id, String name, String dslVersion, String grammarName, String grammar) {
        this.id = id;
        this.name = name;
        this.dslVersion = dslVersion;
        this.grammarName = grammarName;
        this.grammar = grammar;
    }

    public String getDslVersion() {
        return dslVersion;
    }


    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}