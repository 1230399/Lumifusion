package controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class InformationController implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
            exchange.sendResponseHeaders(405, -1);
            return;
        }

        // Simulação de dados atualizados (em produção, você pode consultar de DB ou gerar dinamicamente)
        String jsonResponse = """
                {
                  "shows": [
                    {"date": "05/25/2025", "city": "São Paulo"},
                    {"date": "05/30/2025", "city": "Rio de Janeiro"},
                    {"date": "06/10/2025", "city": "Curitiba"}
                  ],
                  "proposals": [
                    {
                      "id": 1,
                      "title": "Show in Curitiba",
                      "details": {
                        "location": "Curitiba",
                        "date": "06/10/2025",
                        "payment": "$5000",
                        "notes": "Main stage, rider included"
                      }
                    },
                    {
                      "id": 2,
                      "title": "Show in BH",
                      "details": {
                        "location": "Belo Horizonte",
                        "date": "06/15/2025",
                        "payment": "$7000",
                        "notes": "Private event, sound included"
                      }
                    }
                  ],
                  "inbox": [
                    {
                      "subject": "Welcome! Your account has been activated.",
                      "body": "Welcome to the platform. Your account is now active and you can start managing your shows and proposals."
                    },
                    {
                      "subject": "Your show in Curitiba is confirmed for June 10th.",
                      "body": "Congratulations! Your show in Curitiba is confirmed for June 10th, 2025. Please check your calendar for details."
                    }
                  ]
                }
                """;

        byte[] responseBytes = jsonResponse.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, responseBytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(responseBytes);
        os.close();
    }
}
