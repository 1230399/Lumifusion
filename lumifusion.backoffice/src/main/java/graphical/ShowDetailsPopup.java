package graphical;

import domain.showProposal.ShowProposal;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ShowDetailsPopup {
    private Stage popupStage;
    private boolean isShowing = false;

    public ShowDetailsPopup() {
        createPopup();
    }

    private void createPopup() {
        popupStage = new Stage();
        popupStage.initStyle(StageStyle.UNDECORATED);
        popupStage.setAlwaysOnTop(true);

        // Fecha o popup quando clicar fora
        popupStage.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
            if (!isNowFocused && isShowing) {
                hideDetails();
            }
        });
    }

    public void showDetails(ShowProposal proposal, double screenX, double screenY) {
        if (isShowing) {
            hideDetails();
        }

        VBox content = createContent(proposal);
        Scene scene = new Scene(content);

        // Apply CSS styling
        try {
            String cssPath = "/GUI/stylesheets/calendar-styless.css";
            if (getClass().getResource(cssPath) != null) {
                scene.getStylesheets().add(getClass().getResource(cssPath).toExternalForm());
            } else {
                // Fallback styling with modern design
                applyFallbackStyling(content);
            }
        } catch (Exception e) {
            applyFallbackStyling(content);
        }

        popupStage.setScene(scene);

        // Position popup with better offset and ensure it stays on screen
        double x = Math.max(10, screenX - 200); // Center popup relative to click
        double y = Math.max(10, screenY - 50);

        popupStage.setX(x);
        popupStage.setY(y);
        popupStage.show();
        popupStage.requestFocus();

        isShowing = true;
    }

    private void applyFallbackStyling(VBox content) {
        content.setStyle("""
                -fx-background-color: white;
                -fx-border-color: #E0E0E0;
                -fx-border-width: 1px;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 5);
                -fx-background-radius: 8;
                -fx-border-radius: 8;
                """);
    }

    private VBox createContent(ShowProposal proposal) {
        VBox container = new VBox();
        container.getStyleClass().add("show-details-popup");
        container.setAlignment(Pos.TOP_LEFT);

        container.setPrefWidth(300);
        container.setMaxWidth(300);
        container.setPadding(new Insets(12)); // padding menor para estética minimalista
        container.setSpacing(8); // reduzir espaço entre elementos


        // Header Section
        VBox headerSection = createHeaderSection(proposal);

        // Separator
        Separator separator = new Separator();
        separator.getStyleClass().add("show-details-separator");

        // Details Section
        VBox detailsSection = createDetailsSection(proposal);

        // Footer Section
        VBox footerSection = createFooterSection(proposal);

        container.getChildren().addAll(
                headerSection,
                separator,
                detailsSection,
                footerSection
        );

        return container;
    }

    private VBox createHeaderSection(ShowProposal proposal) {
        VBox header = new VBox(8);
        header.setAlignment(Pos.CENTER_LEFT);

        // Title
        Label titleLabel = new Label("Show Details");
        titleLabel.getStyleClass().add("show-details-title");

        // Date and Time in a horizontal layout
        HBox dateTimeBox = new HBox(15);
        dateTimeBox.setAlignment(Pos.CENTER_LEFT);

        Label dateLabel = new Label(proposal.getSchedule().getDate().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
        dateLabel.getStyleClass().add("show-details-date");

        Label timeLabel = new Label(proposal.getSchedule().getTime() != null ?
                proposal.getSchedule().getTime().toString() : "Time TBD");
        timeLabel.getStyleClass().add("show-details-time");

        dateTimeBox.getChildren().addAll(dateLabel, timeLabel);

        header.getChildren().addAll(titleLabel, dateTimeBox);
        return header;
    }

    private VBox createDetailsSection(ShowProposal proposal) {
        VBox details = new VBox(10);
        details.setAlignment(Pos.TOP_LEFT);

        // Customer
        VBox customerBox = createFieldBox("Customer", proposal.getCustomer().getName().getFullName());

        // Location
        VBox locationBox = createFieldBox("Location", proposal.getLocation().toString());

        // Description
        VBox descriptionBox = createFieldBox("Description", proposal.getDescription().toString());

        // Duration
        VBox durationBox = createFieldBox("Duration", proposal.getDuration().getMinutes() + " minutes");

        details.getChildren().addAll(customerBox, locationBox, descriptionBox, durationBox);
        return details;
    }

    private VBox createFooterSection(ShowProposal proposal) {
        VBox footer = new VBox(5);
        footer.setAlignment(Pos.CENTER_LEFT);

        // Status based on date only
        HBox statusBox = new HBox(8);
        statusBox.setAlignment(Pos.CENTER_LEFT);

        // Determine status based on date
        LocalDate showDate = proposal.getSchedule().getDate();
        LocalDate today = LocalDate.now();

        String statusText;
        if (showDate.isBefore(today)) {
            statusText = "Past Show";
        } else if (showDate.isEqual(today)) {
            statusText = "Today's Show";
        } else {
            statusText = "Future Show";
        }

        Label statusLabel = new Label(statusText);
        statusLabel.getStyleClass().add("show-details-status");

        statusBox.getChildren().add(statusLabel);
        footer.getChildren().add(statusBox);

        return footer;
    }

    private VBox createFieldBox(String fieldName, String fieldValue) {
        VBox fieldBox = new VBox(3);
        fieldBox.setAlignment(Pos.TOP_LEFT);

        Label nameLabel = new Label(fieldName);
        nameLabel.getStyleClass().add("show-details-field-name");

        Label valueLabel = new Label(fieldValue);
        valueLabel.getStyleClass().add("show-details-field-value");
        valueLabel.setWrapText(true);
        valueLabel.setMaxWidth(360);

        fieldBox.getChildren().addAll(nameLabel, valueLabel);
        return fieldBox;
    }

    public void hideDetails() {
        if (popupStage != null && isShowing) {
            popupStage.hide();
            isShowing = false;
        }
    }
}