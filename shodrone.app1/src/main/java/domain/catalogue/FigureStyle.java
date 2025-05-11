package domain.catalogue;

public enum FigureStyle {
    DYNAMIC, // Figura animada
    STATIC, CLASSIC;  // Figura fixa

    public boolean isDynamic() {
        return this == DYNAMIC;
    }
}