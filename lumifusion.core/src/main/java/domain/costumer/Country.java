package domain.costumer;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Arrays;
import java.util.Optional;

/**
 * Value object representing a country.
 */
@Embeddable
public class Country {
    @Column(nullable = false)
    private CountryEnum country;

    /**
     * Protected constructor for JPA.
     */
    protected Country() {
    }

    /**
     * Constructs a Country from an enum.
     *
     * @param country the country enum
     */
    public Country(CountryEnum country) {
        if (country == null) {
            throw new IllegalArgumentException("Country cannot be null");
        }
        this.country = country;
    }

    /**
     * Constructs a Country from a country name.
     *
     * @param countryName the country name
     */
    public Country(String countryName) {
        this.country = CountryEnum.fromName(countryName)
                .orElseThrow(() -> new IllegalArgumentException("Invalid country name: " + countryName));
    }

    /**
     * Gets the country enum.
     *
     * @return the country enum
     */
    public CountryEnum getCountry() {
        return country;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        domain.costumer.Country that = (domain.costumer.Country) o;
        return country == that.country;
    }

    @Override
    public int hashCode() {
        return country != null ? country.hashCode() : 0;
    }

    @Override
    public String toString() {
        return country != null ? country.getName() : "";
    }

    /**
     * Enum representing supported countries.
     */
    public enum CountryEnum {
        ALBANIA("Albania"),
        ANDORRA("Andorra"),
        AUSTRIA("Austria"),
        BELARUS("Belarus"),
        BELGIUM("Belgium"),
        BOSNIA_AND_HERZEGOVINA("Bosnia and Herzegovina"),
        BULGARIA("Bulgaria"),
        CROATIA("Croatia"),
        CYPRUS("Cyprus"),
        CZECH_REPUBLIC("Czech Republic"),
        DENMARK("Denmark"),
        ESTONIA("Estonia"),
        FINLAND("Finland"),
        FRANCE("France"),
        GERMANY("Germany"),
        GREECE("Greece"),
        HUNGARY("Hungary"),
        ICELAND("Iceland"),
        IRELAND("Ireland"),
        ITALY("Italy"),
        KOSOVO("Kosovo"),
        LATVIA("Latvia"),
        LIECHTENSTEIN("Liechtenstein"),
        LITHUANIA("Lithuania"),
        LUXEMBOURG("Luxembourg"),
        MALTA("Malta"),
        MOLDOVA("Moldova"),
        MONACO("Monaco"),
        MONTENEGRO("Montenegro"),
        NETHERLANDS("Netherlands"),
        NORTH_MACEDONIA("North Macedonia"),
        NORWAY("Norway"),
        POLAND("Poland"),
        PORTUGAL("Portugal"),
        ROMANIA("Romania"),
        RUSSIA("Russia"),
        SAN_MARINO("San Marino"),
        SERBIA("Serbia"),
        SLOVAKIA("Slovakia"),
        SLOVENIA("Slovenia"),
        SPAIN("Spain"),
        SWEDEN("Sweden"),
        SWITZERLAND("Switzerland"),
        UKRAINE("Ukraine"),
        UNITED_KINGDOM("United Kingdom"),
        VATICAN_CITY("Vatican City");

        private final String name;

        CountryEnum(String name) {
            this.name = name;
        }

        public static Optional<CountryEnum> fromName(String name) {
            return Arrays.stream(values())
                    .filter(countryEnum -> countryEnum.name.equalsIgnoreCase(name))
                    .findFirst();
        }

        public String getName() {
            return name;
        }
    }
}