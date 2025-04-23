package domain.valueObjects;

import jakarta.persistence.Embeddable;

@Embeddable
public class PhoneNumber {
    private int number;
//incluir indicativo do país talvez?
    public PhoneNumber() {
    }

    public PhoneNumber(int number) {
        this.number = number;
    }
}
