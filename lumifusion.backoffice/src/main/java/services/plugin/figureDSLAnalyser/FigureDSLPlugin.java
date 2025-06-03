package services.plugin.figureDSLAnalyser;

import java.lang.reflect.InvocationTargetException;
import java.util.List;

/**
 * Represents a plugin for analyzing and validating Figure DSL (Domain Specific Language) code.
 * Provides methods for syntax validation, code analysis, and drone identification.
 */
public interface FigureDSLPlugin {

    /**
     * Valida a sintaxe do programa de figura.
     *
     * @param figureDSLCode o código DSL da figura
     * @return true se o código for sintaticamente válido, false caso contrário
     */
    boolean validate(String figureDSLCode);

    /**
     * Analisa e imprime a árvore sintática da figura DSL.
     *
     * @param figureDSLCode o código DSL da figura
     * @return
     */
    boolean analyze(String figureDSLCode);

    /**
         * Retrieves a list of all drones defined in the given Figure DSL code.
         *
         * @param figureDslCode the DSL code containing drone definitions
         * @return a list of drone identifiers or names from the DSL code
         */
    List<String> getAllDrones(String figureDslCode) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException;

    String getVersionNumber(String figureDslCode) throws InvocationTargetException, NoSuchMethodException, IllegalAccessException;
}
