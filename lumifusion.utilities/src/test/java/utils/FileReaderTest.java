package utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class FileReaderTest {

    @Test
    void readGrammarName() {
        String grammarN = null;
        try {
            grammarN = FileReader.readGrammarName("../testPluginGrammarFiles/DroneJS.g4");
        } catch (Exception e) {
            e.printStackTrace();
        }
        assertEquals("DroneJS", grammarN);
    }

    @Test
    void readGrammar() {
        String grammarN = null;
        try {
            grammarN = FileReader.readCompleteFile("../testPluginGrammarFiles/DroneJS.g4");
        } catch (Exception e) {
            e.printStackTrace();
        }
        assertNotNull(grammarN);
    }
}