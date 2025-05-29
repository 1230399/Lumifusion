package domain.showProposal;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Value object representing the result of a simulation.
 */
@Embeddable
public class SimulationReport {
    @Column
    private String url;

    public SimulationReport() {
    }

    public SimulationReport(String url) {
        this.url = url != null ? url : "";
    }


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
