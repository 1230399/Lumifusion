package domain.valueObjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public class Description {
    @Column
    private final String desc;

    public Description(String desc) {
        if (desc == null || desc.isBlank())
            throw new IllegalArgumentException("Description cannot be empty");
        this.desc = desc;
    }

    public Description() {
        desc = null;
    }

    public String getDescription() {
        return desc;
    }

    @Override
    public String toString() {
        return desc;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Description)) return false;
        Description that = (Description) o;
        return desc.equals(that.desc);
    }

    @Override
    public int hashCode() {
        return Objects.hash(desc);
    }
}
