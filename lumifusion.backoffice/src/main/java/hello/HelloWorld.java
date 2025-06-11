package hello;

import graphical.master.FileLocs;
import graphical.master.GlobalGUIController;
import javafx.application.Application;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import utils.NotificationService;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;
import java.util.logging.LogManager;

public class HelloWorld extends Application {
    public static void main(String[] args) {
        enableFileLogs();
        BootstrapData.initialize();
        launch();
    }

    private static void enableFileLogs() {
        // Este try catch serve para não mostrar alertas desnecessários do jakarta/db.
        try {
            InputStream configFile = HelloWorld.class.getResourceAsStream("/logging.properties");
            //FileInputStream configFile = new FileInputStream("lumifusion.backoffice/src/main/resources/logging.properties");
            LogManager.getLogManager().readConfiguration(configFile);
        } catch (IOException ex) {
            NotificationService.error("Erro ao carregar configuração de logging: " + ex.getMessage());
        }
    }

    @Override
    public void start(Stage stage) throws IOException {
        GlobalGUIController.setStage(stage, false);

        Image icon = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/GUI/icons/Prancheta 8.png")));
        stage.getIcons().add(icon);

        GlobalGUIController.changeScene(FileLocs.LOGIN);

        stage.setTitle("LUMIFUSION");
        stage.show();
    }
}