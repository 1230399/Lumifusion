package graphical;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class CreateShowRequestGUI {

    @FXML
    private TextField numberOfDronesLabel;

    @FXML
    private DatePicker dateField;

    @FXML
    private TextArea descriptionText;

    @FXML
    private TextField durationLabel;

    @FXML
    private Label vatLabel;

    @FXML
    private TextField latitudeLabel;

    @FXML
    private TextField longitudeLabel;

    @FXML
    private TextField clientMail;

    @FXML
    void handleCancelAction(ActionEvent event) {

    }

    @FXML
    void continueAction(ActionEvent event) {

    }

}
