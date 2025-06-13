package services;

import com.sun.net.httpserver.HttpsConfigurator;
import com.sun.net.httpserver.HttpsParameters;
import com.sun.net.httpserver.HttpsServer;
import controller.InformationController;
import controller.LoginController;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLEngine;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.security.KeyStore;

/**
 * WebServer class responsible for setting up and managing the HTTPS server.
 * This class handles the SSL configuration and context setup for secure communication.
 */
public class WebServer {
    /**
     * Starts the HTTPS server on the specified port.
     *
     * @param port The port number on which the server will listen
     * @throws IOException If there is an error initializing the server or reading SSL certificates
     */
    public static void start(int port) throws IOException {
        // --- HTTPS CONFIG START ---
        // Caminho para o keystore e password
        InputStream keystoreStream = WebServer.class.getResourceAsStream("/META-INF/lumifusion.jks");
        if (keystoreStream == null) {
            throw new FileNotFoundException("lumifusion.jks não encontrado dentro do JAR!");
        }
        char[] keystorePassword = "fourcorp".toCharArray(); // Troque para a sua password

        try {
            // Carregar o keystore
            KeyStore ks = KeyStore.getInstance("JKS");
            ks.load(keystoreStream, keystorePassword);

            // Inicializar KeyManagerFactory
            KeyManagerFactory kmf = KeyManagerFactory.getInstance("SunX509");
            kmf.init(ks, keystorePassword);

            // Inicializar SSLContext
            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(kmf.getKeyManagers(), null, null);

            // Criar HttpsServer
            HttpsServer server = HttpsServer.create(new InetSocketAddress(port), 0);
            server.setHttpsConfigurator(new HttpsConfigurator(sslContext) {
                public void configure(HttpsParameters params) {
                    try {
                        SSLContext c = getSSLContext();
                        SSLEngine engine = c.createSSLEngine();
                        params.setNeedClientAuth(false);
                        params.setCipherSuites(engine.getEnabledCipherSuites());
                        params.setProtocols(engine.getEnabledProtocols());
                        params.setSSLParameters(c.getDefaultSSLParameters());
                    } catch (Exception ex) {
                        throw new RuntimeException(ex);
                    }
                }
            });

            // --- CONTEXTS ---
            server.createContext("/", exchange -> {
                String path = exchange.getRequestURI().getPath();
                if (path.equals("/")) path = "/index.html";

                // Corrige o caminho para acesso dentro do JAR
                InputStream resource = WebServer.class.getResourceAsStream("/publicWeb" + path);

                if (resource == null) {
                    exchange.sendResponseHeaders(404, -1);
                    exchange.close();
                    return;
                }

                byte[] bytes = resource.readAllBytes();
                String contentType = guessContentType(path);
                exchange.getResponseHeaders().set("Content-Type", contentType);
                exchange.sendResponseHeaders(200, bytes.length);
                OutputStream os = exchange.getResponseBody();
                os.write(bytes);
                os.close();
            });

            server.createContext("/api/login", new LoginController());
            server.createContext("/api/data", new InformationController());

            server.setExecutor(null); // default
            server.start();
            System.out.println("Servidor HTTPS iniciado em https://localhost:" + port);
        } catch (Exception e) {
            System.err.println("Erro ao iniciar HTTPS: " + e.getMessage());
            e.printStackTrace();
        }
        // --- HTTPS CONFIG END ---
    }

    private static String guessContentType(String path) {
        if (path.endsWith(".html")) return "text/html";
        if (path.endsWith(".css")) return "text/css";
        if (path.endsWith(".js")) return "application/javascript";
        if (path.endsWith(".png")) return "image/png";
        return "application/octet-stream";
    }
}
