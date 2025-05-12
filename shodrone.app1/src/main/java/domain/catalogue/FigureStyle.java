package domain.catalogue;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

public enum FigureStyle {
    DYNAMIC, // Figura animada
    STATIC, CLASSIC;  // Figura fixa

}