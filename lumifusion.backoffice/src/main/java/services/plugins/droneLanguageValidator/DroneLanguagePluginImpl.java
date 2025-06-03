package services.plugins.droneLanguageValidator;

import org.antlr.v4.runtime.tree.ParseTree;
import services.plugins.BaseAntlrPlugin;

/**
 * Plugin responsável por carregar e compilar dinamicamente uma gramática de linguagem de drone
 * definida em um arquivo ANTLR `.g4`. Pode então usar as classes lexer e parser geradas
 * para validar e analisar programas de drone.
 */
public class DroneLanguagePluginImpl extends BaseAntlrPlugin implements DroneLanguagePlugin {

    /**
     * Constrói um novo Plugin compilando e carregando a gramática do caminho de arquivo fornecido.
     *
     * @param grammarFilePath o caminho para a gramática ANTLR (arquivo .g4)
     * @throws Exception se a geração da gramática, compilação ou carregamento de classe falhar
     */
    public DroneLanguagePluginImpl(String grammarFilePath) throws Exception {
        super(grammarFilePath, "antlr");
    }

    @Override
    protected String getEntryPointMethodName() {
        return "program";
    }

    /**
     * Executa análise do programa de drone fornecido e imprime sua árvore de parse.
     *
     * @param droneProgram o código fonte do programa de drone
     */
    @Override
    public void analyze(String droneProgram) {
        try {
            Object[] lexerParser = createLexerAndParser(droneProgram);
            org.antlr.v4.runtime.Parser parser = (org.antlr.v4.runtime.Parser) lexerParser[1];

            ParseTree tree = analyzeAndGetTree(droneProgram);
            if (tree != null) {
                System.out.println(tree.toStringTree(parser));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}