package services.plugins.figureDSLAnalyser;

import org.antlr.v4.runtime.tree.ParseTree;
import services.plugins.BaseAntlrPlugin;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Dynamic plugin implementation for analyzing and processing Figure DSL code.
 * Extends BaseAntlrPlugin to provide specialized parsing and analysis of figure definitions.
 * <p>
 * This plugin supports:
 * - DSL code validation and analysis
 * - Extraction of drone type declarations
 * - Processing of position, velocity, and distance declarations
 * - Shape definitions analysis
 * - Statement and block structure processing
 */
public class DynamicFigureDSLPlugin extends BaseAntlrPlugin implements FigureDSLPlugin {

    /**
     * Constructs a new DynamicFigureDSLPlugin instance.
     *
     * @param grammarFilePath the path to the grammar file
     * @param tempDirPrefix   prefix for temporary directory used during compilation
     * @throws Exception if plugin initialization fails
     */
    public DynamicFigureDSLPlugin(String grammarFilePath, String tempDirPrefix) throws Exception {
        super(grammarFilePath, tempDirPrefix);
    }

    /**
     * Gets the entry point method name for the DSL parser.
     *
     * @return the name of the entry point method ("prog")
     */
    @Override
    protected String getEntryPointMethodName() {
        return "prog";
    }

    /**
     * Analyzes the provided figure DSL code for validity.
     *
     * @param figureDslCode the DSL code to analyze
     * @return true if the code is valid, false otherwise
     */
    @Override
    public boolean analyze(String figureDslCode) {
        analyzeAndGetTree(figureDslCode);
        return validate(figureDslCode);
    }

