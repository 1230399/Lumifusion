package controller;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import mappers.ProposalMapper;
import mappers.ShowMapper;
import objects.InboxMessage;
import objects.Proposal;
import objects.Show;
import services.JsonGenerator;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class InformationController implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // Verificar sessão
        Long userId = LoginController.getUserIdFromSession(exchange);
        if (userId == null) {
            exchange.sendResponseHeaders(401, -1);
            return;
        }

        if (exchange.getRequestMethod().equalsIgnoreCase("GET")) {
            List<Show> shows = getShows();
            List<InboxMessage> inbox = getInbox();
            List<Proposal> proposals = getProposals();

            String jsonResponse = JsonGenerator.generateJson(shows, proposals, inbox);

            byte[] responseBytes = jsonResponse.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, responseBytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(responseBytes);
            os.close();
            return;
        }

        // Handle POST for accepting/rejecting proposals
        if (exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            InputStream is = exchange.getRequestBody();
            String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            Gson gson = new Gson();
            Map<String, Object> req = gson.fromJson(body, Map.class);
            String action = (String) req.get("action");

            if ("accept".equals(action)) {
                // Find proposal by id
                Double proposalIdDouble = (Double) req.get("proposalId");
                long proposalId = proposalIdDouble.longValue();

                Proposal proposal = findProposalById(proposalId);
                boolean ok = false;
                if (proposal != null) {
                    ok = acceptProposal(proposal);
                }
                String resp = ok ? "{\"success\":true}" : "{\"success\":false,\"message\":\"Could not accept proposal\"}";
                byte[] response = resp.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, response.length);
                OutputStream os = exchange.getResponseBody();
                os.write(response);
                os.close();
                return;
            }
            if ("reject".equals(action)) {
                Double proposalIdDouble = (Double) req.get("proposalId");
                long proposalId = proposalIdDouble.longValue();
                String reason = req.get("reason") != null ? req.get("reason").toString() : "";

                Proposal proposal = findProposalById(proposalId);
                boolean ok = false;
                if (proposal != null) {
                    ok = rejectProposal(proposal, reason);
                }
                String resp = ok ? "{\"success\":true}" : "{\"success\":false,\"message\":\"Could not reject proposal\"}";
                byte[] response = resp.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, response.length);
                OutputStream os = exchange.getResponseBody();
                os.write(response);
                os.close();
                return;
            }
            // Unknown action
            exchange.sendResponseHeaders(400, -1);
            return;
        }

        // Method not allowed
        exchange.sendResponseHeaders(405, -1);
    }

    private List<Show> getShows() {
        ShowProposalController controller = new ShowProposalController();
        return ShowMapper.toList(controller.getClientShowsAccepted(LoginController.getCID()));
    }

    private List<Proposal> getProposals() {
        ShowProposalController controller = new ShowProposalController();
        return ProposalMapper.toList(controller.getClientShowsWaitingForAnswer(LoginController.getCID()));
    }

    private List<InboxMessage> getInbox() {
        return new ArrayList<>();
    }

    private boolean acceptProposal(Proposal proposal) {
        ShowProposalController controller = new ShowProposalController();
        return controller.approveProposalByCustomer(proposal.proposalId);
    }

    private boolean rejectProposal(Proposal proposal, String reason) {
        ShowProposalController controller = new ShowProposalController();
        return controller.rejectProposalByCustomer(proposal.proposalId, reason);
    }

    private Proposal findProposalById(long proposalId) {
        List<Proposal> proposals = getProposals();
        for (Proposal p : proposals) {
            if (p.proposalId != null && p.proposalId == proposalId) {
                return p;
            }
        }
        return null;
    }
}
