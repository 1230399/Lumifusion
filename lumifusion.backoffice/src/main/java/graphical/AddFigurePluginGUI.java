package graphical;

import domain.valueObjects.DSLVersion;
import domain.valueObjects.G4File;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import services.plugins.figureDSLAnalyser.PluginController;
import utils.FileReader;
import utils.NotificationService;

import java.io.File;

public class AddFigurePluginGUI {

    @FXML
    private TextField dslVersionField;
    @FXML
    private TextField grammarPathField;
    @FXML
    private Label dslVersionLabel;
    @FXML
    private Label grammarLabel;

    private final PluginController pluginController = new PluginController();


    @FXML
    private void initialize() {
        setupTooltips();
    }

    private void setupTooltips() {
        Tooltip versionTooltip = new Tooltip("DSL version must match pattern 'DSL version X.Y.Z;'");
        Tooltip.install(dslVersionLabel, versionTooltip);

        Tooltip grammarTooltip = new Tooltip("Select a valid ANTLR grammar (.g4) file");
        Tooltip.install(grammarLabel, grammarTooltip);
    }

    @FXML
    private void handleBrowse() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Grammar File");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Grammar Files", "*.g4")
        );

        File selectedFile = fileChooser.showOpenDialog(grammarLabel.getScene().getWindow());
        if (selectedFile != null) {
            grammarPathField.setText(selectedFile.getAbsolutePath());
        }
    }

    @FXML
    private void handleCreate() {
        try {
            // Validate DSL version
            String dslVersionText = dslVersionField.getText().trim();
            DSLVersion dslVersion = new DSLVersion(dslVersionText);

            // Validate grammar file
            String grammarPath = grammarPathField.getText().trim();
            if (grammarPath.isEmpty()) {
                NotificationService.error("Please select a grammar file");
                return;
            }

            String grammarName = FileReader.readGrammarName(grammarPath);
            String grammarContent = FileReader.readCompleteFile(grammarPath);
            G4File g4File = new G4File(grammarName, grammarContent);

            // Create and save the plugin
            pluginController.createFigurePlugin(dslVersion, g4File);

            NotificationService.info("Plugin created successfully!");
            closeWindow();
        } catch (Exception e) {
            NotificationService.error("Error creating plugin: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        closeWindow();
    }

    private void closeWindow() {
        ((Stage) grammarLabel.getScene().getWindow()).close();

    }


}
