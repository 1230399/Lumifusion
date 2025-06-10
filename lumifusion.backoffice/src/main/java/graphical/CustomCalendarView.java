package graphical;

import domain.showProposal.ShowProposal;
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class CustomCalendarView extends VBox {

    private final List<Label> dayLabels = new ArrayList<>();
    private final Label monthYearLabel;
    private final GridPane calendarGrid;
    private LocalDate displayedDate;
    private Consumer<LocalDate> onDateSelected;
    private List<ShowProposal> approvedProposals = new ArrayList<>();

    public CustomCalendarView() {
        this.displayedDate = LocalDate.now();

        // Configure VBox
        VBox.setVgrow(this, Priority.ALWAYS);
        this.setAlignment(Pos.TOP_CENTER);
        this.setSpacing(5);
        this.getStyleClass().add("calendar-container");

        // Month/Year label
        monthYearLabel = new Label();
        monthYearLabel.getStyleClass().add("calendar-month-year");
        monthYearLabel.setMaxWidth(Double.MAX_VALUE);
        monthYearLabel.setAlignment(Pos.CENTER);

        // Calendar grid
        calendarGrid = new GridPane();
        calendarGrid.getStyleClass().add("calendar-grid");
        calendarGrid.setAlignment(Pos.CENTER);
        calendarGrid.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        GridPane.setHgrow(calendarGrid, Priority.ALWAYS);
        GridPane.setVgrow(calendarGrid, Priority.ALWAYS);

        // Column constraints
        for (int i = 0; i < 7; i++) {
            ColumnConstraints colConstraints = new ColumnConstraints();
            colConstraints.setHgrow(Priority.ALWAYS);
            colConstraints.setFillWidth(true);
            calendarGrid.getColumnConstraints().add(colConstraints);
        }

        // Day headers
        String[] dayNames = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        for (int i = 0; i < 7; i++) {
            Label dayNameLabel = new Label(dayNames[i]);
            dayNameLabel.getStyleClass().add("calendar-day-header");
            dayNameLabel.setMaxWidth(Double.MAX_VALUE);
            dayNameLabel.setAlignment(Pos.CENTER);
            GridPane.setHalignment(dayNameLabel, HPos.CENTER);
            calendarGrid.add(dayNameLabel, i, 0);
        }

        // Day cells
        for (int i = 0; i < 6; i++) {
            RowConstraints rowConstraints = new RowConstraints();
            rowConstraints.setVgrow(Priority.ALWAYS);
            rowConstraints.setFillHeight(true);
            calendarGrid.getRowConstraints().add(rowConstraints);

            for (int j = 0; j < 7; j++) {
                Label dayLabel = new Label();
                dayLabel.getStyleClass().add("calendar-day-cell");
                dayLabel.setPrefSize(35, 35);
                dayLabel.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
                dayLabel.setAlignment(Pos.CENTER);
                GridPane.setHalignment(dayLabel, HPos.CENTER);
                dayLabels.add(dayLabel);
                calendarGrid.add(dayLabel, j, i + 1);
            }
        }

        this.getChildren().addAll(monthYearLabel, calendarGrid);
        updateCalendarView();
    }

    public void updateCalendarView() {
        monthYearLabel.setText(displayedDate.getMonth().name() + " " + displayedDate.getYear());

        // Clear previous days
        dayLabels.forEach(label -> {
            label.setText("");
            label.getStyleClass().removeAll("calendar-day-today", "calendar-day-past",
                                          "calendar-day-future", "calendar-day-selected",
                                          "calendar-day-past-single", "calendar-day-past-multiple",
                                          "calendar-day-future-single", "calendar-day-future-multiple");
            label.setOnMouseClicked(null);
        });

        YearMonth yearMonth = YearMonth.from(displayedDate);
        LocalDate firstOfMonth = yearMonth.atDay(1);
        int dayOfWeekValue = firstOfMonth.getDayOfWeek().getValue();
        int startColumn = dayOfWeekValue % 7;
        int daysInMonth = yearMonth.lengthOfMonth();

        // Get dates with proposals
        Set<LocalDate> datesWithProposals = approvedProposals.stream()
                .map(proposal -> proposal.getSchedule().getDate())
                .filter(date -> date.getMonth() == displayedDate.getMonth() &&
                               date.getYear() == displayedDate.getYear())
                .collect(Collectors.toSet());

        // Fill calendar days
        for (int day = 1; day <= daysInMonth; day++) {
            int dayIndex = startColumn + day - 1;
            Label currentDayLabel = dayLabels.get(dayIndex);
            currentDayLabel.setText(String.valueOf(day));

            final LocalDate currentDayDate = yearMonth.atDay(day);
            boolean hasProposals = datesWithProposals.contains(currentDayDate);

            // Apply styles based on conditions
            if (LocalDate.now().equals(currentDayDate)) {
                currentDayLabel.getStyleClass().add("calendar-day-today");
                if (hasProposals) {
                    currentDayLabel.getStyleClass().add("calendar-day-today-with-shows");
                }
            } else if (hasProposals) {
                long proposalCount = approvedProposals.stream()
                        .filter(proposal -> proposal.getSchedule().getDate().equals(currentDayDate))
                        .count();

                if (currentDayDate.isBefore(LocalDate.now())) {
                    currentDayLabel.getStyleClass().add("calendar-day-past");
                    if (proposalCount > 1) {
                        currentDayLabel.getStyleClass().add("calendar-day-past-multiple");
                    } else {
                        currentDayLabel.getStyleClass().add("calendar-day-past-single");
                    }
                } else {
                    currentDayLabel.getStyleClass().add("calendar-day-future");
                    if (proposalCount > 1) {
                        currentDayLabel.getStyleClass().add("calendar-day-future-multiple");
                    } else {
                        currentDayLabel.getStyleClass().add("calendar-day-future-single");
                    }
                }
            }

            // Add click listener
            currentDayLabel.setOnMouseClicked(event -> {
                if (onDateSelected != null) {
                    onDateSelected.accept(currentDayDate);
                    updateCalendarView();
                    currentDayLabel.getStyleClass().add("calendar-day-selected");
                }
            });
        }
    }

    public void clearSelection() {
        updateCalendarView();
    }

    public void setOnDateSelected(Consumer<LocalDate> onDateSelected) {
        this.onDateSelected = onDateSelected;
    }

    public void setApprovedProposals(List<ShowProposal> approvedProposals) {
        this.approvedProposals = approvedProposals != null ? approvedProposals : new ArrayList<>();
        updateCalendarView();
    }

    public void previousMonth() {
        displayedDate = displayedDate.minusMonths(1);
        updateCalendarView();
    }

    public void nextMonth() {
        displayedDate = displayedDate.plusMonths(1);
        updateCalendarView();
    }

    public void setDisplayedDate(LocalDate date) {
        this.displayedDate = date;
        updateCalendarView();
    }

    public List<ShowProposal> getProposalsForDate(LocalDate date) {
        return approvedProposals.stream()
                .filter(proposal -> proposal.getSchedule().getDate().equals(date))
                .collect(Collectors.toList());
    }
}