package domainDTO;

public class AssociatedFigureDTO {
    public DroneModelDTO droneModel;
    public String type;
    public FigureDTO figure;
    public int indexPosition;

    public AssociatedFigureDTO(DroneModelDTO droneModel, String type, FigureDTO figure, int indexPosition) {
        this.droneModel = droneModel;
        this.type = type;
        this.figure = figure;
        this.indexPosition = indexPosition;
    }
}