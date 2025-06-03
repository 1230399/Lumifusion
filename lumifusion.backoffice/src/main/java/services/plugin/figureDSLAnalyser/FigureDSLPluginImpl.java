package services.plugin.figureDSLAnalyser;

import org.antlr.v4.runtime.tree.ParseTree;
import services.plugin.BaseAntlrPlugin;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;


public class FigureDSLPluginImpl extends BaseAntlrPlugin implements FigureDSLPlugin {

    public FigureDSLPluginImpl(String grammarFilePath) throws Exception {
        super(grammarFilePath, "figureDslAntlr");
    }

    @Override
    protected String getEntryPointMethodName() {
        return "prog";
    }

    @Override
    public boolean analyze(String figureDslCode) {
        analyzeAndGetTree(figureDslCode);
        return true;

    }

    @Override
    public List<String> getAllDrones(String figureDslCode) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        List<String> droneTypes = new ArrayList<>();


        ParseTree tree = analyzeAndGetTree(figureDslCode);
        if (tree != null) {
            findDroneTypeDeclarations(tree, droneTypes);
        }


        return droneTypes;
    }

    @Override
    public String getVersionNumber(String figureDslCode) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        ParseTree tree = analyzeAndGetTree(figureDslCode);
        if (tree != null) {
            return getVersionNumber(tree);
        }
        return null;
    }


    private void findDroneTypeDeclarations(ParseTree tree, List<String> droneTypes) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        if (tree.getClass().getSimpleName().equals("DroneTypeDeclarationContext")) {
            Method idMethod = tree.getClass().getMethod("ID");
            Object idNode = idMethod.invoke(tree);
            if (idNode != null) {
                String droneName = ((org.antlr.v4.runtime.tree.TerminalNode) idNode).getSymbol().getText();
                droneTypes.add(droneName);
            }

        }

        for (int i = 0; i < tree.getChildCount(); i++) {
            findDroneTypeDeclarations(tree.getChild(i), droneTypes);
        }
    }

    private String getVersionNumber(ParseTree tree) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        if (tree.getClass().getSimpleName().equals("VersionContext")) {

            Method versionMethod = tree.getClass().getMethod("VERSION_NUM");
            Object versionNode = versionMethod.invoke(tree);
            if (versionNode != null) {
                String versionText = ((org.antlr.v4.runtime.tree.TerminalNode) versionNode).getSymbol().getText();
                return versionText;
            }
        }

        for (int i = 0; i < tree.getChildCount(); i++) {
            String version = getVersionNumber(tree.getChild(i));
            if (version != null) {
                return version;
            }
        }
        return null;
    }
}
