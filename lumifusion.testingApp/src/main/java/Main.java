import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.logging.LogManager;

/**
 * Main class responsible for starting a socket server to communicate with an external simulator.
 * <p>
 * This server listens on port 5000 for incoming socket connections and processes requests from clients
 * (such as a simulator) to retrieve or update simulation information.
 * <ul>
 *     <li><b>GET_ALL_WAITING_FOR_SIMULATION</b> - Returns information about proposals waiting for simulation.</li>
 *     <li><b>SET_RESULT {id} {true/false}</b> - Sets the simulation result for a given proposal ID.</li>
 * </ul>
 * Logging is configured at startup using a properties file.
 */
public class Main {
    /**
     * Entry point for the server application. Starts the socket server and processes incoming requests.
     *
     * @param args command line arguments (not used)
     * @throws Exception if an error occurs starting the server
     */
    public static void main(String[] args) throws Exception {
        enableFileLogs();
        System.out.println("Testing App Server Started");


        ServerSocket serverSocket = new ServerSocket(5000);

        while (true) {
            Socket socket = serverSocket.accept();
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));

            String pedido = in.readLine();
            if (pedido.equals("GET_ALL_WAITING_FOR_SIMULATION")) {
                String resposta = TestProcessor.proposalsToSimulate();
                out.write(resposta);
                out.newLine();
                out.flush();
            } else if (pedido.startsWith("SET_RESULT ")) {
                String[] parts = pedido.substring("SET_RESULT ".length()).split(" ");
                if (parts.length == 2) {
                    String showProposalId = parts[0];
                    boolean result = Boolean.parseBoolean(parts[1]);
                    TestProcessor.setResult(showProposalId, result);
                    out.write("Result set for ShowProposal ID: " + showProposalId + " - " + result);
                } else {
                    out.write("Invalid format. Use: SET_RESULT {id} {true/false}");
                }
                out.newLine();
                out.flush();
            }

            socket.close();
        }
    }

    /**
     * Configures logging using the logging.properties file located in the resources directory.
     * Suppresses unnecessary warnings from external libraries.
     */
    private static void enableFileLogs() {
        try {
            InputStream configFile = Main.class.getResourceAsStream("/logging.properties");
            LogManager.getLogManager().readConfiguration(configFile);
        } catch (IOException ex) {
            System.out.println("Error loading logging configuration: " + ex.getMessage());
        }
    }
}