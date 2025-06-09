package objects;

/**
 * Show class representing a drone show event.
 * This class encapsulates the basic information about a show, including its date and location.
 */
public class Show {
    /**
     * The date when the show is scheduled to take place
     */
    public String date;

    /**
     * The city where the show will be performed
     */
    public String city;

    /**
     * Constructs a new Show instance with the specified date and city.
     *
     * @param date The date of the show
     * @param city The city where the show will take place
     */
    public Show(String date, String city) {
        this.date = date;
        this.city = city;
    }
}