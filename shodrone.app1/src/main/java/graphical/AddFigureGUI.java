package graphical;

import domain.catalogue.FigureStyle;
import domain.catalogue.FigureType;
import domainDTO.CategoryDTO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class AddFigureGUI {

    @FXML
    private TextField dslVersionLabel;

    @FXML
    private Label vatLabel1;

    @FXML
    private ComboBox<FigureStyle> styleComboBox;

    @FXML
    private ComboBox<FigureType> typeComboBox;

    @FXML
    private TextField dslCodeLabel;

    @FXML
    private Label zipLabel;

    @FXML
    private TextField durationLabel;

    @FXML
    private Label vatLabel11;

    @FXML
    private Label phoneLabel;

    @FXML
    private Label versionLabel;

    @FXML
    private ChoiceBox<CategoryDTO> categoriesChoiceBox;

    @FXML
    private TextField versionField;

    @FXML
    private Label firstNameLabel;

    @FXML
    private TextArea descriptionLabel;

    @FXML
    void handleCancelAction(ActionEvent event) {

    }

    @FXML
    void handleSaveAction(ActionEvent event) {

    }

}
