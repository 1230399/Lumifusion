package graphical;

import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class CustomCalendarView extends VBox {

    private final List<Label> dayLabels = new ArrayList<>();
    private final Label monthYearLabel;
    private final GridPane calendarGrid;
    private LocalDate displayedDate;
    private Consumer<LocalDate> onDateSelected; // Callback para retornar a data selecionada

    public CustomCalendarView() {
        this.displayedDate = LocalDate.now();

        // Configura o VBox para expandir
        VBox.setVgrow(this, Priority.ALWAYS);
        this.setAlignment(Pos.TOP_CENTER); // Alinha o conteúdo ao topo central
        this.setSpacing(10);
        this.setStyle("-fx-padding: 10;"); // Adiciona um padding para um visual melhor

        // Label para exibir o mês e ano
        monthYearLabel = new Label();
        monthYearLabel.setFont(Font.font("System", FontWeight.BOLD, 24)); // Aumenta a fonte
        monthYearLabel.setMaxWidth(Double.MAX_VALUE); // Faz a label ocupar toda a largura
        monthYearLabel.setAlignment(Pos.CENTER);

        // GridPane para os dias do calendário
        calendarGrid = new GridPane();
        calendarGrid.setHgap(5);
        calendarGrid.setVgap(5);
        calendarGrid.setAlignment(Pos.CENTER); // Centraliza os elementos na célula
        calendarGrid.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE); // Permite ao GridPane expandir
        GridPane.setHgrow(calendarGrid, Priority.ALWAYS); // Permite ao GridPane crescer horizontalmente
        GridPane.setVgrow(calendarGrid, Priority.ALWAYS); // Permite ao GridPane crescer verticalmente

        // Configura restrições de coluna para distribuir o espaço igualmente
        for (int i = 0; i < 7; i++) {
            ColumnConstraints colConstraints = new ColumnConstraints();
            colConstraints.setHgrow(Priority.ALWAYS); // Permite que as colunas cresçam
            colConstraints.setFillWidth(true); // Ocupa a largura total disponível
            calendarGrid.getColumnConstraints().add(colConstraints);
        }

        // Adiciona os dias da semana
        String[] dayNames = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        for (int i = 0; i < 7; i++) {
            Label dayNameLabel = new Label(dayNames[i]);
            dayNameLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
            dayNameLabel.setMaxWidth(Double.MAX_VALUE); // Faz a label ocupar toda a largura da célula
            dayNameLabel.setAlignment(Pos.CENTER);
            GridPane.setHalignment(dayNameLabel, HPos.CENTER);
            calendarGrid.add(dayNameLabel, i, 0);
        }

        // Preenche as labels para os dias do mês (serão atualizadas dinamicamente)
        for (int i = 0; i < 6; i++) { // 6 semanas no máximo
            RowConstraints rowConstraints = new RowConstraints();
            rowConstraints.setVgrow(Priority.ALWAYS); // Permite que as linhas cresçam
            rowConstraints.setFillHeight(true); // Ocupa a altura total disponível
            calendarGrid.getRowConstraints().add(rowConstraints);

            for (int j = 0; j < 7; j++) { // 7 dias por semana
                Label dayLabel = new Label();
                dayLabel.setPrefSize(40, 40); // Tamanho inicial, mas Priority.ALWAYS fará ele crescer
                dayLabel.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE); // Permite expandir
                dayLabel.setAlignment(Pos.CENTER);
                dayLabel.setStyle("-fx-border-color: lightgray; -fx-border-radius: 5; -fx-background-color: white;");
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

        // Limpa os dias anteriores e redefine o estilo padrão
        dayLabels.forEach(label -> {
            label.setText("");
            label.setStyle("-fx-border-color: lightgray; -fx-border-radius: 5; -fx-background-color: white;");
            label.setOnMouseClicked(null); // Limpa listeners antigos
        });

        YearMonth yearMonth = YearMonth.from(displayedDate);
        LocalDate firstOfMonth = yearMonth.atDay(1);
        int dayOfWeekValue = firstOfMonth.getDayOfWeek().getValue(); // 1 = Segunda, 7 = Domingo
        int startColumn = dayOfWeekValue % 7; // Ajusta para começar o Domingo no índice 0

        int daysInMonth = yearMonth.lengthOfMonth();

        // Preenche os dias do mês
        for (int day = 1; day <= daysInMonth; day++) {
            int dayIndex = startColumn + day - 1;
            Label currentDayLabel = dayLabels.get(dayIndex);
            currentDayLabel.setText(String.valueOf(day));

            final LocalDate currentDayDate = yearMonth.atDay(day);

            // Destaca o dia atual
            if (LocalDate.now().equals(currentDayDate)) {
                currentDayLabel.setStyle("-fx-background-color: #ADD8E6; -fx-border-color: lightgray; -fx-border-radius: 5;");
            }

            // Adiciona o listener de clique para retornar a data
            currentDayLabel.setOnMouseClicked(event -> {
                if (onDateSelected != null) {
                    onDateSelected.accept(currentDayDate);
                    // Opcional: Adicionar um efeito visual ao clicar
                    dayLabels.forEach(label -> { // Reseta todos para o estilo padrão
                        label.setStyle("-fx-border-color: lightgray; -fx-border-radius: 5; -fx-background-color: white;");
                        if (LocalDate.now().equals(displayedDate)) { // Garante que o dia atual continue destacado
                            label.setStyle("-fx-background-color: #ADD8E6; -fx-border-color: lightgray; -fx-border-radius: 5;");
                        }
                    });
                    currentDayLabel.setStyle("-fx-background-color: #90EE90; -fx-border-color: darkgreen; -fx-border-width: 2; -fx-border-radius: 5;"); // Destaca o selecionado
                }
            });
        }
    }

    // Setter para o callback
    public void setOnDateSelected(Consumer<LocalDate> onDateSelected) {
        this.onDateSelected = onDateSelected;
    }

    // Métodos de navegação (opcional, você pode adicionar botões no seu FXML para isso)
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
}