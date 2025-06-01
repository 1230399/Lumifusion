package controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import mappers.ProposalMapper;
import mappers.ShowMapper;
import objects.InboxMessage;
import objects.Proposal;
import objects.Show;
import repository.interfaces.ShowProposalRepository;
import services.JsonGenerator;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class InformationController implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
            exchange.sendResponseHeaders(405, -1);
            return;
        }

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
    }

    private List<Show> getShows() {
        ShowProposalRepository repository = new repository.ShowProposalRepository();
        return ShowMapper.toList(repository.findByCustomerIdInProduction(LoginController.getCID()));
    }

    private List<Proposal> getProposals() {
        ShowProposalRepository repository2 = new repository.ShowProposalRepository();
        return ProposalMapper.toList(repository2.findByCustomerIdAndWaitingForAnswer(LoginController.getCID()));
    }

    private List<InboxMessage> getInbox() {
        return new ArrayList<>();
    }
}
