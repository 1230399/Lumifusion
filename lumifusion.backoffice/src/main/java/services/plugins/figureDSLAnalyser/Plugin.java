package services.plugins.figureDSLAnalyser;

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
        if (dslVersion == null || grammar == null || name == null || name.isBlank()) {
            throw new IllegalArgumentException("Plugin fields cannot be null or empty.");
        }

        this.dslVersion = dslVersion;
        this.name = name;
        this.grammar = grammar;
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
