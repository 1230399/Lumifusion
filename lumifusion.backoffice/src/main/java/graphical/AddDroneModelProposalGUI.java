package graphical;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class AddDroneModelProposalGUI {

    @FXML
    private TableColumn<?, ?> modelColumn;

    @FXML
    private TableColumn<?, ?> quantityColumn;

    @FXML
    private Label tableTooltip;

    @FXML
    private Label modelTooltip;

    @FXML
    private TextField quantityLabel;

    @FXML
    private Label quantityTooltip;

    @FXML
    private Button addBtn;

    @FXML
    private ComboBox<?> modelComboBox;

    @FXML
    private TableView<?> resultsTable;

    @FXML
    void handleCancelAction(ActionEvent event) {

    }

    @FXML
    void handleSaveAction(ActionEvent event) {

    }

    @FXML
    void handleAddBtn(ActionEvent event) {

    }

}
