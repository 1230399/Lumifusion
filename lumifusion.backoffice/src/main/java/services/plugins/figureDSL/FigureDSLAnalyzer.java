package services.plugins.figureDSL;

import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;
import services.plugins.BaseG4Plugin;
import services.plugins.DSLAnalyzer;

import java.lang.reflect.Method;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FigureDSLAnalyzer extends BaseG4Plugin implements DSLAnalyzer {

    public FigureDSLAnalyzer(String grammarName, String grammarCode) throws Exception {
        super(grammarName, grammarCode, "figureDSLAnalyzer");
    }

    @Override
    protected String getEntryPointMethodName() {
        return "prog";
    }

    @Override
    public List<String> extractElements(String dslCode, String elementType) {
        List<String> elements = new ArrayList<>();

        switch (elementType.toLowerCase()) {
            case "figures":
                elements.addAll(extractFigures(dslCode));
                break;
            case "coordinates":
                elements.addAll(extractCoordinates(dslCode));
                break;
            case "variables":
                elements.addAll(extractVariables(dslCode));
                break;
            case "drones":
                elements.addAll(extractDroneTypes(dslCode));
                break;
            case "pauses":
                elements.addAll(extractPauses(dslCode));
                break;
            case "dslversion":
                String version = extractDSLVersion(dslCode);
                if (version != null) elements.add(version);
                break;
            default:
                ParseTree tree = analyzeAndGetTree(dslCode);
                if (tree != null) {
                    findElementsByType(tree, elementType, elements);
                }
        }

        return elements;
    }

    @Override
    public Map<String, String> extractKeyValueElements(String dslCode, String elementType) {
        Map<String, String> elements = new HashMap<>();

        switch (elementType.toLowerCase()) {
            case "assignments":
                elements.putAll(extractVariableAssignments(dslCode));
                break;
            case "properties":
                elements.putAll(extractFigureProperties(dslCode));
                break;
            case "figureinstances":
                elements.putAll(extractFigureInstances(dslCode));
                break;
            case "figureactions":
                elements = extractFigureActions(dslCode);
                break;
            case "blocks":
                elements = extractBlocks(dslCode);
                break;
            default:
                ParseTree tree = analyzeAndGetTree(dslCode);
                if (tree != null) {
                    findKeyValueElementsByType(tree, elementType, elements);
                }
        }

        return elements;
    }

    // --- Métodos específicos para FigureDSL ---

    private String extractDSLVersion(String dslCode) {
        Pattern pattern = Pattern.compile("DSL\\s+version\\s+([\\d\\.]+);");
        Matcher matcher = pattern.matcher(dslCode);
        return matcher.find() ? matcher.group(1) : null;
    }

    private List<String> extractDroneTypes(String dslCode) {
        List<String> types = new ArrayList<>();
        Pattern pattern = Pattern.compile("DroneType\\s+(\\w+);");
        Matcher matcher = pattern.matcher(dslCode);
        while (matcher.find()) {
            types.add(matcher.group(1));
        }
        return types;
    }

    private List<String> extractFigures(String dslCode) {
        List<String> figures = new ArrayList<>();
        Pattern pattern = Pattern.compile("\\b(circle|rectangle|line|polygon|circumference)\\s*\\(");
        Matcher matcher = pattern.matcher(dslCode);
        while (matcher.find()) {
            figures.add(matcher.group(1));
        }
        return figures;
    }

    private List<String> extractCoordinates(String dslCode) {
        List<String> coordinates = new ArrayList<>();
        Pattern pattern = Pattern.compile("\\((\\d+),\\s*(\\d+),\\s*(\\d+)\\)");
        Matcher matcher = pattern.matcher(dslCode);
        while (matcher.find()) {
            coordinates.add("(" + matcher.group(1) + "," + matcher.group(2) + "," + matcher.group(3) + ")");
        }
        return coordinates;
    }

    private List<String> extractVariables(String dslCode) {
        List<String> variables = new ArrayList<>();
        Pattern pattern = Pattern.compile("\\b([a-zA-Z_][a-zA-Z0-9_]*)\\s*=");
        Matcher matcher = pattern.matcher(dslCode);
        while (matcher.find()) {
            String var = matcher.group(1);
            if (!variables.contains(var)) {
                variables.add(var);
            }
        }
        return variables;
    }

    private Map<String, String> extractVariableAssignments(String dslCode) {
        Map<String, String> assignments = new HashMap<>();
        Pattern pattern = Pattern.compile("\\b([a-zA-Z_][a-zA-Z0-9_]*)\\s*=\\s*([^;\\n]+)");
        Matcher matcher = pattern.matcher(dslCode);
        while (matcher.find()) {
            assignments.put(matcher.group(1).trim(), matcher.group(2).trim());
        }
        return assignments;
    }

    private Map<String, String> extractFigureProperties(String dslCode) {
        Map<String, String> properties = new HashMap<>();
        Pattern pattern = Pattern.compile("\\.(color|size|width|height)\\s*=\\s*([^;\\n]+)");
        Matcher matcher = pattern.matcher(dslCode);
        while (matcher.find()) {
            properties.put(matcher.group(1), matcher.group(2).trim());
        }
        return properties;
    }

    private Map<String, String> extractFigureInstances(String dslCode) {
        Map<String, String> figures = new HashMap<>();
        Pattern pattern = Pattern.compile("(Line|Rectangle|Circle|Circumference)\\s+(\\w+)\\s*\\(([^)]*)\\);");
        Matcher matcher = pattern.matcher(dslCode);
        while (matcher.find()) {
            String type = matcher.group(1);
            String name = matcher.group(2);
            String args = matcher.group(3);
            figures.put(name, type + "(" + args + ")");
        }
        return figures;
    }

    private Map<String, String> extractFigureActions(String dslCode) {
        Map<String, String> actionsMap = new HashMap<>();
        Pattern pattern = Pattern.compile("(\\w+)\\.(\\w+)\\(([^)]*)\\);?");
        Matcher matcher = pattern.matcher(dslCode);
        while (matcher.find()) {
            String variable = matcher.group(1);
            String method = matcher.group(2);
            String params = matcher.group(3);
            String action = method + "(" + params + ")";
            actionsMap.merge(variable, action, (oldVal, newVal) -> oldVal + "; " + newVal);
        }
        return actionsMap;
    }

    private List<String> extractPauses(String dslCode) {
        List<String> pauses = new ArrayList<>();
        Pattern pattern = Pattern.compile("pause\\((\\d+)\\);");
        Matcher matcher = pattern.matcher(dslCode);
        while (matcher.find()) {
            pauses.add(matcher.group(1));
        }
        return pauses;
    }

    private Map<String, String> extractBlocks(String dslCode) {
        Map<String, String> blocks = new HashMap<>();
        String[] types = {"before", "after", "group"};
        for (String type : types) {
            Pattern pattern = Pattern.compile(type + "\\s*(.*?)\\s*end" + type, Pattern.DOTALL);
            Matcher matcher = pattern.matcher(dslCode);
            int count = 1;
            while (matcher.find()) {
                blocks.put(type + "_" + count, matcher.group(1).trim());
                count++;
            }
        }
        return blocks;
    }

    // --- Métodos auxiliares via AST (fallback) ---

    private void findElementsByType(ParseTree tree, String elementType, List<String> elements) {
        String className = tree.getClass().getSimpleName();
        if (className.toLowerCase().contains(elementType.toLowerCase())) {
            String text = extractTextFromNode(tree);
            if (text != null && !elements.contains(text)) {
                elements.add(text);
            }
        }
        for (int i = 0; i < tree.getChildCount(); i++) {
            findElementsByType(tree.getChild(i), elementType, elements);
        }
    }

    private void findKeyValueElementsByType(ParseTree tree, String elementType, Map<String, String> elements) {
        String className = tree.getClass().getSimpleName();
        if (className.toLowerCase().contains(elementType.toLowerCase())) {
            try {
                String key = extractIdentifier(tree);
                String value = extractValue(tree);
                if (key != null && value != null) {
                    elements.put(key, value);
                }
            } catch (Exception ignored) {}
        }
        for (int i = 0; i < tree.getChildCount(); i++) {
            findKeyValueElementsByType(tree.getChild(i), elementType, elements);
        }
    }

    private String extractTextFromNode(ParseTree tree) {
        try {
            for (String methodName : new String[]{"ID", "getText", "toString"}) {
                try {
                    Method method = tree.getClass().getMethod(methodName);
                    Object result = method.invoke(tree);
                    if (result instanceof TerminalNode) {
                        return ((TerminalNode) result).getSymbol().getText();
                    } else if (result instanceof String) {
                        return (String) result;
                    }
                } catch (Exception ignored) {}
            }
        } catch (Exception ignored) {}
        return tree.getText();
    }

    private String extractIdentifier(ParseTree tree) {
        try {
            Method idMethod = tree.getClass().getMethod("ID");
            Object idNode = idMethod.invoke(tree);
            if (idNode instanceof TerminalNode) {
                return ((TerminalNode) idNode).getSymbol().getText();
            }
        } catch (Exception ignored) {}
        return null;
    }

    private String extractValue(ParseTree tree) {
        try {
            for (String methodName : new String[]{"expression", "coordinate", "value", "getText"}) {
                try {
                    Method method = tree.getClass().getMethod(methodName);
                    Object result = method.invoke(tree);
                    if (result != null) {
                        return result.toString();
                    }
                } catch (Exception ignored) {}
            }
        } catch (Exception ignored) {}
        return null;
    }
}
