package domainDTO;

/**
 * Data Transfer Object (DTO) that represents an association between a drone model
 * and a figure, including the type of association and its position in a sequence.
 */
public class AssociatedFigureDTO {

    public DroneModelDTO droneModel;
    public String type;
    public FigureDTO figure;
    public int indexPosition;

    /**
     * Constructs a new {@code AssociatedFigureDTO} with the given parameters.
     *
     * @param droneModel    the drone model involved in the association.
     * @param type          the type of the association (e.g., role or category).
     * @param figure        the figure linked to the drone model.
     * @param indexPosition the position index of the figure in a formation or sequence.
     */
    public AssociatedFigureDTO(DroneModelDTO droneModel, String type, FigureDTO figure, int indexPosition) {
        this.droneModel = droneModel;
        this.type = type;
        this.figure = figure;
        this.indexPosition = indexPosition;
    }
}