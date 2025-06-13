import controller.ShowProposalController;
import domainDTO.ShowProposalDTO;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.util.List;

public class SocketServer {
    static String proposalsToSimulate() {
        try {
            List<ShowProposalDTO> showsTosimulate = new ShowProposalController().getProposalsToSimulate();

            if (showsTosimulate.isEmpty()) {
                return "No hay proposals to simulate";
            }

            ShowProposalDTO showProposal = showsTosimulate.get(0);
            return showProposal.showProposalIdentifier + " - " + showProposal.showProposalId;
        } catch (Exception e) {
            e.printStackTrace();
            return "Erro ao buscar propostas: " + e.getMessage();
        }
    }

    static void setResult(String showProposalId, boolean result) {
        try {
            Long id = Long.parseLong(showProposalId);
            ShowProposalController showProposalController = new ShowProposalController();
            showProposalController.simulationApproved(id, result);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String sendData(String host, int porta, String mensagem) {
        try {
            Socket socket = new Socket(host, porta);
            BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            out.write(mensagem);
            out.newLine();
            out.flush();

            String resposta = in.readLine();
            socket.close();

            return resposta;
        } catch (Exception e) {
            e.printStackTrace();
            return "Erro: " + e.getMessage();
        }
    }

    public static void sendProposalsToSimulate(String host, int porta) {
        try {
            String propostas = SocketServer.proposalsToSimulate();
            String resposta = sendData(host, porta, "SEND_PROPOSALS:" + propostas);
            System.out.println("Resposta da outra aplicação: " + resposta);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Erro ao enviar propostas: " + e.getMessage());
        }
    }
}
