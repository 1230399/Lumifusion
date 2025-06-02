package graphical;

import controller.FigureCatalogueController;
import controller.ShowProposalController;
import domainDTO.FigureDTO;
import domainDTO.ShowProposalDTO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import utils.NotificationService;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class AddFigureProposalGUI implements Initializable {
    @FXML
    private Label figureTooltip;

    @FXML
    private ComboBox<FigureDTO> figureComboBox;

    private static ShowProposalDTO showProposal;
    private FigureCatalogueController figureCatalogueController;
    private ShowProposalController showProposalController;
    private FigureDTO selectedFigure;

    public static void setProposalDto(ShowProposalDTO showProposalDTO) {
        showProposal = showProposalDTO;
    }

    @FXML
    private void handleCancelAction() {
        closeWindow();
    }

    private void closeWindow() {
        ((Stage) figureComboBox.getScene().getWindow()).close();
    }

    @FXML
    void handleSaveAction(ActionEvent event) {
        try {
            if (selectedFigure != null) {
                if (showProposalController.addFigure(selectedFigure.internID, showProposal.showProposalId)) {
                    closeWindow();
                }
            } else {
                NotificationService.error("No figure selected!");
            }
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        figureCatalogueController = new FigureCatalogueController();
        showProposalController = new ShowProposalController();
        getAllFigures();
        figureComboBox.setOnAction(event -> {
            selectedFigure = figureComboBox.getSelectionModel().getSelectedItem();
        });

    }

    private void getAllFigures() {
        try {
            // Busca todas as figuras ativas
            List<FigureDTO> allFigures = figureCatalogueController.activeFigures();

            // Preenche o ComboBox
            figureComboBox.getItems().clear();
            figureComboBox.getItems().addAll(allFigures);

            figureComboBox.setCellFactory(comboBox -> new javafx.scene.control.ListCell<>() {
                @Override
                protected void updateItem(FigureDTO item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(formatFigure(item));
                    }
                }
            });

            figureComboBox.setButtonCell(new javafx.scene.control.ListCell<>() {
                @Override
                protected void updateItem(FigureDTO item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(formatFigure(item));
                    }
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String formatFigure(FigureDTO figure) {
        return String.format("%s: %s (Type: %s)",
                figure.catalogCode, figure.description,
                figure.type);
    }

}
