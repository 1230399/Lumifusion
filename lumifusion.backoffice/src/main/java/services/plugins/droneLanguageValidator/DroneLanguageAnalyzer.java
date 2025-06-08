package services.plugins.droneLanguageValidator;

import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;
import services.plugins.BaseG4Plugin;
import services.plugins.DSLAnalyzer;

import java.lang.reflect.Method;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DroneLanguageAnalyzer extends BaseG4Plugin implements DSLAnalyzer {

    public DroneLanguageAnalyzer(String grammarName, String grammarCode) throws Exception {
        super(grammarName, grammarCode, "droneLanguageAnalyzer");
    }

    @Override
    protected String getEntryPointMethodName() {
        return "program";
    }

    @Override
    public List<String> extractElements(String dslCode, String elementType) {
        List<String> elements = new ArrayList<>();

        switch (elementType.toLowerCase()) {
            case "commands":
                elements.addAll(extractCommands(dslCode));
                break;
            case "variables":
                elements.addAll(extractVariables(dslCode));
                break;
            case "coordinates":
                elements.addAll(extractCoordinates(dslCode));
                break;
            case "functions":
                elements.addAll(extractFunctions(dslCode));
                break;
            case "drones":
                elements.addAll(extractDroneReferences(dslCode));
                break;
            case "movements":
                elements.addAll(extractMovements(dslCode));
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
                elements.putAll(extractDroneProperties(dslCode));
                break;
            case "commandparams":
                elements.putAll(extractCommandParameters(dslCode));
                break;
            case "functions":
                elements.putAll(extractFunctionDefinitions(dslCode));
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

    // --- Métodos específicos para DroneLanguage ---

    private String extractDSLVersion(String dslCode) {
        Pattern pattern = Pattern.compile("version\\s+([\\d\\.]+)");
        Matcher matcher = pattern.matcher(dslCode);
        return matcher.find() ? matcher.group(1) : null;
    }

    private List<String> extractCommands(String dslCode) {
        List<String> commands = new ArrayList<>();
        Pattern pattern = Pattern.compile("\\b(move|rotate|hover|land|takeoff|setSpeed|setAltitude)\\s*\\(");
        Matcher matcher = pattern.matcher(dslCode);
        while (matcher.find()) {
            commands.add(matcher.group(1));
        }
        return commands;
    }

    private List<String> extractVariables(String dslCode) {
        List<String> variables = new ArrayList<>();
        Pattern pattern = Pattern.compile("\\b([a-zA-Z_][a-zA-Z0-9_]*)\\s*[=:]");
        Matcher matcher = pattern.matcher(dslCode);
        while (matcher.find()) {
            String var = matcher.group(1);
            if (!variables.contains(var)) {
                variables.add(var);
            }
        }
        return variables;
    }

    private List<String> extractCoordinates(String dslCode) {
        List<String> coordinates = new ArrayList<>();
        Pattern pattern = Pattern.compile("\\(([-\\d\\.]+),\\s*([-\\d\\.]+),\\s*([-\\d\\.]+)\\)");
        Matcher matcher = pattern.matcher(dslCode);
        while (matcher.find()) {
            coordinates.add("(" + matcher.group(1) + "," + matcher.group(2) + "," + matcher.group(3) + ")");
        }
        return coordinates;
    }

    private List<String> extractFunctions(String dslCode) {
        List<String> functions = new ArrayList<>();
        Pattern pattern = Pattern.compile("function\\s+(\\w+)\\s*\\(");
        Matcher matcher = pattern.matcher(dslCode);
        while (matcher.find()) {
            functions.add(matcher.group(1));
        }
        return functions;
    }

    private List<String> extractDroneReferences(String dslCode) {
        List<String> drones = new ArrayList<>();
        Pattern pattern = Pattern.compile("drone\\s+(\\w+)|\\b(\\w+)\\.(?:move|rotate|hover)");
        Matcher matcher = pattern.matcher(dslCode);
        while (matcher.find()) {
            String drone = matcher.group(1) != null ? matcher.group(1) : matcher.group(2);
            if (drone != null && !drones.contains(drone)) {
                drones.add(drone);
            }
        }
        return drones;
    }

    private List<String> extractMovements(String dslCode) {
        List<String> movements = new ArrayList<>();
        Pattern pattern = Pattern.compile("\\.(move|rotate|hover|land|takeoff)\\s*\\([^)]*\\)");
        Matcher matcher = pattern.matcher(dslCode);
        while (matcher.find()) {
            movements.add(matcher.group(0));
        }
        return movements;
    }

    private Map<String, String> extractVariableAssignments(String dslCode) {
        Map<String, String> assignments = new HashMap<>();
        Pattern pattern = Pattern.compile("\\b([a-zA-Z_][a-zA-Z0-9_]*)\\s*[=:]\\s*([^;\\n]+)");
        Matcher matcher = pattern.matcher(dslCode);
        while (matcher.find()) {
            assignments.put(matcher.group(1).trim(), matcher.group(2).trim());
        }
        return assignments;
    }

    private Map<String, String> extractDroneProperties(String dslCode) {
        Map<String, String> properties = new HashMap<>();
        Pattern pattern = Pattern.compile("\\.(speed|altitude|battery|status)\\s*[=:]\\s*([^;\\n]+)");
        Matcher matcher = pattern.matcher(dslCode);
        while (matcher.find()) {
            properties.put(matcher.group(1), matcher.group(2).trim());
        }
        return properties;
    }

    private Map<String, String> extractCommandParameters(String dslCode) {
        Map<String, String> params = new HashMap<>();
        Pattern pattern = Pattern.compile("(\\w+)\\s*\\(([^)]*)\\)");
        Matcher matcher = pattern.matcher(dslCode);
        while (matcher.find()) {
            String command = matcher.group(1);
            String parameters = matcher.group(2);
            params.put(command, parameters);
        }
        return params;
    }

    private Map<String, String> extractFunctionDefinitions(String dslCode) {
        Map<String, String> functions = new HashMap<>();
        Pattern pattern = Pattern.compile("function\\s+(\\w+)\\s*\\(([^)]*)\\)\\s*\\{([^}]*)\\}");
        Matcher matcher = pattern.matcher(dslCode);
        while (matcher.find()) {
            String functionName = matcher.group(1);
            String params = matcher.group(2);
            String body = matcher.group(3);
            functions.put(functionName, "(" + params + ") { " + body.trim() + " }");
        }
        return functions;
    }

    private Map<String, String> extractBlocks(String dslCode) {
        Map<String, String> blocks = new HashMap<>();
        String[] types = {"sequence", "parallel", "loop", "if", "while"};
        for (String type : types) {
            Pattern pattern = Pattern.compile(type + "\\s*\\{([^}]*)\\}", Pattern.DOTALL);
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
