import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.logging.LogManager;

public class Main {
    public static void main(String[] args) throws Exception {
        enableFileLogs();

        // Envio automático de dados da base H2 para outra aplicação
        SocketServer.sendProposalsToSimulate("localhost", 5001);
        System.out.println("Servidor a enviar para a porta 5001...");

        ServerSocket serverSocket = new ServerSocket(5000);
        System.out.println("Servidor à escuta na porta 5000...");

        while (true) {
            Socket socket = serverSocket.accept();
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));

            String pedido = in.readLine();
            if (pedido.equals("GET_ALL_WAITING_FOR_SIMULATION")) {
                String resposta = SocketServer.proposalsToSimulate();
                out.write(resposta);
                out.newLine();
                out.flush();
            } else if (pedido.startsWith("SET_RESULT ")) {
                String[] parts = pedido.substring("SET_RESULT ".length()).split(" ");
                if (parts.length == 2) {
                    String showProposalId = parts[0];
                    boolean result = Boolean.parseBoolean(parts[1]);
                    SocketServer.setResult(showProposalId, result);
                    out.write("Resultado definido para ShowProposal ID: " + showProposalId + " - " + result);
                } else {
                    out.write("Formato inválido. Use: SET_RESULT {id} {true/false}");
                }
                out.newLine();
                out.flush();
            }

            socket.close();
        }
    }

    private static void enableFileLogs() {
        // Este try catch serve para não mostrar alertas desnecessários do jakarta/db.
        try {
            //FileInputStream configFile = new FileInputStream("lumifusion.webServer/src/main/resources/logging.properties");
            InputStream configFile = Main.class.getResourceAsStream("/logging.properties");
            LogManager.getLogManager().readConfiguration(configFile);
        } catch (IOException ex) {
            System.out.println("Erro ao carregar configuração de logging: " + ex.getMessage());
        }
    }
}

