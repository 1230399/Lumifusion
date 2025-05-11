package domain.catalogue;

import domain.valueObjects.Duration;
import domain.valueObjects.Description;
import domain.costumer.Customer;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class Figure {
    private final CatalogCode catalogCode;
    private Version version;
    private FigureStyle style;
    private FigureType type;
    private Description description;
    private Duration duration;
    private DSLCode dslCode;
    private DSLVersion dslVersion;
    private boolean isEvaluator;
    private Customer customer;
    private Set<String> authorizedUsers;

    // Construtor privado usado pelo Builder
    Figure(CatalogCode catalogCode, Version version, FigureStyle style, FigureType type,
           Description description, Duration duration, DSLCode dslCode, DSLVersion dslVersion,
           boolean isEvaluator, Customer customer, Set<String> authorizedUsers) {
        this.catalogCode = catalogCode;
        this.version = version;
        this.style = style;
        this.type = type;
        this.description = description;
        this.duration = duration;
        this.dslCode = dslCode;
        this.dslVersion = dslVersion;
        this.isEvaluator = isEvaluator;
        this.customer = customer;
        this.authorizedUsers = authorizedUsers != null ? new HashSet<>(authorizedUsers) : new HashSet<>();

    }
    public Figure withCatalogCode(CatalogCode newCatalogCode) {
        return new Figure(
                newCatalogCode,
                this.version,
                this.style,
                this.type,
                this.description,
                this.duration,
                this.dslCode,
                this.dslVersion,
                this.isEvaluator,
                this.customer,
                this.authorizedUsers
        );
    }


    public CatalogCode getCatalogCode() { return catalogCode; }
    public Version getVersion() { return version; }
    public FigureStyle getStyle() { return style; }
    public FigureType getType() { return type; }
    public Description getDescription() { return description; }
    public Duration getDuration() { return duration; }
    public DSLCode getDslCode() { return dslCode; }
    public DSLVersion getDslVersion() { return dslVersion; }
    public boolean isEvaluator() { return isEvaluator; }
    public Customer getCustomer() { return customer; }

    public Set<String> getAuthorizedUsers() {
        return Collections.unmodifiableSet(authorizedUsers);
    }

    public void setAuthorizedUsers(Set<String> users) {
        this.authorizedUsers = users != null ? new HashSet<>(users) : new HashSet<>();
    }

    public boolean isPublic() {
        return type == FigureType.PUBLIC;
    }

    public boolean canAccess(String userId) {
        return isPublic() || authorizedUsers.contains(userId);
    }

    public void setVersion(Version version) { this.version = version; }
    public void setStyle(FigureStyle style) { this.style = style; }
    public void setType(FigureType type) { this.type = type; }
    public void setDescription(Description description) { this.description = description; }
    public void setDuration(Duration duration) { this.duration = duration; }
    public void setDslCode(DSLCode dslCode) { this.dslCode = dslCode; }
    public void setDslVersion(DSLVersion dslVersion) { this.dslVersion = dslVersion; }
    public void setEvaluator(boolean evaluator) { this.isEvaluator = evaluator; }
    public void setCustomer(Customer customer) { this.customer = customer; }

    public static class Builder {
        private CatalogCode catalogCode;
        private Version version;
        private FigureStyle style;
        private FigureType type;
        private Description description;
        private Duration duration;
        private DSLCode dslCode;
        private DSLVersion dslVersion;
        private boolean isEvaluator;
        private Customer customer;
        private Set<String> authorizedUsers;

        public Builder catalogCode(CatalogCode catalogCode) {
            this.catalogCode = catalogCode;
            return this;
        }

        public Builder version(Version version) {
            this.version = version;
            return this;
        }

        public Builder style(FigureStyle style) {
            this.style = style;
            return this;
        }

        public Builder type(FigureType type) {
            this.type = type;
            return this;
        }

        public Builder description(Description description) {
            this.description = description;
            return this;
        }

        public Builder duration(Duration duration) {
            this.duration = duration;
            return this;
        }

        public Builder dslCode(DSLCode dslCode) {
            this.dslCode = dslCode;
            return this;
        }

        public Builder dslVersion(DSLVersion dslVersion) {
            this.dslVersion = dslVersion;
            return this;
        }

        public Builder isEvaluator(boolean isEvaluator) {
            this.isEvaluator = isEvaluator;
            return this;
        }

        public Builder customer(Customer customer) {
            this.customer = customer;
            return this;
        }

        public Builder authorizedUsers(Set<String> authorizedUsers) {
            this.authorizedUsers = authorizedUsers;
            return this;
        }

        public Figure build() {
            return new Figure(catalogCode, version, style, type, description,
                    duration, dslCode, dslVersion, isEvaluator, customer, authorizedUsers);
        }
    }

    public static Builder builder() {
        return new Builder();
    }
}
