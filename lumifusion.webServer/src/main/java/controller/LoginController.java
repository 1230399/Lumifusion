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

/**
 * LoginController handles HTTP authentication requests and manages user sessions.
 * This class implements HttpHandler to process login requests and maintain session state
 * for authenticated users.
 */
public class LoginController implements HttpHandler {
    /** The ID of the currently logged-in user */
    private static Long userId;
    /** The ID of the current customer */
    private static Long customerId;

    /** Thread-safe map to store active user sessions */
    private static final Map<String, Long> sessions = new ConcurrentHashMap<>();

    /**
     * Handles incoming HTTP requests for login.
     * Processes POST requests with username and password credentials,
     * validates them, and creates a session if authentication is successful.
     *
     * @param exchange the HTTP exchange containing the request and response
     * @throws IOException if an I/O error occurs while handling the request
     */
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

    /**
     * Extracts a value from the request body string based on a key.
     * 
     * @param body the request body string
     * @param key the key to search for in the body
     * @return the value associated with the key, or null if not found
     */
    private String extractValue(String body, String key) {
        String search = "\"" + key + "\":\"";
        int start = body.indexOf(search);
        if (start == -1) return null;

        start += search.length();
        int end = body.indexOf("\"", start);
        if (end == -1) return null;

        return body.substring(start, end);
    }
}
