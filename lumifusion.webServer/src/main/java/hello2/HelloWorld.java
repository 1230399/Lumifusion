package hello2;

import services.WebServer;

import java.io.IOException;
import java.io.InputStream;
import java.util.logging.LogManager;

/**
 * HelloWorld class serves as the entry point for the web server application.
 * This class initializes logging configuration and starts the web server.
 */
public class HelloWorld {
    /**
     * The main method that starts the application.
     * Initializes logging and starts the web server on port 8080.
     *
     * @param args command line arguments (not used)
     * @throws IOException if there is an error starting the server
     */
    public static void main(String[] args) throws IOException {
        enableFileLogs();
        WebServer.start(8080);
    }

    /**
     * Configures file-based logging for the application.
     * Loads logging configuration from a properties file.
     */
    private static void enableFileLogs() {
        // Este try catch serve para não mostrar alertas desnecessários do jakarta/db.
        try {
            //FileInputStream configFile = new FileInputStream("lumifusion.webServer/src/main/resources/logging.properties");
            InputStream configFile = HelloWorld.class.getResourceAsStream("/logging.properties");
            LogManager.getLogManager().readConfiguration(configFile);
        } catch (IOException ex) {
            System.out.println("Erro ao carregar configuração de logging: " + ex.getMessage());
        }
    }
}
