package domainDTO;

/**
 * Data Transfer Object for Plugin entity.
 */
public class PluginDTO {
    public Long id;
    public String name;
    public String dslVersion;
    public String grammarName;

    public PluginDTO(Long id, String name, String dslVersion, String grammarName) {
        this.id = id;
        this.name = name;
        this.dslVersion = dslVersion;
        this.grammarName = grammarName;
    }
}