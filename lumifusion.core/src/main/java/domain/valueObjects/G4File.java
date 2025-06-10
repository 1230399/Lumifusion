package domain.valueObjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Represents a .g4 grammar file embedded as a value object,
 * containing the grammar name and its source code.
 */
@Embeddable
public class G4File {

    /**
     * The name of the grammar (e.g., "DroneJS").
     */
    @Column(nullable = false)
    private String grammarName;

    /**
     * The full source code of the grammar in ANTLR (.g4) format.
     */
    @Column(nullable = false, columnDefinition = "LONGTEXT")
    private String code;

    /**
     * Default constructor for JPA.
     */
    public G4File() {
    }

    /**
     * Constructs a G4File with a grammar name and code.
     *
     * @param grammarName the name of the grammar; must not be null or empty
     * @param code        the source code of the grammar; must not be null or empty
     * @throws IllegalArgumentException if either parameter is null or blank
     */
    public G4File(String grammarName, String code) {
        if (grammarName == null || grammarName.trim().isEmpty()) {
            throw new IllegalArgumentException("Grammar name cannot be empty");
        }
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("Plugin code cannot be empty");
        }
        this.grammarName = grammarName;
        this.code = code;
    }

    /**
     * Gets the grammar name.
     *
     * @return the grammar name
     */
    public String getGrammarName() {
        return grammarName;
    }

    /**
     * Gets the grammar source code.
     *
     * @return the grammar code
     */
    public String getCode() {
        return code;
    }

    /**
     * Compares this G4File to another object for equality.
     * Two G4File instances are equal if their grammarName and code are equal.
     *
     * @param o the object to compare
     * @return true if equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof G4File)) return false;
        G4File g4File = (G4File) o;
        return grammarName.equals(g4File.grammarName) && code.equals(g4File.code);
    }

    /**
     * Computes the hash code for this G4File.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(grammarName, code);
    }

    /**
     * Returns a string representation of this G4File.
     *
     * @return a string containing the grammar name
     */
    @Override
    public String toString() {
        return "G4File{" +
                "grammarName='" + grammarName + '\'' +
                ", codeLength=" + (code != null ? code.length() : 0) +
                '}';
    }
}
