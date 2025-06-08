package services.plugins.plugin;

import domain.valueObjects.DSLVersion;
import domain.valueObjects.G4File;
import jakarta.persistence.*;

@Entity
public class Plugin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "version", column = @Column(name = "dsl_version", nullable = false, unique = true))
    })
    private DSLVersion dslVersion;

    @Column(nullable = false, unique = true)
    private String name;

    @Embedded
    private G4File grammar;

    protected Plugin() {
        // JPA only
    }

    public Plugin(DSLVersion dslVersion, String name, G4File grammar) {
        validateInputs(dslVersion, name, grammar);

        this.dslVersion = dslVersion;
        this.name = name;
        this.grammar = grammar;
    }

    private void validateInputs(DSLVersion dslVersion, String name, G4File grammar) {
        if (dslVersion == null) {
            throw new IllegalArgumentException("DSL version cannot be null");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Plugin name cannot be null or empty");
        }
        if (grammar == null) {
            throw new IllegalArgumentException("Grammar file cannot be null");
        }
    }

    public DSLVersion dslVersion() {
        return dslVersion;
    }

    public String name() {
        return name;
    }

    public G4File grammar() {
        return grammar;
    }

    public Long getId() {
        return id;
    }

}