    /**
     * Extracts all drone type declarations from the DSL code.
     *
     * @param figureDslCode the DSL code to analyze
     * @return list of drone type names
     * @throws InvocationTargetException if reflection invocation fails
     * @throws IllegalAccessException    if method access is denied
     * @throws NoSuchMethodException     if required method is not found
     */
    @Override
    public List<String> getAllDrones(String figureDslCode) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        List<String> droneTypes = new ArrayList<>();
        ParseTree tree = analyzeAndGetTree(figureDslCode);
        if (tree != null) {
            findDroneTypeDeclarations(tree, droneTypes);
        }
        return droneTypes;
    }

    /**
     * Extracts the DSL version number from the code.
     *
     * @param figureDslCode the DSL code to analyze
     * @return version number as string, or null if not found
     * @throws InvocationTargetException if reflection invocation fails
     * @throws IllegalAccessException    if method access is denied
     * @throws NoSuchMethodException     if required method is not found
     */
    @Override
    public String getVersionNumber(String figureDslCode) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        ParseTree tree = analyzeAndGetTree(figureDslCode);
        if (tree != null) {
            return getVersionNumber(tree);
        }
        return null;
    }

    /**
     * Extracts all position declarations from the DSL code.
     *
     * @param figureDslCode the DSL code to analyze
     * @return map of position names to their coordinate definitions
     * @throws InvocationTargetException if reflection invocation fails
     * @throws IllegalAccessException    if method access is denied
     * @throws NoSuchMethodException     if required method is not found
     */
    public Map<String, String> getAllPositions(String figureDslCode) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        Map<String, String> positions = new HashMap<>();
        ParseTree tree = analyzeAndGetTree(figureDslCode);
        if (tree != null) {
            findPositionDeclarations(tree, positions);
        }
        return positions;
    }

    /**
     * Extracts all velocity declarations from the DSL code.
     *
     * @param figureDslCode the DSL code to analyze
     * @return map of velocity names to their expression definitions
     * @throws InvocationTargetException if reflection invocation fails
     * @throws IllegalAccessException    if method access is denied
     * @throws NoSuchMethodException     if required method is not found
     */
    public Map<String, String> getAllVelocities(String figureDslCode) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        Map<String, String> velocities = new HashMap<>();
        ParseTree tree = analyzeAndGetTree(figureDslCode);
        if (tree != null) {
            findVelocityDeclarations(tree, velocities);
        }
        return velocities;
    }

    /**
     * Extracts all distance declarations from the DSL code.
     *
     * @param figureDslCode the DSL code to analyze
     * @return map of distance names to their expression definitions
     * @throws InvocationTargetException if reflection invocation fails
     * @throws IllegalAccessException    if method access is denied
     * @throws NoSuchMethodException     if required method is not found
     */
    public Map<String, String> getAllDistances(String figureDslCode) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        Map<String, String> distances = new HashMap<>();
        ParseTree tree = analyzeAndGetTree(figureDslCode);
        if (tree != null) {
            findDistanceDeclarations(tree, distances);
        }
        return distances;
    }

    /**
     * Extracts all shape declarations from the DSL code.
     *
     * @param figureDslCode the DSL code to analyze
     * @return list of shape declarations
     * @throws InvocationTargetException if reflection invocation fails
     * @throws IllegalAccessException    if method access is denied
     * @throws NoSuchMethodException     if required method is not found
     */
    public List<String> getAllShapes(String figureDslCode) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        List<String> shapes = new ArrayList<>();
        ParseTree tree = analyzeAndGetTree(figureDslCode);
        if (tree != null) {
            findShapeDeclarations(tree, shapes);
        }
        return shapes;
    }

    /**
     * Extracts all statements (method calls, pauses, etc.) from the DSL code.
     *
     * @param figureDslCode the DSL code to analyze
     * @return list of statements found in the code
     * @throws InvocationTargetException if reflection invocation fails
     * @throws IllegalAccessException    if method access is denied
     * @throws NoSuchMethodException     if required method is not found
     */
    public List<String> getAllStatements(String figureDslCode) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        List<String> statements = new ArrayList<>();
        ParseTree tree = analyzeAndGetTree(figureDslCode);
        if (tree != null) {
            findStatements(tree, statements);
        }
        return statements;
    }

    /**
     * Extracts the content inside before/endbefore blocks.
     *
     * @param figureDslCode the DSL code to analyze
     * @return list of statements found in the before block
     */
    public List<String> getBeforeStatements(String figureDslCode) {
        List<String> beforeStatements = new ArrayList<>();
        String[] lines = figureDslCode.split("\n");
        boolean inBeforeBlock = false;

        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.equals("before")) {
                inBeforeBlock = true;
                continue;
            }
            if (trimmed.equals("endbefore")) {
                inBeforeBlock = false;
                continue;
            }
            if (inBeforeBlock && !trimmed.isEmpty()) {
                beforeStatements.add(trimmed);
            }
        }
        return beforeStatements;
    }

    /**
     * Extracts the content inside after/endafter blocks.
     *
     * @param figureDslCode the DSL code to analyze
     * @return list of statements found in the after block
     */
    public List<String> getAfterStatements(String figureDslCode) {
        List<String> afterStatements = new ArrayList<>();
        String[] lines = figureDslCode.split("\n");
        boolean inAfterBlock = false;

        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.equals("after")) {
                inAfterBlock = true;
                continue;
            }
            if (trimmed.equals("endafter")) {
                inAfterBlock = false;
                continue;
            }
            if (inAfterBlock && !trimmed.isEmpty()) {
                afterStatements.add(trimmed);
            }
        }
        return afterStatements;
    }

    /**
     * Extracts the content inside group/endgroup blocks.
     *
     * @param figureDslCode the DSL code to analyze
     * @return list of statements found in group blocks, including indentation
     */
    public List<String> getGroupStatements(String figureDslCode) {
        List<String> groupStatements = new ArrayList<>();
        String[] lines = figureDslCode.split("\n");
        boolean inGroupBlock = false;

        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.equals("group")) {
                inGroupBlock = true;
                groupStatements.add(trimmed);
                continue;
            }
            if (trimmed.equals("endgroup")) {
                inGroupBlock = false;
                groupStatements.add(trimmed);
                continue;
            }
            if (inGroupBlock && !trimmed.isEmpty()) {
                groupStatements.add("    " + trimmed);
            }
        }
        return groupStatements;
    }

    /**
     * Extracts main statements not contained in special blocks.
     *
     * @param figureDslCode the DSL code to analyze
     * @return list of main statements excluding declarations and special blocks
     */
    public List<String> getMainStatements(String figureDslCode) {
        List<String> mainStatements = new ArrayList<>();
        String[] lines = figureDslCode.split("\n");
        boolean inSpecialBlock = false;

        for (String line : lines) {
            String trimmed = line.trim();

            // Check if entering a special block
            if (trimmed.equals("before") || trimmed.equals("after") || trimmed.equals("group")) {
                inSpecialBlock = true;
                if (trimmed.equals("group")) {
                    mainStatements.add(trimmed);
                }
                continue;
            }

            // Check if exiting a special block
            if (trimmed.equals("endbefore") || trimmed.equals("endafter") || trimmed.equals("endgroup")) {
                inSpecialBlock = false;
                if (trimmed.equals("endgroup")) {
                    mainStatements.add(trimmed);
                }
                continue;
            }

            // Add statements that are not in special blocks and not declarations
            if (!inSpecialBlock && !trimmed.isEmpty() &&
                    !isDeclaration(trimmed) && !trimmed.startsWith("DSL version") &&
                    !trimmed.startsWith("DroneType")) {
                if (trimmed.equals("group")) {
                    mainStatements.add(trimmed);
                } else if (trimmed.startsWith("    ") && inSpecialBlock) {
                    mainStatements.add(trimmed);
                } else if (!trimmed.startsWith("    ")) {
                    mainStatements.add(trimmed);
                }
            }
        }
        return mainStatements;
    }

    private boolean isDeclaration(String line) {
        return line.startsWith("Position ") || line.startsWith("Velocity ") ||
                line.startsWith("Distance ") || line.startsWith("Line ") ||
                line.startsWith("Rectangle ") || line.startsWith("Circle ") ||
                line.startsWith("Circumference ");
    }

    private void findDroneTypeDeclarations(ParseTree tree, List<String> droneTypes) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        if (tree.getClass().getSimpleName().equals("DroneTypeDeclarationContext")) {
            Method idMethod = tree.getClass().getMethod("ID");
            Object idNode = idMethod.invoke(tree);
            if (idNode != null) {
                String droneName = ((org.antlr.v4.runtime.tree.TerminalNode) idNode).getSymbol().getText();
                droneTypes.add(droneName);
            }
        }

        for (int i = 0; i < tree.getChildCount(); i++) {
            findDroneTypeDeclarations(tree.getChild(i), droneTypes);
        }
    }

    private void findPositionDeclarations(ParseTree tree, Map<String, String> positions) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        if (tree.getClass().getSimpleName().equals("PositionDeclarationContext")) {
            Method idMethod = tree.getClass().getMethod("ID");
            Method coordinateMethod = tree.getClass().getMethod("coordinate");

            Object idNode = idMethod.invoke(tree);
            Object coordinateNode = coordinateMethod.invoke(tree);

            if (idNode != null && coordinateNode != null) {
                String positionName = ((org.antlr.v4.runtime.tree.TerminalNode) idNode).getSymbol().getText();
                String coordinateText = coordinateNode.toString();
                positions.put(positionName, coordinateText);
            }
        }

        for (int i = 0; i < tree.getChildCount(); i++) {
            findPositionDeclarations(tree.getChild(i), positions);
        }
    }

    private void findVelocityDeclarations(ParseTree tree, Map<String, String> velocities) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        if (tree.getClass().getSimpleName().equals("VelocityDeclarationContext")) {
            Method idMethod = tree.getClass().getMethod("ID");
            Method expressionMethod = tree.getClass().getMethod("expression");

            Object idNode = idMethod.invoke(tree);
            Object expressionNode = expressionMethod.invoke(tree);

            if (idNode != null && expressionNode != null) {
                String velocityName = ((org.antlr.v4.runtime.tree.TerminalNode) idNode).getSymbol().getText();
                String expressionText = expressionNode.toString();
                velocities.put(velocityName, expressionText);
            }
        }

        for (int i = 0; i < tree.getChildCount(); i++) {
            findVelocityDeclarations(tree.getChild(i), velocities);
        }
    }

    private void findDistanceDeclarations(ParseTree tree, Map<String, String> distances) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        if (tree.getClass().getSimpleName().equals("DistanceDeclarationContext")) {
            Method idMethod = tree.getClass().getMethod("ID");
            Method expressionMethod = tree.getClass().getMethod("expression");

            Object idNode = idMethod.invoke(tree);
            Object expressionNode = expressionMethod.invoke(tree);

            if (idNode != null && expressionNode != null) {
                String distanceName = ((org.antlr.v4.runtime.tree.TerminalNode) idNode).getSymbol().getText();
                String expressionText = expressionNode.toString();
                distances.put(distanceName, expressionText);
            }
        }

        for (int i = 0; i < tree.getChildCount(); i++) {
            findDistanceDeclarations(tree.getChild(i), distances);
        }
    }

    private void findShapeDeclarations(ParseTree tree, List<String> shapes) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        String className = tree.getClass().getSimpleName();
        if (className.equals("LineDeclarationContext") || className.equals("RectangleDeclarationContext")) {
            shapes.add(tree.getText());
        }

        for (int i = 0; i < tree.getChildCount(); i++) {
            findShapeDeclarations(tree.getChild(i), shapes);
        }
    }

    private void findStatements(ParseTree tree, List<String> statements) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        String className = tree.getClass().getSimpleName();
        if (className.equals("MethodCallContext") || className.equals("PauseStatementContext") ||
                className.equals("GroupBlockContext")) {
            statements.add(tree.getText());
        }

        for (int i = 0; i < tree.getChildCount(); i++) {
            findStatements(tree.getChild(i), statements);
        }
    }

    private String getVersionNumber(ParseTree tree) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        if (tree.getClass().getSimpleName().equals("VersionContext")) {
            Method versionMethod = tree.getClass().getMethod("VERSION_NUM");
            Object versionNode = versionMethod.invoke(tree);
            if (versionNode != null) {
                return ((org.antlr.v4.runtime.tree.TerminalNode) versionNode).getSymbol().getText();
            }
        }

        for (int i = 0; i < tree.getChildCount(); i++) {
            String version = getVersionNumber(tree.getChild(i));
            if (version != null) {
                return version;
            }
        }
        return null;
    }

}

