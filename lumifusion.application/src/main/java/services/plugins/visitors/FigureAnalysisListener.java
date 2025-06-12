package services.plugins.visitors;

import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.ErrorNode;
import org.antlr.v4.runtime.tree.ParseTreeListener;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.util.*;

/**
 * ANTLR Listener for analyzing figure DSL content and extracting components
 * This listener walks through the parse tree and collects all relevant information
 * needed to generate the complete show DSL.
 */
public class FigureAnalysisListener implements ParseTreeListener {

    private final FigureAnalysisResult result;
    private boolean inBeforeBlock = false;
    private boolean inAfterBlock = false;
    private boolean inGroupBlock = false;

    public FigureAnalysisListener() {
        this.result = new FigureAnalysisResult();
    }

    public FigureAnalysisResult getResult() {
        return result;
    }

    @Override
    public void visitTerminal(TerminalNode node) {
        // Handle terminal nodes - useful for extracting specific tokens
    }

    @Override
    public void visitErrorNode(ErrorNode node) {
        // Handle error nodes if needed
    }

    @Override
    public void enterEveryRule(ParserRuleContext ctx) {
        String ruleName = ctx.getClass().getSimpleName();
        String text = ctx.getText();

        // Handle different rule types based on your DSLSHOW grammar
        switch (ruleName) {
            case "PositionDeclarationContext":
                handlePositionDeclaration(ctx);
                break;
            case "VelocityDeclarationContext":
                handleVelocityDeclaration(ctx);
                break;
            case "DistanceDeclarationContext":
                handleDistanceDeclaration(ctx);
                break;
            case "LineDeclarationContext":
            case "RectangleDeclarationContext":
            case "CircleDeclarationContext":
            case "CircumferenceDeclarationContext":
                handleShapeDeclaration(ctx);
                break;
            case "DroneTypeDeclarationContext":
                handleDroneTypeDeclaration(ctx);
                break;
            case "BeforeBlockContext":
                inBeforeBlock = true;
                break;
            case "AfterBlockContext":
                inAfterBlock = true;
                break;
            case "GroupBlockContext":
                inGroupBlock = true;
                break;
            case "MethodCallContext":
                handleMethodCall(ctx);
                break;
            case "PauseStatementContext":
                handlePauseStatement(ctx);
                break;
        }
    }

    @Override
    public void exitEveryRule(ParserRuleContext ctx) {
        String ruleName = ctx.getClass().getSimpleName();

        // Handle exits from blocks
        switch (ruleName) {
            case "BeforeBlockContext":
                inBeforeBlock = false;
                break;
            case "AfterBlockContext":
                inAfterBlock = false;
                break;
            case "GroupBlockContext":
                inGroupBlock = false;
                break;
        }
    }

    /**
     * Handles position declarations like: Position pos1 = (1,2,3);
     */
    private void handlePositionDeclaration(ParserRuleContext ctx) {
        try {
            String text = ctx.getText();
            // Extract position name and value using the context children
            if (ctx.getChildCount() >= 4) {
                String posName = ctx.getChild(1).getText(); // Position name
                String posValue = extractValueFromDeclaration(ctx, 3); // Value after '='
                result.positions.put(posName, posValue);
            }
        } catch (Exception e) {
            // Fallback to text parsing if context parsing fails
            parsePositionFromText(ctx.getText());
        }
    }

    /**
     * Handles velocity declarations like: Velocity v1 = 10;
     */
    private void handleVelocityDeclaration(ParserRuleContext ctx) {
        try {
            String text = ctx.getText();
            if (ctx.getChildCount() >= 4) {
                String velName = ctx.getChild(1).getText();
                String velValue = extractValueFromDeclaration(ctx, 3);
                result.velocities.put(velName, velValue);
            }
        } catch (Exception e) {
            parseVelocityFromText(ctx.getText());
        }
    }

    /**
     * Handles distance declarations like: Distance d1 = 5;
     */
    private void handleDistanceDeclaration(ParserRuleContext ctx) {
        try {
            if (ctx.getChildCount() >= 4) {
                String distName = ctx.getChild(1).getText();
                String distValue = extractValueFromDeclaration(ctx, 3);
                result.distances.put(distName, distValue);
            }
        } catch (Exception e) {
            parseDistanceFromText(ctx.getText());
        }
    }

    /**
     * Handles shape declarations like: Line l1(pos, length, droneType);
     */
    private void handleShapeDeclaration(ParserRuleContext ctx) {
        String shapeText = ctx.getText();

        // FIX: Adicionar espaço entre tipo e nome da shape
        String formattedShape = formatShapeWithSpace(shapeText);
        result.shapes.add(formatShapeDeclaration(formattedShape));

        // Extract drone type from shape (usually the last parameter)
        extractDroneTypeFromShape(shapeText);
    }

    /**
     * Adiciona espaço entre o tipo da shape e o nome
     */
    private String formatShapeWithSpace(String shapeText) {
        // Patterns: LineaLine -> Line aLine, RectangleaRectangle -> Rectangle aRectangle
        if (shapeText.matches("Line[a-zA-Z].*")) {
            return shapeText.replaceFirst("Line([a-zA-Z])", "Line $1");
        } else if (shapeText.matches("Rectangle[a-zA-Z].*")) {
            return shapeText.replaceFirst("Rectangle([a-zA-Z])", "Rectangle $1");
        } else if (shapeText.matches("Circle[a-zA-Z].*")) {
            return shapeText.replaceFirst("Circle([a-zA-Z])", "Circle $1");
        } else if (shapeText.matches("Circumference[a-zA-Z].*")) {
            return shapeText.replaceFirst("Circumference([a-zA-Z])", "Circumference $1");
        }
        return shapeText;
    }

