package services.plugins.showProposalValidator;

import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;
import services.plugins.BaseAntlrPlugin;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Implementação do plugin para validação e análise de templates de propostas de show.
 * Utiliza a gramática ProposalLanguageS3.g4 para parsing e análise estrutural.
 */
public class ShowProposalTemplatePluginImpl extends BaseAntlrPlugin implements ShowProposalTemplatePlugin {

    /**
     * Constrói um novo plugin para templates de propostas de show.
     *
     * @param grammarFilePath o caminho para a gramática ANTLR (arquivo .g4)
     * @throws Exception se a geração da gramática, compilação ou carregamento de classe falhar
     */
    public ShowProposalTemplatePluginImpl(String grammarFilePath) throws Exception {
        super(grammarFilePath, "proposalTemplateAntlr");
    }

    /**
     * Construtor de conveniência que usa o caminho padrão da gramática.
     *
     * @throws Exception se a geração da gramática, compilação ou carregamento de classe falhar
     */
    public ShowProposalTemplatePluginImpl() throws Exception {
        this("lumifusion.proposal/ProposalLanguageS3.g4");
    }

    @Override
    protected String getEntryPointMethodName() {
        return "template";
    }

    @Override
    public boolean validate(String proposalTemplate) {
        try {
            // Validação básica de entrada
            if (proposalTemplate == null || proposalTemplate.trim().isEmpty()) {
                return false;
            }

            Object[] lexerParser = createLexerAndParser(proposalTemplate);
            org.antlr.v4.runtime.Parser parser = (org.antlr.v4.runtime.Parser) lexerParser[1];

            // Executa o parsing
            Method entryPoint = parserClass.getMethod(getEntryPointMethodName());
            ParseTree tree = (ParseTree) entryPoint.invoke(parser);

            // Verifica se houve erros sintáticos
            boolean hasNoSyntaxErrors = parser.getNumberOfSyntaxErrors() == 0;

            // Validação adicional: verifica se a árvore foi gerada corretamente
            boolean hasValidTree = tree != null && tree.getChildCount() > 0;

            return hasNoSyntaxErrors && hasValidTree;

        } catch (Exception e) {
            // Log do erro para debugging (opcional)
            System.err.println("Erro durante validação: " + e.getMessage());
            return false;
        }
    }

    @Override
    public void analyze(String proposalTemplate) {
        try {
            Object[] lexerParser = createLexerAndParser(proposalTemplate);
            Parser parser = (Parser) lexerParser[1];

            ParseTree tree = analyzeAndGetTree(proposalTemplate);
            if (tree != null) {

                List<String> sections = getAllSections(proposalTemplate);
                if (!sections.isEmpty()) {
                    System.out.println("\n=== Seções Encontradas ===");
                    sections.forEach(section -> System.out.println("- " + section));
                }

                List<String> variables = getAllVariables(proposalTemplate);
                if (!variables.isEmpty()) {
                    System.out.println("\n=== Variáveis Encontradas ===");
                    variables.forEach(variable -> System.out.println("- " + variable));
                }
            }
        } catch (Exception e) {
            System.err.println("Erro durante análise: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public List<String> getAllSections(String proposalTemplate) {
        List<String> sections = new ArrayList<>();

        try {
            ParseTree tree = analyzeAndGetTree(proposalTemplate);
            if (tree != null) {
                findSections(tree, sections);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return sections;
    }

    @Override
    public List<String> getAllVariables(String proposalTemplate) {
        List<String> variables = new ArrayList<>();

        try {
            ParseTree tree = analyzeAndGetTree(proposalTemplate);
            if (tree != null) {
                findVariables(tree, variables);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return variables;
    }


    @Override
    public boolean validateRequiredSections(String proposalTemplate, List<String> requiredSections) {
        List<String> foundSections = getAllSections(proposalTemplate);
        Set<String> foundSectionSet = new HashSet<>(foundSections);

        for (String requiredSection : requiredSections) {
            if (!foundSectionSet.contains(requiredSection)) {
                return false;
            }
        }

        return true;
    }


    /**
     * Função auxiliar para encontrar seções na árvore de parse.
     * Ajuste os nomes dos contextos conforme sua gramática específica.
     */
    private void findSections(ParseTree tree, List<String> sections) {
        String className = tree.getClass().getSimpleName();

        // Ajuste estes nomes baseado na sua gramática ProposalLanguageS3.g4
        if (className.equals("SectionContext") ||
                className.equals("SectionDeclarationContext") ||
                className.equals("ProposalSectionContext")) {

            try {
                // Tenta diferentes métodos comuns para obter identificadores
                String sectionName = extractIdentifier(tree, "ID", "SECTION_NAME", "sectionName");
                if (sectionName != null && !sections.contains(sectionName)) {
                    sections.add(sectionName);
                }
            } catch (Exception e) {
                // Ignora erros de extração individual
            }
        }

        // Recursão para filhos
        for (int i = 0; i < tree.getChildCount(); i++) {
            findSections(tree.getChild(i), sections);
        }
    }

    /**
     * Função auxiliar para encontrar variáveis na árvore de parse.
     */
    private void findVariables(ParseTree tree, List<String> variables) {
        String className = tree.getClass().getSimpleName();

        // Ajuste estes nomes baseado na sua gramática ProposalLanguageS3.g4
        if (className.equals("VariableContext") ||
                className.equals("PlaceholderContext") ||
                className.equals("VariableDeclarationContext") ||
                className.equals("ParameterContext")) {

            try {
                String variableName = extractIdentifier(tree, "ID", "VARIABLE", "VAR_NAME", "variableName");
                if (variableName != null && !variables.contains(variableName)) {
                    variables.add(variableName);
                }
            } catch (Exception e) {
                // Ignora erros de extração individual
            }
        }

        // Recursão para filhos
        for (int i = 0; i < tree.getChildCount(); i++) {
            findVariables(tree.getChild(i), variables);
        }
    }

    /**
     * Função auxiliar para extrair identificadores de diferentes tipos de nós.
     */
    private String extractIdentifier(ParseTree tree, String... methodNames) {
        for (String methodName : methodNames) {
            try {
                Method method = tree.getClass().getMethod(methodName);
                Object result = method.invoke(tree);

                if (result instanceof TerminalNode) {
                    return ((TerminalNode) result).getSymbol().getText();
                } else if (result instanceof ParseTree) {
                    return ((ParseTree) result).getText();
                }
            } catch (Exception e) {
                // Continua tentando outros métodos
            }
        }
        return null;
    }
}
