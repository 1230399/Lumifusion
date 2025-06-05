package domain.showProposal;

import domain.valueObjects.DSLCode;
import domain.valueObjects.DSLVersion;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Column;

@Embeddable
public class ShowDSL {

    @Column
    private DSLCode dslCode;

    @Column
    private DSLVersion dslVersion;

    public ShowDSL() {
        // Default constructor for JPA
    }

    public ShowDSL(DSLCode dslCode, DSLVersion dslVersion) {
        this.dslCode = dslCode;
        this.dslVersion = dslVersion;
    }

    public DSLCode getDslCode() {
        return dslCode;
    }

    public DSLVersion getDslVersion() {
        return dslVersion;
    }
}
