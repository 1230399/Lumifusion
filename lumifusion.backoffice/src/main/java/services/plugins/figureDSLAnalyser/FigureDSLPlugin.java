package services.plugins.figureDSLAnalyser;

import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.Map;

public interface FigureDSLPlugin {

    /**
     * Analyzes the figure DSL code for syntax correctness.
     */
    boolean analyze(String figureDslCode);

    /**
     * Extracts all drone types declared in the figure DSL code.
     */
    List<String> getAllDrones(String figureDslCode) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException;

    /**
     * Extracts the DSL version number from the figure DSL code.
     */
    String getVersionNumber(String figureDslCode) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException;

    /**
     * Extracts all position declarations from the figure DSL code.
     * Returns a map where key is the position name and value is the coordinate.
     */
    Map<String, String> getAllPositions(String figureDslCode) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException;

    /**
     * Extracts all velocity declarations from the figure DSL code.
     * Returns a map where key is the velocity name and value is the expression.
     */
    Map<String, String> getAllVelocities(String figureDslCode) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException;

    /**
     * Extracts all distance declarations from the figure DSL code.
     * Returns a map where key is the distance name and value is the expression.
     */
    Map<String, String> getAllDistances(String figureDslCode) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException;

    /**
     * Extracts all shape declarations from the figure DSL code.
     */
    List<String> getAllShapes(String figureDslCode) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException;

    /**
     * Extracts all statements (method calls, pauses, etc.) from the figure DSL code.
     */
    List<String> getAllStatements(String figureDslCode) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException;

    /**
     * Extracts the content inside before/endbefore blocks.
     */
    List<String> getBeforeStatements(String figureDslCode);

    /**
     * Extracts the content inside after/endafter blocks.
     */
    List<String> getAfterStatements(String figureDslCode);

    /**
     * Extracts the content inside group/endgroup blocks.
     */
    List<String> getGroupStatements(String figureDslCode);

    /**
     * Gets all statements that are not inside before/after/group blocks.
     */
    List<String> getMainStatements(String figureDslCode);
}