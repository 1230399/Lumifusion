package controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import domain.representative.Representative;
import domain.users.Role;
import domain.valueObjects.Email;
import graphical.master.GlobalGUIController;
import repository.interfaces.CustomerRepository;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class LoginController implements HttpHandler {
    private static Long userId;
    private static Long customerId;

    private static final Map<String, Long> sessions = new ConcurrentHashMap<>();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            exchange.sendResponseHeaders(405, -1); // Method Not Allowed
            return;
        }

        InputStream is = exchange.getRequestBody();
        String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);

        String username = extractValue(body, "username");
        String password = extractValue(body, "password");

        //System.out.println("Request body: " + body);

        AuthController authController = GlobalGUIController.getAuthController();
        boolean isValid = false;
        if (authController.login(new Email(username), password)) {
            try {
                //System.out.println("Customer ID: " + customerId);
                //System.out.println("User ID: " + userId);

                for (Role a : authController.getCurrentUser().getRoles()) {
                    if (a.equals(Role.CUSTOMER)) {
                        isValid = true;
                        CustomerRepository customerRepository = new repository.CustomerRepository();
                        Representative x = customerRepository.findRepresentativeByEmail(authController.getCurrentUser().getEmail().getEmail());
                        userId = x.getInternID();
                        customerId = customerRepository.getAssociatedCustomer(x.getInternID()).getInternID();
                        break;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        //boolean isValid = "admin@shodrone.com".equals(username) && "AdminPass123!".equals(password);

        if (isValid) {
            // Gerar token de sessão
            String sessionToken = UUID.randomUUID().toString();
            sessions.put(sessionToken, userId);

            String success = "{\"status\":\"ok\"}";
            byte[] response = success.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            // Definir cookie de sessão
            exchange.getResponseHeaders().add("Set-Cookie", "SESSIONID=" + sessionToken + "; HttpOnly; Path=/");
            exchange.sendResponseHeaders(200, response.length);
            OutputStream os = exchange.getResponseBody();
            os.write(response);
            os.close();
        } else {
            authController.logout();
            customerId = null;
            userId = null;
            String fail = "{\"status\":\"unauthorized\"}";
            byte[] response = fail.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(401, response.length);
            OutputStream os = exchange.getResponseBody();
            os.write(response);
            os.close();
        }
    }

    // Método utilitário para obter userId a partir do cookie de sessão
    public static Long getUserIdFromSession(HttpExchange exchange) {
        String cookie = exchange.getRequestHeaders().getFirst("Cookie");
        if (cookie != null) {
            for (String part : cookie.split(";")) {
                String[] kv = part.trim().split("=", 2);
                if (kv.length == 2 && kv[0].equals("SESSIONID")) {
                    return sessions.get(kv[1]);
                }
            }
        }
        return null;
    }

    // Opcional: método para terminar sessão (logout)
    public static void removeSession(HttpExchange exchange) {
        String cookie = exchange.getRequestHeaders().getFirst("Cookie");
        if (cookie != null) {
            for (String part : cookie.split(";")) {
                String[] kv = part.trim().split("=", 2);
                if (kv.length == 2 && kv[0].equals("SESSIONID")) {
                    sessions.remove(kv[1]);
                }
            }
        }
    }

    public static Long getUID() {
        return userId;
    }

    public static Long getCID() {
        return customerId;
    }

    private String extractValue(String json, String key) {
        String search = "\"" + key + "\":\"";
        int start = json.indexOf(search);
        if (start == -1) return null;

        start += search.length();
        int end = json.indexOf("\"", start);
        if (end == -1) return null;

        return json.substring(start, end);
    }
}
