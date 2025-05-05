package domain.valueObjects;

import java.util.Objects;

public class RequestDescription {

    private final String value;

    public RequestDescription(String value) {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException("Description cannot be empty");
        this.value = value;
    }

    public String value() {
        return value;
    }

    @Override
    public String toString() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RequestDescription)) return false;
        RequestDescription that = (RequestDescription) o;
        return value.equals(that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
