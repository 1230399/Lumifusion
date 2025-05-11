package domain.catalogue;

public enum FigureType {
    PUBLIC,    // Visível para todos
    EXCLUSIVE; // Visível apenas para usuários autorizados

    public boolean isPublic() {
        return this == PUBLIC;
    }
}