package services.plugins;

import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GenericDSLValidator extends BaseG4Plugin implements DSLValidator, DSLAnalyzer {

    private final String entryPointMethod;

    public GenericDSLValidator(String grammarName, String grammarCode, String entryPointMethod) throws Exception {
        super(grammarName, grammarCode, "genericDSL");
        this.entryPointMethod = entryPointMethod;
    }

    @Override
    protected String getEntryPointMethodName() {
        return entryPointMethod;
    }

    @Override
    public boolean validate(String dslCode) {
        try {
            if (dslCode == null || dslCode.trim().isEmpty()) {
                return false;
            }

            Object[] lexerParser = createLexerAndParser(dslCode);
            Parser parser = (Parser) lexerParser[1];
            Method entryPoint = parserClass.getMethod(getEntryPointMethodName());
            ParseTree tree = (ParseTree) entryPoint.invoke(parser);

            return parser.getNumberOfSyntaxErrors() == 0 && tree != null;

        } catch (Exception e) {
            System.err.println("Erro na validação: " + e.getMessage());
            return false;
        }
    }

    @Override
    public void analyze(String dslCode) {
        try {
            ParseTree tree = analyzeAndGetTree(dslCode);
            if (tree != null) {
                System.out.println("=== Análise DSL ===");
                System.out.println("Gramática: " + grammarName);
                System.out.println("Árvore gerada com sucesso");
                System.out.println("Número de nós: " + countNodes(tree));
                printTreeStructure(tree, 0);
            } else {
                System.out.println("Falha na análise - árvore não gerada");
            }
        } catch (Exception e) {
            System.err.println("Erro na análise: " + e.getMessage());
        }
    }

    @Override
    public List<String> extractElements(String dslCode, String elementType) {
        List<String> elements = new ArrayList<>();
        ParseTree tree = analyzeAndGetTree(dslCode);
        if (tree != null) {
            findElementsByType(tree, elementType, elements);
        }
        return elements;
    }

    @Override
    public Map<String, String> extractKeyValueElements(String dslCode, String elementType) {
        Map<String, String> elements = new HashMap<>();
        ParseTree tree = analyzeAndGetTree(dslCode);
        if (tree != null) {
            findKeyValueElementsByType(tree, elementType, elements);
        }
        return elements;
    }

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
            // Tenta diferentes métodos comuns para extrair texto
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
        return tree.getText(); // Fallback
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
            // Tenta diferentes métodos para extrair valores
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

    private int countNodes(ParseTree tree) {
        int count = 1;
        for (int i = 0; i < tree.getChildCount(); i++) {
            count += countNodes(tree.getChild(i));
        }
        return count;
    }

    private void printTreeStructure(ParseTree tree, int depth) {
        String indent = "  ".repeat(depth);
        System.out.println(indent + tree.getClass().getSimpleName() + ": " + tree.getText());
        for (int i = 0; i < tree.getChildCount() && depth < 3; i++) {
            printTreeStructure(tree.getChild(i), depth + 1);
        }
    }
}