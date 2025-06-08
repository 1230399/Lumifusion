package services.plugins.droneLanguageValidator;

import services.plugins.BaseG4Plugin;
import services.plugins.DSLValidator;

public class DroneLanguageValidator extends BaseG4Plugin implements DSLValidator {

    public DroneLanguageValidator(String grammarName, String grammarCode) throws Exception {
        super(grammarName, grammarCode, "droneLanguageValidator");
    }

    @Override
    protected String getEntryPointMethodName() {
        return "program";
    }

    @Override
    public boolean validate(String dslCode) {
        return analyzeAndGetTree(dslCode) != null;
    }

    @Override
    public void analyze(String dslCode) {
        analyzeAndGetTree(dslCode);
    }
}
