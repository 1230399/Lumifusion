import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Main class for the drone server application.
 * <p>
 * This server loads drone data from a CSV resource and listens for socket connections
 * to process command requests from a simulator or other clients.
 * <p>
 * It communicates with the simulator by receiving commands via TCP sockets and responding
 * with the requested drone data (ID, positions ...).
 * <p>
 * Supported commands:
 * - GET_NUM_DRONES
 * - GET_MAX_COORDINATES
 * - GET_MAX_TIMESTEPS
 * - GET_DRONE_ID_BY_INDEX {index}
 * - GET_POSITION_BY_INDEX_AND_TIMESTEP {index} {timestep}
 * <p>
 * The server acts as a bridge between the drone data and the simulator, providing
 * the necessary information for the simulation in real time.
 */
public class Main {

    /**
     * Static instance of CSVParser holding the drone data.
     */
    protected static CSVParser csv;

    /**
     * Main entry point.
     * Loads the CSV resource with drone movement data and starts a socket server on port 3000.
     * <p>
     * The server waits for requests from the simulator, processes the command,
     * obtains the required data, and replies via the same socket connection.
     *
     * @param args command-line arguments (not used)
     * @throws Exception if initialization or server socket fails
     */
    public static void main(String[] args) throws Exception {
        System.out.println("Drone Runner Server Started");
        try {
            // Load drone-movements2.csv as a resource from the classpath
            InputStream csvStream = Main.class.getResourceAsStream("/drone-movements.csv");
            if (csvStream == null) {
                throw new FileNotFoundException("CSV file not found");
            }
            csv = new CSVParser(csvStream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        ServerSocket serverSocket = new ServerSocket(3000);

        while (true) {
            Socket socket = serverSocket.accept();
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));

            String pedido = in.readLine();

            // Handle incoming commands and write responses
            if (pedido.equals("GET_NUM_DRONES")) {
                String drones = DroneProcessor.getNumberDrones();
                out.write(drones);
                out.newLine();
                out.flush();
            } else if (pedido.startsWith("GET_MAX_COORDINATES")) {
                String coordinates = DroneProcessor.getMaxCoordinates();
                out.write(coordinates);
                out.newLine();
                out.flush();
            } else if (pedido.startsWith("GET_MAX_TIMESTEPS")) {
                String times = DroneProcessor.getMaxTimesteps();
                out.write(times);
                out.newLine();
                out.flush();
            } else if (pedido.startsWith("GET_DRONE_ID_BY_INDEX ")) {
                String indexStr = pedido.substring("GET_DRONE_ID_BY_INDEX ".length()).trim();
                int index = Integer.parseInt(indexStr);
                String id = DroneProcessor.getIDByIndex(index);
                out.write(id);
                out.newLine();
                out.flush();
            } else if (pedido.startsWith("GET_POSITION_BY_INDEX_AND_TIMESTEP ")) {
                String parametros = pedido.substring("GET_POSITION_BY_INDEX_AND_TIMESTEP ".length()).trim();
                String[] parts = parametros.split(" ");
                int index = Integer.parseInt(parts[0]);
                int timestep = Integer.parseInt(parts[1]);
                String position = DroneProcessor.getPositionByIndexAndTime(index, timestep);
                out.write(position);
                out.newLine();
                out.flush();
            }

            socket.close();
        }
    }
}