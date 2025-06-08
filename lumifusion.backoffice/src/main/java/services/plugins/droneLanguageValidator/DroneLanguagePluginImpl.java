package services.plugins.droneLanguageValidator;

import org.antlr.v4.runtime.tree.ParseTree;
import services.plugins.BaseAntlrPlugin;

/**
 * Plugin responsible for dynamically loading and compiling a drone language grammar
 * defined in an ANTLR `.g4` file. It can then use the generated lexer and parser classes
 * to validate and analyze drone programs.
 */
public class DroneLanguagePluginImpl extends BaseAntlrPlugin implements DroneLanguagePlugin {

    /**
     * Constructs a new Plugin by compiling and loading the grammar from the provided file path.
     *
     * @param grammarFilePath the path to the ANTLR grammar file (.g4)
     * @throws Exception if grammar generation, compilation, or class loading fails
     */
    public DroneLanguagePluginImpl(String grammarFilePath) throws Exception {
        super(grammarFilePath, "antlr");
    }

    @Override
    protected String getEntryPointMethodName() {
        return "program";
    }

    /**
     * Performs analysis of the provided drone program and prints its parse tree.
     *
     * @param droneProgram the source code of the drone program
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