package domainDTO;

public class DroneLanguageDTO {
    public Long id;
    public String languageName;
    public String version;

    public DroneLanguageDTO(Long id, String languageName, String version) {
        this.id = id;
        this.languageName = languageName;
        this.version = version;
    }


}
