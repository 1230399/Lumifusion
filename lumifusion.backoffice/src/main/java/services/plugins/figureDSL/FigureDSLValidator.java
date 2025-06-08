package services.plugins.figureDSL;

import services.plugins.BaseG4Plugin;
import services.plugins.DSLValidator;
import utils.NotificationService;

import java.util.regex.Pattern;

public class FigureDSLValidator extends BaseG4Plugin implements DSLValidator {

    // Pattern compilado para melhor performance
    private static final Pattern DSL_VERSION_PATTERN = Pattern.compile(
        "DSL\\s+version\\s+[\\d\\.]+",
        Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );

    public FigureDSLValidator(String grammarName, String grammarCode) throws Exception {
        super(grammarName, grammarCode, "figureDSL");
    }

    @Override
    protected String getEntryPointMethodName() {
        return "prog";
    }

    @Override
    public boolean validate(String dslCode) {
        try {
            if (dslCode == null || dslCode.trim().isEmpty()) {
                return false;
            }

            // Validação específica para FigureDSL
            if (!containsRequiredDSLVersion(dslCode)) {
                return false;
            }

            return performGeneralValidation(dslCode);

        } catch (Exception e) {
            NotificationService.error("Error validating FigureDSL: " + e.getMessage());
            return false; // Retorna false em vez de lançar exceção
        }
    }

    @Override
    public void analyze(String dslCode) {
        try {

            if (!containsRequiredDSLVersion(dslCode)) {
                return;
            }

            performGeneralAnalysis(dslCode, "FigureDSL");

        } catch (Exception e) {
            NotificationService.error("Error analyzing FigureDSL: " + e.getMessage());
        }
    }

    private boolean containsRequiredDSLVersion(String dslCode) {

        boolean method1 = DSL_VERSION_PATTERN.matcher(dslCode).find();

        boolean containsDSL = dslCode.toLowerCase().contains("dsl");
        boolean containsVersion = dslCode.toLowerCase().contains("version");
        boolean hasVersionNumber = Pattern.compile("[\\d\\.]+").matcher(dslCode).find();

        boolean method2 = containsDSL && containsVersion && hasVersionNumber;


        boolean method3 = Pattern.compile("(?i)(?s).*dsl.*version.*[\\d\\.]+.*")
                                .matcher(dslCode).matches();

        boolean result = method1 || method2 || method3;

        return result;
    }

    private boolean performGeneralValidation(String dslCode) {
        try {
            Object[] lexerParser = createLexerAndParser(dslCode);
            var parser = (org.antlr.v4.runtime.Parser) lexerParser[1];

            // Configurar listener de erro personalizado
            parser.removeErrorListeners();
            parser.addErrorListener(new org.antlr.v4.runtime.BaseErrorListener() {
                @Override
                public void syntaxError(org.antlr.v4.runtime.Recognizer<?, ?> recognizer,
                                      Object offendingSymbol, int line, int charPositionInLine,
                                      String msg, org.antlr.v4.runtime.RecognitionException e) {
                    System.err.println("Erro de sintaxe na linha " + line + ":" + charPositionInLine + " - " + msg);
                }
            });

            var entryPoint = parserClass.getMethod(getEntryPointMethodName());
            var tree = entryPoint.invoke(parser);

            int errorCount = parser.getNumberOfSyntaxErrors();
            boolean hasTree = tree != null;


            return errorCount == 0 && hasTree;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void performGeneralAnalysis(String dslCode, String dslType) {
        var tree = analyzeAndGetTree(dslCode);
        if (tree != null) {
            System.out.println("Tipo DSL: " + dslType);
            System.out.println("Gramática: " + grammarName);
            System.out.println("Árvore gerada com sucesso");
            System.out.println("Número de nós: " + countNodes(tree));
        } else {
            System.out.println("Falha na análise - árvore não gerada");
        }
    }

    private int countNodes(org.antlr.v4.runtime.tree.ParseTree tree) {
        int count = 1;
        for (int i = 0; i < tree.getChildCount(); i++) {
            count += countNodes(tree.getChild(i));
        }
        return count;
    }


}