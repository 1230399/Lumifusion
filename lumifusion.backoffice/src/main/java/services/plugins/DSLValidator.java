package services.plugins;

public interface DSLValidator {
    boolean validate(String dslCode);

    void analyze(String dslCode);
}
