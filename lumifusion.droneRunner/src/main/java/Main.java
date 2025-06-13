import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URL;
import java.util.Objects;

public class Main {

    protected static CSVParser csv;

    public static void main(String[] args) throws Exception {
        try {
            InputStream csvStream = Main.class.getResourceAsStream("/drones-movements4.csv");
            if (csvStream == null) {
                throw new FileNotFoundException("Resource '/drone-movements.csv' not found.");
            }
            csv = new CSVParser(csvStream); // Corrigido aqui
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        ServerSocket serverSocket = new ServerSocket(3000);

        while (true) {
            Socket socket = serverSocket.accept();
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));

            String pedido = in.readLine();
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

