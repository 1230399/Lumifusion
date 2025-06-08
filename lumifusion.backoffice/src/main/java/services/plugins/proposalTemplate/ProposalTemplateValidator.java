package services.plugins.proposalTemplate;

import services.plugins.BaseG4Plugin;
import services.plugins.DSLValidator;

public class ProposalTemplateValidator extends BaseG4Plugin implements DSLValidator {

    public ProposalTemplateValidator(String grammarName, String grammarCode) throws Exception {
        super(grammarName, grammarCode, "showProposalTemplate");
    }

    @Override
    protected String getEntryPointMethodName() {
        return "proposta"; // Entry point específico para ShowProposalTemplate
    }

    @Override
    public boolean validate(String dslCode) {
        try {
            if (dslCode == null || dslCode.trim().isEmpty()) {
                return false;
            }

            // Validação específica para ShowProposalTemplate
            if (!containsRequiredTemplateStructure(dslCode)) {
                return false;
            }
            return performGeneralValidation(dslCode);

        } catch (Exception e) {
            System.err.println("Erro na validação ShowProposalTemplate: " + e.getMessage());
            return false;
        }
    }

    @Override
    public void analyze(String dslCode) {
        try {
            System.out.println("=== Análise ShowProposalTemplate ===");
            System.out.println("Validando estrutura do template...");

            if (!containsRequiredTemplateStructure(dslCode)) {
                System.out.println("ERRO: Estrutura de template não encontrada ou inválida");
                return;
            }

            performGeneralAnalysis(dslCode, "ShowProposalTemplate");

        } catch (Exception e) {
            System.err.println("Erro na análise ShowProposalTemplate: " + e.getMessage());
        }
    }

    private boolean containsRequiredTemplateStructure(String dslCode) {
        return dslCode.contains("template") || dslCode.contains("proposal") ||
                dslCode.contains("{{") || dslCode.contains("}}");
    }

    private boolean performGeneralValidation(String dslCode) throws Exception {
        Object[] lexerParser = createLexerAndParser(dslCode);
        var parser = (org.antlr.v4.runtime.Parser) lexerParser[1];
        var entryPoint = parserClass.getMethod(getEntryPointMethodName());
        var tree = entryPoint.invoke(parser);

        return parser.getNumberOfSyntaxErrors() == 0 && tree != null;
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

