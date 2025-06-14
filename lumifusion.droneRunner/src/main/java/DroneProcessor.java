/**
 * Utility class for processing drone data from the CSV file, using the Main.csv instance.
 * Provides static methods to access drone information for socket commands.
 */
public class DroneProcessor {

    /**
     * Gets the number of drones from the parsed CSV data.
     *
     * @return the number of drones as a String
     */
    public static String getNumberDrones() {
        return String.valueOf(Main.csv.getNumDrones());
    }

    /**
     * Gets the maximum coordinate value (calculated as (max*2) + 1) from the CSV data.
     *
     * @return the maximum coordinate value as a String
     */
    public static String getMaxCoordinates() {
        return String.valueOf(Main.csv.getMaxCoordinates());
    }

    /**
     * Gets the maximum number of timesteps (columns - 1) from the CSV data.
     *
     * @return the maximum number of timesteps as a String
     */
    public static String getMaxTimesteps() {
        return String.valueOf(Main.csv.getMaxTimesteps());
    }

    /**
     * Gets the drone ID by its index.
     *
     * @param index the index of the drone (0-based)
     * @return the drone ID as a String
     */
    public static String getIDByIndex(int index) {
        return String.valueOf(Main.csv.getDroneIdByIndex(index));
    }

    /**
     * Gets the position of a drone by its index and timestep.
     *
     * @param index    the index of the drone (0-based)
     * @param timestep the timestep index (0-based)
     * @return the position as a String in the format (x,y,z)
     */
    public static String getPositionByIndexAndTime(int index, int timestep) {
        return String.valueOf(Main.csv.getPosition(index, timestep));
    }
}