    /**
     * Handles drone type declarations like: DroneType myDrone;
     */
    private void handleDroneTypeDeclaration(ParserRuleContext ctx) {
        if (ctx.getChildCount() >= 2) {
            String droneType = ctx.getChild(1).getText();
            result.droneTypes.add(droneType);
        }
    }

    /**
     * Handles method calls like: drone1.move(...);
     */
    private void handleMethodCall(ParserRuleContext ctx) {
        String methodCall = ctx.getText();
        addStatementToCurrentBlock(methodCall);
    }

    /**
     * Handles pause statements like: pause(10);
     */
    private void handlePauseStatement(ParserRuleContext ctx) {
        String pauseText = formatStatement(ctx.getText());
        result.pauseStatement = pauseText;
        addStatementToCurrentBlock(pauseText);
    }

    /**
     * Extracts value from declaration context (after '=' sign)
     */
    private String extractValueFromDeclaration(ParserRuleContext ctx, int valueStartIndex) {
        StringBuilder value = new StringBuilder();
        for (int i = valueStartIndex; i < ctx.getChildCount() - 1; i++) { // -1 to skip ';'
            value.append(ctx.getChild(i).getText());
        }
        return value.toString();
    }

    /**
     * Adds statement to the appropriate block based on current context
     */
    private void addStatementToCurrentBlock(String statement) {
        String formattedStatement = formatStatement(statement);


        if (statement.contains("DSL") || statement.contains("version")) {
            return; // Ignora estas linhas
        }

        if (inBeforeBlock) {
            result.beforeStatements.add(formattedStatement);
        } else if (inAfterBlock) {
            result.afterStatements.add(formattedStatement);
        } else {
            result.mainStatements.add(formattedStatement);
        }
    }

    /**
     * Formats statement text for proper DSL output
     */
    private String formatStatement(String statement) {
        if (!statement.endsWith(";")) {
            statement += ";";
        }
        return statement;
    }

    /**
     * Formats shape declaration for proper DSL output
     */
    private String formatShapeDeclaration(String shape) {
        if (!shape.endsWith(";")) {
            shape += ";";
        }
        return shape;
    }

    /**
     * Extracts drone type from shape declaration (typically the last parameter)
     */
    private void extractDroneTypeFromShape(String shapeDeclaration) {
        // Pattern to match the last parameter in parentheses
        String[] parts = shapeDeclaration.split("[(),]");
        if (parts.length > 0) {
            String lastPart = parts[parts.length - 2].trim(); // -2 because last is empty after ';'
            if (lastPart.matches("[a-zA-Z][a-zA-Z0-9]*")) {
                result.droneTypes.add(lastPart);
            }
        }
    }

    /**
     * Fallback methods for text-based parsing when context parsing fails
     */
    private void parsePositionFromText(String text) {
        // Position pos1 = (1,2,3);
        String[] parts = text.split("=");
        if (parts.length == 2) {
            String name = parts[0].replace("Position", "").trim();
            String value = parts[1].replace(";", "").trim();
            result.positions.put(name, value);
        }
    }

    private void parseVelocityFromText(String text) {
        String[] parts = text.split("=");
        if (parts.length == 2) {
            String name = parts[0].replace("Velocity", "").trim();
            String value = parts[1].replace(";", "").trim();
            result.velocities.put(name, value);
        }
    }

    private void parseDistanceFromText(String text) {
        String[] parts = text.split("=");
        if (parts.length == 2) {
            String name = parts[0].replace("Distance", "").trim();
            String value = parts[1].replace(";", "").trim();
            result.distances.put(name, value);
        }
    }

    /**
     * Result class to hold all extracted information from figure analysis
     */
    public static class FigureAnalysisResult {
        public Map<String, String> positions = new LinkedHashMap<>();
        public Map<String, String> velocities = new LinkedHashMap<>();
        public Map<String, String> distances = new LinkedHashMap<>();
        public List<String> shapes = new ArrayList<>();
        public Set<String> droneTypes = new LinkedHashSet<>();
        public List<String> beforeStatements = new ArrayList<>();
        public List<String> mainStatements = new ArrayList<>();
        public List<String> afterStatements = new ArrayList<>();
        public String pauseStatement;

        /**
         * Merges another result into this one (useful for combining multiple figures)
         */
        public void merge(FigureAnalysisResult other) {
            this.positions.putAll(other.positions);
            this.velocities.putAll(other.velocities);
            this.distances.putAll(other.distances);
            this.shapes.addAll(other.shapes);
            this.droneTypes.addAll(other.droneTypes);
            this.beforeStatements.addAll(other.beforeStatements);
            this.mainStatements.addAll(other.mainStatements);
            this.afterStatements.addAll(other.afterStatements);
            if (other.pauseStatement != null) {
                this.pauseStatement = other.pauseStatement;
            }
        }

        /**
         * Checks if this result contains any meaningful data
         */
        public boolean isEmpty() {
            return positions.isEmpty() && velocities.isEmpty() && distances.isEmpty() &&
                    shapes.isEmpty() && droneTypes.isEmpty() && beforeStatements.isEmpty() &&
                    mainStatements.isEmpty() && afterStatements.isEmpty() && pauseStatement == null;
        }
    }
}