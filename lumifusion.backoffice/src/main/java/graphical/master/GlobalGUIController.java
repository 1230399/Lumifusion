package graphical.master;

import controller.AuthController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public abstract class GlobalGUIController {
    private static Stage stage;
    private static final AuthController authController = new AuthController();

    //private static Scene currentScene;

    public static void setStage(Stage stage, boolean isResizable) {
        GlobalGUIController.stage = stage;
        stage.setResizable(isResizable);
    }

    /*
        public static Scene loadScene(String fxmlPath) throws IOException {
            FXMLLoader loader = new FXMLLoader(GlobalGUIController.class.getResource(fxmlPath));
            Parent root = loader.load();
            return new Scene(root);
        }


        public static void changeScene(String fxmlPath) throws IOException {
            Scene scene = loadScene(fxmlPath);
            currentScene = scene;
            stage.setScene(scene);
            stage.setOnShown(e -> centerStageOnScreen());
        }


        public static void changeScene(String fxmlPath, double width, double height) throws IOException {
            FXMLLoader loader = new FXMLLoader(GlobalGUIController.class.getResource(fxmlPath));
            Parent root = loader.load();
            Scene scene = new Scene(root, width, height);
            //currentScene = scene;
            stage.setScene(scene);
        }
    */
    public static void changeScene(FileLocs loc) throws IOException {
        FXMLLoader loader = new FXMLLoader(GlobalGUIController.class.getResource(loc.getPath()));
        Parent root = loader.load();
        Scene scene = new Scene(root, loc.getI1(), loc.getI2());
        //currentScene = scene;
        stage.setScene(scene);
    }

    public static FXMLLoader openNewScene(FileLocs loc, String title) throws IOException {
        FXMLLoader loader = new FXMLLoader(GlobalGUIController.class.getResource(loc.getPath()));
        Parent root = loader.load();
        Stage stage = new Stage();
        stage.setTitle(title);
        stage.setScene(new Scene(root, loc.getI1(), loc.getI2()));
        Image icon = new Image(Objects.requireNonNull(GlobalGUIController.class.getResourceAsStream("/GUI/icons/Prancheta 8.png")));
        stage.getIcons().add(icon);
        stage.setResizable(false);
        stage.showAndWait();
        return loader;
    }

    public static void setTitle(String title) {
        if (stage != null) {
            stage.setTitle(title);
        }
    }

    public static AuthController getAuthController() {
        return authController;
    }
}