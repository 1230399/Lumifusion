package graphical;

import domain.showProposal.ShowDSL;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;
import utils.NotificationService;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class ExportDSLGUI implements Initializable {

    @FXML
    private TextField directoryField;

    @FXML
    private TextField fileNameField;

    @FXML
    private Button browseBtn;

    @FXML
    private Button cancelBtn;

    @FXML
    private Button exportBtn;

    private static ShowDSL showDSL;
    private File selectedDirectory;

    public static void setShowDSL(ShowDSL dsl) {
        showDSL = dsl;
    }

    @FXML
    void handleBrowseAction(ActionEvent event) {
        DirectoryChooser directoryChooser = new DirectoryChooser();
        directoryChooser.setTitle("Select Export Directory");

        // Set initial directory to user's home directory
        directoryChooser.setInitialDirectory(new File(System.getProperty("user.home")));

        Stage stage = (Stage) browseBtn.getScene().getWindow();
        selectedDirectory = directoryChooser.showDialog(stage);

        if (selectedDirectory != null) {
            directoryField.setText(selectedDirectory.getAbsolutePath());
            exportBtn.setDisable(false);
        }
    }

    @FXML
    void handleExportAction(ActionEvent event) {
        if (selectedDirectory == null) {
            NotificationService.warning("Please select a directory first.");
            return;
        }

        String fileName = fileNameField.getText().trim();
        if (fileName.isEmpty()) {
            NotificationService.warning("Please enter a file name.");
            return;
        }

        // Ensure the file has .txt extension
        if (!fileName.toLowerCase().endsWith(".txt")) {
            fileName += ".txt";
        }

        try {
            File exportFile = new File(selectedDirectory, fileName);
            String dslContent = generateDSLContent(showDSL);

            try (FileWriter writer = new FileWriter(exportFile)) {
                writer.write(dslContent);
            }

            NotificationService.info("DSL exported successfully to: " + exportFile.getAbsolutePath());
            handleCancelAction(event);

        } catch (IOException e) {
            NotificationService.error("Error exporting DSL file: " + e.getMessage());
        }
    }

    @FXML
    void handleCancelAction(ActionEvent event) {
        Stage stage = (Stage) cancelBtn.getScene().getWindow();
        stage.close();
    }

    /**
     * Generates the DSL content from the ShowDSL object
     * @param showDSL The ShowDSL object containing the DSL code and version
     * @return The formatted DSL content as a string
     */
    private String generateDSLContent(ShowDSL showDSL) {
        if (showDSL == null) {
            return "// No DSL data available";
        }

        StringBuilder content = new StringBuilder();

        // Add header with version information
        content.append("// Show DSL Export\n");
        content.append("// Generated on: ").append(java.time.LocalDateTime.now()).append("\n");

        if (showDSL.getDslVersion() != null) {
            content.append("// DSL Version: ").append(showDSL.getDslVersion().toString()).append("\n");
        }

        content.append("\n");

        // Add the actual DSL code
        if (showDSL.getDslCode() != null) {
            content.append(showDSL.getDslCode().toString());
        } else {
            content.append("// No DSL code available");
        }

        return content.toString();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Set default file name
        fileNameField.setText("show-dsl.txt");

        // Disable export button initially
        exportBtn.setDisable(true);

        // Add tooltip or help text
        fileNameField.setPromptText("Enter file name (e.g., show-dsl.txt)");
        directoryField.setPromptText("Click Browse to select export directory");

        // Validate ShowDSL data
        if (showDSL == null) {
            NotificationService.warning("No DSL data available for export.");
            exportBtn.setDisable(true);
        }
    }
}