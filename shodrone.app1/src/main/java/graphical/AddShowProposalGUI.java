package graphical;

import controller.ShowProposalController;
import domain.proposalTemplate.Document;
import domainDTO.DocumentDTO;
import domainDTO.ShowRequestDTO;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Callback;
import javafx.util.Duration;
import utils.NotificationService;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class AddShowProposalGUI implements Initializable {

    @FXML
    private Label showRequestIdLabel;
    @FXML
    private Label customerLabel;
    @FXML
    private TextField numberOfDronesField;
    @FXML
    private TextField durationField;
    @FXML
    private DatePicker scheduleDateField;
    @FXML
    private TextField scheduleTimeField;
    @FXML
    private TextField longitudeField;
    @FXML
    private TextField latitudeField;
    @FXML
    private TextArea descriptionField;
    @FXML
    private Button editRequestBtn;
    @FXML
    private ComboBox<DocumentDTO> templateContent;
    @FXML
    private TextField priceField;
    @FXML
    private Button saveProposalBtn;
    @FXML
    private Button cancelBtn;

    // Data
    private static ShowRequestDTO selectedShowRequest;
    private ShowProposalController controller;
    private boolean isEditingRequest = false;

    public static void setShowRequestDTO(ShowRequestDTO showRequest) {
        selectedShowRequest = showRequest;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        controller = new ShowProposalController();

        // Setup template ComboBox
        setupTemplateComboBox();
        loadTemplates();

        if (selectedShowRequest != null) {
            populateShowRequestInfo();
        }

        // Add smooth animations to buttons
        addButtonAnimations();
    }

    private void setupTemplateComboBox() {
        // Custom cell factory for displaying items in the dropdown
        templateContent.setCellFactory(new Callback<ListView<DocumentDTO>, ListCell<DocumentDTO>>() {
            @Override
            public ListCell<DocumentDTO> call(ListView<DocumentDTO> param) {
                return new ListCell<DocumentDTO>() {
                    @Override
                    protected void updateItem(DocumentDTO item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            setText(null);
                            setGraphic(null);
                        } else {
                            // Create a VBox with name and preview
                            VBox content = new VBox(3);
                            content.setStyle("-fx-padding: 5px;");

                            Label nameLabel = new Label(item.name + " (" + item.language + ")");
                            nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #212529;");

                            Label previewLabel = new Label(item.preview);
                            previewLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #6c757d;");
                            previewLabel.setWrapText(true);
                            previewLabel.setMaxWidth(300);

                            content.getChildren().addAll(nameLabel, previewLabel);
                            setGraphic(content);
                            setText(null);
                        }
                    }
                };
            }
        });

        // Custom button cell for showing selected item
        templateContent.setButtonCell(new ListCell<DocumentDTO>() {
            @Override
            protected void updateItem(DocumentDTO item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("Choose a template");
                    setStyle("-fx-text-fill: #6c757d;");
                } else {
                    setText(item.name + " (" + item.language + ")");
                    setStyle("-fx-text-fill: #212529;");
                }
            }
        });
    }

    private void loadTemplates() {
        try {
            List<DocumentDTO> templates = controller.getDocumentDTOs();
            templateContent.getItems().clear();
            templateContent.getItems().addAll(templates);
        } catch (Exception e) {
            NotificationService.error("Failed to load templates: " + e.getMessage());
        }
    }

    private void populateShowRequestInfo() {
        showRequestIdLabel.setText(selectedShowRequest.showRequestIdentifier);
        customerLabel.setText(selectedShowRequest.customerVatNumber);
        numberOfDronesField.setText(String.valueOf(selectedShowRequest.numberOfDrones));
        durationField.setText(String.valueOf(selectedShowRequest.duration));

        // Parse schedule
        String[] scheduleParts = selectedShowRequest.schedule.split(" ");
        if (scheduleParts.length >= 2) {
            try {
                scheduleDateField.setValue(LocalDate.parse(scheduleParts[0]));
                scheduleTimeField.setText(scheduleParts[1]);
            } catch (Exception e) {
                NotificationService.warning("Could not parse schedule: " + selectedShowRequest.schedule);
            }
        }

        longitudeField.setText(String.valueOf(selectedShowRequest.longitude));
        latitudeField.setText(String.valueOf(selectedShowRequest.latitude));
        descriptionField.setText(selectedShowRequest.description);

        setFieldsEditable(false);
    }

    private void setFieldsEditable(boolean editable) {
        // Update field states
        numberOfDronesField.setEditable(editable);
        durationField.setEditable(editable);
        scheduleDateField.setDisable(!editable);
        scheduleTimeField.setEditable(editable);
        longitudeField.setEditable(editable);
        latitudeField.setEditable(editable);
        descriptionField.setEditable(editable);

        // Update visual styling
        String styleClass = editable ? "text-field" : "locked-field";
        numberOfDronesField.getStyleClass().clear();
        numberOfDronesField.getStyleClass().add(styleClass);
        durationField.getStyleClass().clear();
        durationField.getStyleClass().add(styleClass);
        scheduleTimeField.getStyleClass().clear();
        scheduleTimeField.getStyleClass().add(styleClass);
        longitudeField.getStyleClass().clear();
        longitudeField.getStyleClass().add(styleClass);
        latitudeField.getStyleClass().clear();
        latitudeField.getStyleClass().add(styleClass);
        descriptionField.getStyleClass().clear();
        descriptionField.getStyleClass().add(styleClass);

        // Update DatePicker styling
        if (!editable) {
            scheduleDateField.getStyleClass().add("locked-field");
        } else {
            scheduleDateField.getStyleClass().remove("locked-field");
        }

        // Update button text and state
        editRequestBtn.setText(editable ? "Save" : "Edit");
        isEditingRequest = editable;

        // Add smooth transition effect
        addFieldTransition(editable);
    }

    private void addFieldTransition(boolean editable) {
        // Create a subtle fade transition for visual feedback
        FadeTransition fade = new FadeTransition(Duration.millis(200));
        fade.setFromValue(editable ? 0.7 : 1.0);
        fade.setToValue(editable ? 1.0 : 0.8);

        // Apply to all editable fields
        TextField[] fields = {numberOfDronesField, durationField, scheduleTimeField,
                            longitudeField, latitudeField};

        for (TextField field : fields) {
            fade.setNode(field);
            fade.play();
        }

        fade.setNode(descriptionField);
        fade.play();
        fade.setNode(scheduleDateField);
        fade.play();
    }

    private void addButtonAnimations() {
        // Add hover animations to main buttons
        addHoverAnimation(saveProposalBtn);
        addHoverAnimation(cancelBtn);
        addHoverAnimation(editRequestBtn);
    }

    private void addHoverAnimation(Button button) {
        ScaleTransition scaleIn = new ScaleTransition(Duration.millis(100), button);
        scaleIn.setToX(1.05);
        scaleIn.setToY(1.05);

        ScaleTransition scaleOut = new ScaleTransition(Duration.millis(100), button);
        scaleOut.setToX(1.0);
        scaleOut.setToY(1.0);

        button.setOnMouseEntered(e -> scaleIn.play());
        button.setOnMouseExited(e -> scaleOut.play());
    }

    @FXML
    private void editRequestAction(ActionEvent event) {
        if (isEditingRequest) {
            // Save changes
            if (validateRequestFields()) {
                setFieldsEditable(false);
                NotificationService.info("Show request changes saved locally.");

                // Update the DTO with new values
                updateShowRequestDTO();
            }
        } else {
            // Enable editing
            setFieldsEditable(true);
            NotificationService.info("Edit mode enabled. Modify the fields as needed.");
        }
    }

    private void updateShowRequestDTO() {
        if (selectedShowRequest != null) {
            try {
                selectedShowRequest.numberOfDrones = Integer.parseInt(numberOfDronesField.getText().trim());
                selectedShowRequest.duration = Integer.parseInt(durationField.getText().trim());

                // Update schedule
                LocalDate date = scheduleDateField.getValue();
                String time = scheduleTimeField.getText().trim();
                if (date != null && !time.isEmpty()) {
                    selectedShowRequest.schedule = date.toString() + " " + time;
                }

                selectedShowRequest.latitude = Double.parseDouble(latitudeField.getText().trim());
                selectedShowRequest.longitude = Double.parseDouble(longitudeField.getText().trim());
                selectedShowRequest.description = descriptionField.getText().trim();

            } catch (Exception e) {
                NotificationService.warning("Some fields could not be updated: " + e.getMessage());
            }
        }
    }

    @FXML
    private void saveProposalAction(ActionEvent event) {
        if (validateForm()) {
            try {
                DocumentDTO documentDTO = templateContent.getValue();
                Document selectedTemplate = controller.getTemplate(documentDTO);
                int numberOfDrones = Integer.parseInt(numberOfDronesField.getText().trim());
                int duration = Integer.parseInt(durationField.getText().trim());
                LocalDate scheduleDate = scheduleDateField.getValue();
                LocalTime scheduleTime = scheduleTimeField.getText().isEmpty() ?
                    null : LocalTime.parse(scheduleTimeField.getText().trim());
                double latitude = Double.parseDouble(latitudeField.getText().trim());
                double longitude = Double.parseDouble(longitudeField.getText().trim());
                double price = Double.parseDouble(priceField.getText().trim());

                boolean proposal = controller.createShowProposal(
                        selectedShowRequest.id,
                        selectedTemplate, numberOfDrones, scheduleDate, scheduleTime,
                        duration, price, latitude, longitude
                );

                if (!proposal) {
                    NotificationService.error("Failed to create show proposal. Please check your inputs.");
                    return;
                }

                NotificationService.info("Show proposal created successfully!");
                closeWindow();

            } catch (Exception e) {
                NotificationService.error("Failed to create show proposal: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void cancelAction(ActionEvent event) {
        closeWindow();
    }

    private boolean validateRequestFields() {
        List<String> errors = new ArrayList<>();

        try {
            int drones = Integer.parseInt(numberOfDronesField.getText().trim());
            if (drones <= 0) {
                errors.add("Number of drones must be positive.");
            }
        } catch (NumberFormatException e) {
            errors.add("Number of drones must be a valid number.");
        }

        try {
            int dur = Integer.parseInt(durationField.getText().trim());
            if (dur <= 0) {
                errors.add("Duration must be positive.");
            }
        } catch (NumberFormatException e) {
            errors.add("Duration must be a valid number.");
        }

        if (scheduleDateField.getValue() == null) {
            errors.add("Schedule date is required.");
        }

        try {
            if (!scheduleTimeField.getText().trim().isEmpty()) {
                LocalTime.parse(scheduleTimeField.getText().trim());
            }
        } catch (Exception e) {
            errors.add("Schedule time must be in HH:mm format.");
        }

        try {
            Double.parseDouble(latitudeField.getText().trim());
        } catch (NumberFormatException e) {
            errors.add("Latitude must be a valid number.");
        }

        try {
            Double.parseDouble(longitudeField.getText().trim());
        } catch (NumberFormatException e) {
            errors.add("Longitude must be a valid number.");
        }

        if (!errors.isEmpty()) {
            NotificationService.error("Validation failed:\n" + String.join("\n", errors));
            return false;
        }

        return true;
    }

    private boolean validateForm() {
        List<String> errors = new ArrayList<>();

        if (templateContent.getValue() == null) {
            errors.add("Please select a template.");
        }

        if (priceField.getText().trim().isEmpty()) {
            errors.add("Price is required.");
        } else {
            try {
                double price = Double.parseDouble(priceField.getText().trim());
                if (price <= 0) {
                    errors.add("Price must be positive.");
                }
            } catch (NumberFormatException e) {
                errors.add("Price must be a valid number.");
            }
        }

        // Validate request fields as well
        if (!validateRequestFieldsQuiet()) {
            errors.add("Please fix the show request details first.");
        }

        if (!errors.isEmpty()) {
            NotificationService.error("Validation failed:\n" + String.join("\n", errors));
            return false;
        }

        return true;
    }

    private boolean validateRequestFieldsQuiet() {
        try {
            int drones = Integer.parseInt(numberOfDronesField.getText().trim());
            if (drones <= 0) return false;

            int dur = Integer.parseInt(durationField.getText().trim());
            if (dur <= 0) return false;

            if (scheduleDateField.getValue() == null) return false;

            if (!scheduleTimeField.getText().trim().isEmpty()) {
                LocalTime.parse(scheduleTimeField.getText().trim());
            }

            Double.parseDouble(latitudeField.getText().trim());
            Double.parseDouble(longitudeField.getText().trim());

            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void closeWindow() {
        // Add a subtle fade out animation before closing
        FadeTransition fadeOut = new FadeTransition(Duration.millis(200));
        fadeOut.setNode(showRequestIdLabel.getScene().getRoot());
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        fadeOut.setOnFinished(e -> {
            Stage stage = (Stage) showRequestIdLabel.getScene().getWindow();
            stage.close();
        });
        fadeOut.play();
    }
}