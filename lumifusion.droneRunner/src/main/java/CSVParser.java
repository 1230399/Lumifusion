import java.io.*;
import java.util.*;

public class CSVParser {
    private List<String[]> data;
    private String[] header;

    public CSVParser(String filePath) throws IOException {
        data = new ArrayList<>();
        loadCSV(new FileReader(filePath));
    }

    // Novo construtor para InputStream
    public CSVParser(InputStream inputStream) throws IOException {
        data = new ArrayList<>();
        loadCSV(new InputStreamReader(inputStream));
    }

    // Alterar para aceitar Reader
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
     * Get number of drones from CSV (number of lines - 1, skipping header)
     * @return number of drones
     */
    public int getNumDrones() {
        return data.size();
    }

    /**
     * Get maximum coordinates from CSV by checking all coordinate values
     * @return maximum coordinate value found
     */
    public int getMaxCoordinates() {
        int maxCoordinate = Integer.MIN_VALUE;

        for (String[] row : data) {
            // Skip the ID column (index 0), start from positions (index 1)
            for (int i = 1; i < row.length; i++) {
                String position = row[i];
                if (position != null && !position.trim().isEmpty()) {
                    // Extract coordinates from format (x,y,z)
                    String coords = position.trim();
                    if (coords.startsWith("(") && coords.endsWith(")")) {
                        coords = coords.substring(1, coords.length() - 1);
                        String[] coordParts = coords.split(",");

                        for (String coord : coordParts) {
                            try {
                                int value = Integer.parseInt(coord.trim());
                                maxCoordinate = Math.max(maxCoordinate, value);
                            } catch (NumberFormatException e) {
                                // Skip invalid coordinates
                            }
                        }
                    }
                }
            }
        }

        return maxCoordinate == Integer.MIN_VALUE ? 0 : (maxCoordinate*2)+1;
    }

    /**
     * Get maximum timesteps from CSV (maximum number of position columns)
     * @return maximum number of timesteps
     */
    public int getMaxTimesteps() {
        int maxTimesteps = 0;

        for (String[] row : data) {
            // Count position columns (total columns - 1 for ID column)
            int timesteps = row.length - 1;
            maxTimesteps = Math.max(maxTimesteps, timesteps);
        }

        return maxTimesteps;
    }

    /**
     * Get drone ID by index from CSV
     * @param index drone index (0-based)
     * @return drone ID as string
     */
    public String getDroneIdByIndex(int index) {
        if (index < 0 || index >= data.size()) {
            throw new IndexOutOfBoundsException("Index out of range: " + index);
        }

        return data.get(index)[0];
    }

    /**
     * Get drone position by index and timestep
     * @param index drone index (0-based)
     * @param timestep timestep index (0-based)
     * @return position as string in format (x,y,z)
     */
    public String getPosition(int index, int timestep) {
        if (index < 0 || index >= data.size()) {
            throw new IndexOutOfBoundsException("Drone index out of range: " + index);
        }

        String[] row = data.get(index);
        int positionColumn = timestep + 1; // +1 because column 0 is ID

        if (positionColumn < 0 || positionColumn >= row.length) {
            throw new IndexOutOfBoundsException("Timestep out of range: " + timestep);
        }

        return row[positionColumn];
    }
}