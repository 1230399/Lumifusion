package hello2;

import services.WebServer;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.logging.LogManager;

public class HelloWorld {
    public static void main(String[] args) throws IOException {
        enableFileLogs();
        WebServer.start(8080);
    }

    private static void enableFileLogs() {
        // Este try catch serve para não mostrar alertas desnecessários do jakarta/db.
        try {
            FileInputStream configFile = new FileInputStream("lumifusion.webServer/src/main/resources/logging.properties");
            LogManager.getLogManager().readConfiguration(configFile);
        } catch (IOException ex) {
            System.out.println("Erro ao carregar configuração de logging: " + ex.getMessage());
        }
    }
}
