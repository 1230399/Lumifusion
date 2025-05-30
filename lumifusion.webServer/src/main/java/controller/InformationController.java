package controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import mappers.ProposalMapper;
import objects.InboxMessage;
import objects.Proposal;
import objects.Show;
import repository.interfaces.ShowProposalRepository;
import services.JsonGenerator;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

public class InformationController implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
            exchange.sendResponseHeaders(405, -1);
            return;
        }

        List<Show> shows = getShows();
        List<Proposal> proposals = getProposals();
        List<InboxMessage> inbox = getInbox();

        String jsonResponse = JsonGenerator.generateJson(shows, proposals, inbox);

        byte[] responseBytes = jsonResponse.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, responseBytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(responseBytes);
        os.close();
    }

    private List<Show> getShows() {
        List<Show> shows = Arrays.asList(
                new Show("05/25/2025", "São Paulo"),
                new Show("05/30/2025", "Rio de Janeiro"),
                new Show("06/10/2025", "Curitiba"),
                new Show("06/20/2025", "Belo Horizonte"),
                new Show("07/05/2025", "Porto Alegre"),
                new Show("07/15/2025", "Salvador")
        );
        return shows;
    }

    private List<Proposal> getProposals() {
        ShowProposalRepository repository = new repository.ShowProposalRepository();
        //System.out.println(repository.findByCustomerId(LoginController.getCID()).get(0).getShowRequest().getShowRequestIdentifier().toString());
        return ProposalMapper.toList(repository.findByCustomerId(LoginController.getCID()));
    }

    private List<InboxMessage> getInbox() {
        List<InboxMessage> inbox = Arrays.asList(
                new InboxMessage("Welcome! Your account has been activated.",
                        "Welcome to the platform. Your account is now active and you can start managing your shows and proposals."),
                new InboxMessage("Your show in Curitiba is confirmed for June 10th.",
                        "Congratulations! Your show in Curitiba is confirmed for June 10th, 2025. Please check your calendar for details."),
                new InboxMessage("New proposal: Festival in Porto Alegre",
                        "You received a new proposal for a festival in Porto Alegre on July 5th. Review the details in your dashboard."),
                new InboxMessage("Show in Salvador: Action needed",
                        "The event organizer in Salvador is awaiting your confirmation for the July 15th show."),
                new InboxMessage("Weekly Summary",
                        "You had 2 confirmed shows and 3 new proposals this week. Keep the momentum going!")
        );
        return inbox;
    }
}
