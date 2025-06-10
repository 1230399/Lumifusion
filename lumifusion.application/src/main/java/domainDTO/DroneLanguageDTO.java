package domainDTO;

/**
 * Data Transfer Object for DroneLanguage entity.
 */
public class DroneLanguageDTO {
    public Long id;
    public String languageName;
    public String version;
    public String pluginCode;

    /**
     * Constructs a DroneLanguageDTO.
     *
     * @param id           the language ID
     * @param languageName the language name
     * @param version      the version
     */
    public DroneLanguageDTO(Long id, String languageName, String version, String pluginCode) {
        this.id = id;
        this.languageName = languageName;
        this.version = version;
        this.pluginCode = pluginCode;
    }
}
