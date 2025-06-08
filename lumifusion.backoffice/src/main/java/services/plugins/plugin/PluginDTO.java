package services.plugins.plugin;

/**
 * Data Transfer Object for Plugin entity.
 * Provides a simplified view of plugin data for external consumption.
 */
public class PluginDTO {

    public final Long id;
    public final String name;
    public final String dslVersion;
    public final String grammarName;
    public final String grammar;

    public PluginDTO(Long id, String name, String dslVersion, String grammarName,
                    String grammar) {
        this.id = id;
        this.name = name;
        this.dslVersion = dslVersion;
        this.grammarName = grammarName;
        this.grammar = grammar;
    }

    // Getters
    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDslVersion() {
        return dslVersion;
    }

    public String getGrammarName() {
        return grammarName;
    }

    public String getGrammar() {
        return grammar;
    }



    @Override
    public String toString() {
        return "PluginDTO{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", dslVersion='" + dslVersion + '\'' +
                ", grammarName='" + grammarName + '\'' +
                '}';
    }
}