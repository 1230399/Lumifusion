package graphical;

import controller.ShowProposalTemplateController;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.net.URL;
import java.util.ResourceBundle;

public class AddTemplateGUI implements Initializable {

    private final ShowProposalTemplateController controller = new ShowProposalTemplateController();
    @FXML
    private TextField templateNameField;
    @FXML
    private TextField templateDescriptionField;
    @FXML
    private TextField templateLanguageField;
    @FXML
    private TextField contentPathField;
    @FXML
    private TextField grammarPathField;
    @FXML
    private Label templateFileTooltip;
    @FXML
    private Label grammarLabel;


    @FXML
    private void handleCancel() {
        closeWindow();
    }

    private void closeWindow() {
        ((Stage) grammarPathField.getScene().getWindow()).close();

    }

    @FXML
    private void handleCreate() {
        String name = templateNameField.getText();
        String description = templateDescriptionField.getText();
        String language = templateLanguageField.getText();
        String contentPath = contentPathField.getText();
        String grammarPath = grammarPathField.getText();

        controller.createNewTemplate(name, description, language, contentPath, grammarPath);

        closeWindow();
    }

    @FXML
    private void initialize() {
        Tooltip.install(templateFileTooltip, new Tooltip("Select the .txt file containing the show proposal template."));
        Tooltip.install(grammarLabel, new Tooltip("Select the .g4 file containing the grammar rules."));
    }


    @FXML
    private void handleBrowseTemplateFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Template File");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Template files (*.txt)", "*.txt"));

        File file = fileChooser.showOpenDialog(null);
        if (file != null) {
            contentPathField.setText(file.getAbsolutePath());
        }
    }

    @FXML
    private void handleBrowseGrammarFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Grammar File");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Grammar files (*.g4)", "*.g4"));
        File file = fileChooser.showOpenDialog(null);
        if (file != null) {
            grammarPathField.setText(file.getAbsolutePath());
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        initialize();
    }
}
