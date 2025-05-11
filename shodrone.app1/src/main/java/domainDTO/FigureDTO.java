package domainDTO;

import java.util.Objects;
import java.util.Set;

public class FigureDTO {
    private String catalogCode;
    private String version;
    private String style;
    private String type;
    private String description;
    private long durationInSeconds;
    private String dslCode;
    private String dslVersion;
    private boolean isPublic;
    private boolean isEvaluator;
    private String customerId;
    private Set<String> authorizedUsers;

    // Getters
    public String getCatalogCode() { return catalogCode; }
    public String getVersion() { return version; }
    public String getStyle() { return style; }
    public String getType() { return type; }
    public String getDescription() { return description; }
    public long getDurationInSeconds() { return durationInSeconds; }
    public String getDslCode() { return dslCode; }
    public String getDslVersion() { return dslVersion; }
    public boolean isPublic() { return isPublic; }
    public boolean isEvaluator() { return isEvaluator; }
    public String getCustomerId() { return customerId; }
    public Set<String> getAuthorizedUsers() { return authorizedUsers; }

    // Setters
    public void setCatalogCode(String catalogCode) { this.catalogCode = catalogCode; }
    public void setVersion(String version) { this.version = version; }
    public void setStyle(String style) { this.style = style; }
    public void setType(String type) { this.type = type; }
    public void setDescription(String description) { this.description = description; }
    public void setDurationInSeconds(long durationInSeconds) { this.durationInSeconds = durationInSeconds; }
    public void setDslCode(String dslCode) { this.dslCode = dslCode; }
    public void setDslVersion(String dslVersion) { this.dslVersion = dslVersion; }
    public void setPublic(boolean isPublic) { this.isPublic = isPublic; }
    public void setEvaluator(boolean isEvaluator) { this.isEvaluator = isEvaluator; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public void setAuthorizedUsers(Set<String> authorizedUsers) { this.authorizedUsers = authorizedUsers; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FigureDTO figureDTO = (FigureDTO) o;
        return durationInSeconds == figureDTO.durationInSeconds &&
                isPublic == figureDTO.isPublic &&
                isEvaluator == figureDTO.isEvaluator &&
                Objects.equals(catalogCode, figureDTO.catalogCode) &&
                Objects.equals(version, figureDTO.version) &&
                Objects.equals(style, figureDTO.style) &&
                Objects.equals(type, figureDTO.type) &&
                Objects.equals(description, figureDTO.description) &&
                Objects.equals(dslCode, figureDTO.dslCode) &&
                Objects.equals(dslVersion, figureDTO.dslVersion) &&
                Objects.equals(customerId, figureDTO.customerId) &&
                Objects.equals(authorizedUsers, figureDTO.authorizedUsers);
    }

    @Override
    public int hashCode() {
        return Objects.hash(catalogCode, version, style, type, description, durationInSeconds, dslCode, dslVersion, isPublic, isEvaluator, customerId, authorizedUsers);
    }
}