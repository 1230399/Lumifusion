package domain.showProposal;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Represents a simulation report as a value object.
 * This class is embeddable in JPA entities and encapsulates a URL associated with a simulation report.
 */
@Embeddable
public class SimulationReport {
    @Column
    private String url;

    public SimulationReport() {
    }

    /**
     * Constructs a SimulationReport with the specified URL.
     *
     * @param url the URL associated with the simulation report; if null, it will be set to an empty string
     */
    public SimulationReport(String url) {
        this.url = url != null ? url : "";
    }


    /**
     * Retrieves the URL associated with the simulation report.
     *
     * @return the URL as a string
     */
    public String getUrl() {
        return url;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SimulationReport that)) return false;
        return url.equals(that.url);
    }

    @Override
    public int hashCode() {
        return Objects.hash(url);
    }
}
