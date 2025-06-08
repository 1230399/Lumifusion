package services.plugins;

import java.util.List;
import java.util.Map;

public interface DSLAnalyzer {
    List<String> extractElements(String dslCode, String elementType);

    Map<String, String> extractKeyValueElements(String dslCode, String elementType);
}
