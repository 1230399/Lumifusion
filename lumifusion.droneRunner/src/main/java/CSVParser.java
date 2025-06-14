import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * CSVParser parses drone coordinate CSV files where:
 * - The first column is the drone ID.
 * - The following columns are positions in the format (x,y,z), separated by semicolon (;)
 */
public class CSVParser {
    private final List<String[]> data;
    private String[] header;

    /**
     * Constructs the parser from a file path.
     */
    public CSVParser(String filePath) throws IOException {
        data = new ArrayList<>();
        loadCSV(new FileReader(filePath));
    }

    /**
     * Constructs the parser from an InputStream.
     */
    public CSVParser(InputStream inputStream) throws IOException {
        data = new ArrayList<>();
        loadCSV(new InputStreamReader(inputStream));
    }

    /**
     * Loads the CSV from any Reader. Used internally.
     */
    private void loadCSV(Reader reader) throws IOException {
        try (BufferedReader br = new BufferedReader(reader)) {
            String line;
            boolean isFirstLine = true;

            while ((line = br.readLine()) != null) {
                String[] parts = line.split(";");
                if (isFirstLine) {
                    header = parts;
                    isFirstLine = false;
                } else {
                    data.add(parts);
                }
            }
        }
    }

    /**
     * @return number of drones (rows - header)
     */
    public int getNumDrones() {
        return data.size();
    }

    /**
     * @return maximum coordinate value found in all positions, in all drones
     * (returns 0 if not found; result is (max*2)+1)
     */
    public int getMaxCoordinates() {
        int maxCoordinate = Integer.MIN_VALUE;

        for (String[] row : data) {
            for (int i = 1; i < row.length; i++) { // skip ID
                String position = row[i];
                if (position != null && !position.trim().isEmpty()) {
                    String coords = position.trim();
                    if (coords.startsWith("(") && coords.endsWith(")")) {
                        coords = coords.substring(1, coords.length() - 1);
                        String[] coordParts = coords.split(",");
                        for (String coord : coordParts) {
                            try {
                                int value = Integer.parseInt(coord.trim());
                                maxCoordinate = Math.max(maxCoordinate, value);
                            } catch (NumberFormatException ignored) {
                                // skip invalid coordinates
                            }
                        }
                    }
                }
            }
        }

        return maxCoordinate == Integer.MIN_VALUE ? 0 : (maxCoordinate * 2) + 1;
    }

    /**
     * @return maximum number of timesteps for drones (max columns - 1 for ID)
     */
    public int getMaxTimesteps() {
        int maxTimesteps = 0;
        for (String[] row : data) {
            int timesteps = row.length - 1;
            maxTimesteps = Math.max(maxTimesteps, timesteps);
        }
        return maxTimesteps;
    }

    /**
     * @param index drone index (0-based)
     * @return drone ID at given index
     */
    public String getDroneIdByIndex(int index) {
        if (index < 0 || index >= data.size()) {
            throw new IndexOutOfBoundsException("Index out of range: " + index);
        }
        return data.get(index)[0];
    }

    /**
     * @param index    drone index (0-based)
     * @param timestep timestep index (0-based)
     * @return position as (x,y,z)
     */
    public String getPosition(int index, int timestep) {
        if (index < 0 || index >= data.size()) {
            throw new IndexOutOfBoundsException("Drone index out of range: " + index);
        }
        String[] row = data.get(index);
        int positionColumn = timestep + 1; // +1 because first column is ID
        if (positionColumn < 0 || positionColumn >= row.length) {
            throw new IndexOutOfBoundsException("Timestep out of range: " + timestep);
        }
        return row[positionColumn];
    }
}