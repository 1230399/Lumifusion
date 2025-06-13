public class DroneProcessor {
    public static String getNumberDrones() {
        return String.valueOf(Main.csv.getNumDrones());
    }

    public static String getMaxCoordinates() {
        return String.valueOf(Main.csv.getMaxCoordinates());
    }

    public static String getMaxTimesteps() {
        return String.valueOf(Main.csv.getMaxTimesteps());
    }

    public static String getIDByIndex(int index) {
        return String.valueOf(Main.csv.getDroneIdByIndex(index));
    }

    public static String getPositionByIndexAndTime(int index, int timestep) {
        return String.valueOf(Main.csv.getPosition(index, timestep));
    }
}
