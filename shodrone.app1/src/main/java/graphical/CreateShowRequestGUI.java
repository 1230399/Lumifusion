package graphical;

import controller.ShowRequestController;
import domain.showRequest.Status;
import domainDTO.ShowRequestDTO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import repository.CustomerRepository;
import repository.ShowRequestRepository;
import utils.NotificationService;

import java.time.LocalDate;
import java.time.LocalTime;

public class CreateShowRequestGUI {

    @FXML private TextField numberOfDronesLabel;
    @FXML private DatePicker dateField;
    @FXML private TextField timeField;
    @FXML private TextArea descriptionText;
    @FXML private TextField durationLabel;
    @FXML private TextField vatLabel;
    @FXML private TextField latitudeLabel;
    @FXML private TextField longitudeLabel;
    @FXML private CheckBox hasNewFigureCheckBox;
    @FXML private CheckBox figureExclusiveCheckBox;
    @FXML private TextField exclusivityDurationField;
    @FXML private TextArea newFigureDescriptionField;

    private ShowRequestController showRequestController;

    public void initialize() {
        showRequestController = new ShowRequestController();
        updateNewFigureFields();
        updateExclusivityField();

        // Listener para hasNewFigureCheckBox
        hasNewFigureCheckBox.selectedProperty().addListener((obs, wasSelected, isNowSelected) -> {
            updateNewFigureFields();
        });

        // Listener para figureExclusiveCheckBox
        figureExclusiveCheckBox.selectedProperty().addListener((obs, wasSelected, isNowSelected) -> {
            updateExclusivityField();
        });
    }

    private void updateNewFigureFields() {
        boolean enabled = hasNewFigureCheckBox.isSelected();
        figureExclusiveCheckBox.setDisable(!enabled);
        exclusivityDurationField.setDisable(!enabled || !figureExclusiveCheckBox.isSelected());
        newFigureDescriptionField.setDisable(!enabled);
    }

    private void updateExclusivityField() {
        boolean exclusiveChecked = figureExclusiveCheckBox.isSelected();
        exclusivityDurationField.setDisable(!exclusiveChecked || !hasNewFigureCheckBox.isSelected());
    }

    @FXML
    void handleCancelAction(ActionEvent event) {
        ((Stage)numberOfDronesLabel.getScene().getWindow()).close();
    }

    @FXML
    void continueAction(ActionEvent event) {
        if (!validateInputs()) return;

        String schedule = dateField.getValue().toString() + "T" + timeField.getText();

        ShowRequestDTO dto = new ShowRequestDTO(
                null,
                null,
                vatLabel.getText(),
                Integer.parseInt(numberOfDronesLabel.getText()),
                Integer.parseInt(durationLabel.getText()),
                schedule,
                latitudeLabel.getText() + "," + longitudeLabel.getText(),
                descriptionText.getText(),
                Status.NOT_SIMULATED.toString(),
                hasNewFigureCheckBox.isSelected(),
                figureExclusiveCheckBox.isSelected(),
                exclusivityDurationField.getText().isEmpty() ? null : Integer.parseInt(exclusivityDurationField.getText()),
                newFigureDescriptionField.getText().isEmpty() ? null : newFigureDescriptionField.getText()
        );

        showRequestController.registerShowRequest(dto);

        ((Stage) numberOfDronesLabel.getScene().getWindow()).close(); // FECHA A JANELA AQUI
    }


    private boolean validateInputs() {
        if (vatLabel.getText().isEmpty() || numberOfDronesLabel.getText().isEmpty() ||
                durationLabel.getText().isEmpty() || dateField.getValue() == null ||
                timeField.getText().isEmpty() || latitudeLabel.getText().isEmpty() ||
                longitudeLabel.getText().isEmpty()) {
            NotificationService.error("Por favor preencha todos os campos obrigatórios.");
            return false;
        }
        return true;
    }
}
