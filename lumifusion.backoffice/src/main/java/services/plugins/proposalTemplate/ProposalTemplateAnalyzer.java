package services.plugins.proposalTemplate;


import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;
import services.plugins.BaseG4Plugin;
import services.plugins.DSLAnalyzer;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ProposalTemplateAnalyzer extends BaseG4Plugin implements DSLAnalyzer {

    public ProposalTemplateAnalyzer(String grammarName, String grammarCode) throws Exception {
        super(grammarName, grammarCode, "showProposalAnalyzer");
    }

    @Override
    protected String getEntryPointMethodName() {
        return "proposta";
    }

    @Override
    public List<String> extractElements(String dslCode, String elementType) {
        List<String> elements = new ArrayList<>();

        // Análise específica para ShowProposalTemplate
        switch (elementType.toLowerCase()) {
            case "placeholders":
                elements.addAll(extractPlaceholders(dslCode));
                break;
            case "sections":
                elements.addAll(extractSections(dslCode));
                break;
            case "variables":
                elements.addAll(extractTemplateVariables(dslCode));
                break;
            case "blocks":
                elements.addAll(extractBlocks(dslCode));
                break;
            default:
                // Fallback para análise genérica usando AST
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
            case "metadata":
                elements.putAll(extractMetadata(dslCode));
                break;
            case "properties":
                elements.putAll(extractTemplateProperties(dslCode));
                break;
            case "configurations":
                elements.putAll(extractConfigurations(dslCode));
                break;
            default:
                // Fallback para análise genérica usando AST
                ParseTree tree = analyzeAndGetTree(dslCode);
                if (tree != null) {
                    findKeyValueElementsByType(tree, elementType, elements);
                }
        }

        return elements;
    }

    // Métodos específicos para ShowProposalTemplate
    private List<String> extractPlaceholders(String dslCode) {
        List<String> placeholders = new ArrayList<>();
        Pattern pattern = Pattern.compile("\\{\\{\\s*([^}]+)\\s*\\}\\}");
        Matcher matcher = pattern.matcher(dslCode);

        while (matcher.find()) {
            String placeholder = matcher.group(1).trim();
            if (!placeholders.contains(placeholder)) {
                placeholders.add(placeholder);
            }
        }

        return placeholders;
    }

    private List<String> extractSections(String dslCode) {
        List<String> sections = new ArrayList<>();
        Pattern pattern = Pattern.compile("\\[([^\\]]+)\\]");
        Matcher matcher = pattern.matcher(dslCode);

        while (matcher.find()) {
            sections.add(matcher.group(1).trim());
        }

        return sections;
    }

    private List<String> extractTemplateVariables(String dslCode) {
        List<String> variables = new ArrayList<>();
        Pattern pattern = Pattern.compile("\\$([a-zA-Z_][a-zA-Z0-9_]*)");
        Matcher matcher = pattern.matcher(dslCode);

        while (matcher.find()) {
            String var = matcher.group(1);
            if (!variables.contains(var)) {
                variables.add(var);
            }
        }

        return variables;
    }

    private List<String> extractBlocks(String dslCode) {
        List<String> blocks = new ArrayList<>();
        Pattern pattern = Pattern.compile("\\{%\\s*([^%]+)\\s*%\\}");
        Matcher matcher = pattern.matcher(dslCode);

        while (matcher.find()) {
            blocks.add(matcher.group(1).trim());
        }

        return blocks;
    }

    private Map<String, String> extractMetadata(String dslCode) {
        Map<String, String> metadata = new HashMap<>();
        Pattern pattern = Pattern.compile("@([a-zA-Z_][a-zA-Z0-9_]*)\\s*:\\s*([^\\n\\r]+)");
        Matcher matcher = pattern.matcher(dslCode);

        while (matcher.find()) {
            metadata.put(matcher.group(1), matcher.group(2).trim());
        }

        return metadata;
    }

    private Map<String, String> extractTemplateProperties(String dslCode) {
        Map<String, String> properties = new HashMap<>();
        Pattern pattern = Pattern.compile("\\.(title|author|version|description)\\s*=\\s*\"([^\"]+)\"");
        Matcher matcher = pattern.matcher(dslCode);

        while (matcher.find()) {
            properties.put(matcher.group(1), matcher.group(2));
        }

        return properties;
    }

    private Map<String, String> extractConfigurations(String dslCode) {
        Map<String, String> configs = new HashMap<>();
        Pattern pattern = Pattern.compile("config\\.([a-zA-Z_][a-zA-Z0-9_]*)\\s*=\\s*([^;\\n]+)");
        Matcher matcher = pattern.matcher(dslCode);

        while (matcher.find()) {
            configs.put(matcher.group(1), matcher.group(2).trim());
        }

        return configs;
    }

    // Métodos auxiliares para análise genérica via AST (similares aos da FigureDSLAnalyzer)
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
            } catch (Exception e) {
                // Ignora erros individuais
            }
        }

        for (int i = 0; i < tree.getChildCount(); i++) {
            findKeyValueElementsByType(tree.getChild(i), elementType, elements);
        }
    }

    private String extractTextFromNode(ParseTree tree) {
        try {
            String[] methodNames = {"ID", "getText", "toString"};
            for (String methodName : methodNames) {
                try {
                    Method method = tree.getClass().getMethod(methodName);
                    Object result = method.invoke(tree);
                    if (result instanceof TerminalNode) {
                        return ((TerminalNode) result).getSymbol().getText();
                    } else if (result instanceof String) {
                        return (String) result;
                    }
                } catch (Exception e) {
                    // Continua tentando
                }
            }
        } catch (Exception e) {
            // Ignora erros
        }
        return tree.getText();
    }

    private String extractIdentifier(ParseTree tree) {
        try {
            Method idMethod = tree.getClass().getMethod("ID");
            Object idNode = idMethod.invoke(tree);
            if (idNode instanceof TerminalNode) {
                return ((TerminalNode) idNode).getSymbol().getText();
            }
        } catch (Exception e) {
            // Tenta outros métodos comuns
        }
        return null;
    }

    private String extractValue(ParseTree tree) {
        try {
            String[] methodNames = {"expression", "coordinate", "value", "getText"};
            for (String methodName : methodNames) {
                try {
                    Method method = tree.getClass().getMethod(methodName);
                    Object result = method.invoke(tree);
                    if (result != null) {
                        return result.toString();
                    }
                } catch (Exception e) {
                    // Continua tentando
                }
            }
        } catch (Exception e) {
            // Ignora erros
        }
        return null;
    }
}
