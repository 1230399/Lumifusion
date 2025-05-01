package hello;

import gui.MenuUI;
import gui.master.FileLocs;
import gui.master.GlobalGUIController;
import javafx.application.Application;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import utils.NotificationService;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Objects;
import java.util.logging.LogManager;

public class HelloWorld extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        GlobalGUIController.setStage(stage, false);

        Image icon = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/GUI/icons/Prancheta 8.png")));
        stage.getIcons().add(icon);

        GlobalGUIController.changeScene(FileLocs.LOGIN);

        stage.setTitle("LUMIFUSION");
        stage.show();
    }

    public static void main(String[] args) {
        enableFileLogs();
        BootstrapData.initialize();
        //launch();
        MenuUI menuUI = new MenuUI();
        menuUI.run();
    }

    private static void enableFileLogs() {
        // Este try catch serve para não mostrar alertas desnecessários do jakarta/db.
        try {
            FileInputStream configFile = new FileInputStream("shodrone.app1/src/main/resources/logging.properties");
            LogManager.getLogManager().readConfiguration(configFile);
        } catch (IOException ex) {
            NotificationService.error("Erro ao carregar configuração de logging: " + ex.getMessage());
        }
    }
}