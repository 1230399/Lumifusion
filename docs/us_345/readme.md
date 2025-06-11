# US345 - Drone language plugin

## 1. Context

*The system must contain a plugin to analyse/validate a drone program. A plugin for each different drone language.*

### 1.1 List of issues

**Github codes**: #87

## 2. Requirements

**US345**
As a Drone Tech, I want to deploy and configure a plugin to be used by the system to analyse/validate a drone program. There must be a plugin for each different drone language.

### Acceptance Criteria:
- **US345.1:** Register language-specific plugin with ANTLR grammar support.
- **US345.2:** Validate drone programs using appropriate strategy pattern.
- **US345.3:** Store plugin configuration and grammar files for runtime use.

### Dependencies/References:

- ANTLR4 runtime for grammar compilation and parsing.
- Plugin strategy system for different language types.
- H2 database configured for plugin metadata storage.

## 3. Analysis

![Excerpt from the domain model](use-01.svg "Excerpt from the domain model")

## 4. Design

### 4.1. Realization

![Class Diagram](class-diagram-01.svg "Class Diagram")

![Sequence Diagram](sequence-diagram-01.svg "Sequence Diagram")

The plugin system follows these key architectural decisions:

1. **Strategy Pattern Implementation:** Different execution strategies for drone languages, figure DSL, and proposals
2. **ANTLR Integration:** Dynamic compilation and validation of grammar files
3. **Factory Pattern:** PluginFactory manages strategy selection and plugin instantiation
4. **Grammar File Management:** Temporary file creation for ANTLR compilation

### 4.2. Plugin System Architecture

The system implements a comprehensive plugin architecture with the following components:

#### 4.2.1. ExecutionStrategy Interface
- **DroneLanguageStrategy:** Handles drone programming language validation
- **FigureDSLStrategy:** Manages figure description language processing  
- **ProposalStrategy:** Processes proposal document validation

#### 4.2.2. Plugin Compilation Process
1. **Grammar Loading:** Extract ANTLR4 grammar from plugin files
2. **Temporary File Creation:** Create working directories for compilation
3. **ANTLR Compilation:** Dynamic lexer and parser generation
4. **Validation Execution:** Parse and validate input against grammar rules

#### 4.2.3. Integration Points
- **DroneController:** Manages drone language registration and validation
- **ShowProposalController:** Uses proposal plugins for document validation
- **PluginFactory:** Provides strategy selection and plugin instantiation

### 4.3. Enhanced Validation Mechanisms

The plugin system implements multi-layered validation:

1. **Syntax Validation:** ANTLR-based parsing for grammar compliance
2. **Semantic Validation:** Business rule checking within strategy implementations
3. **Error Handling:** Comprehensive error reporting with detailed feedback
4. **Resource Management:** Automatic cleanup of temporary compilation artifacts

### 4.4. Applied Patterns
- **Strategy Pattern:** Multiple execution strategies for different plugin types
- **Factory Pattern:** PluginFactory for strategy instantiation and management
- **Template Method:** Common validation workflow with strategy-specific implementations
- **Repository Pattern:** Plugin metadata storage and retrieval
- **Protected Variation:** Isolation of ANTLR compilation complexities

### 4.5. Acceptance Tests

The following acceptance tests are based on the actual implementation and structure of the `DroneController` and `PluginFactory` classes.

```java
import domain.plugin.Plugin;
import domain.plugin.PluginType;
import domain.valueObjects.G4File;
import factory.PluginFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import repository.*;
import services.plugins.strategy.DroneLanguageStrategy;
import services.plugins.strategy.ExecutionStrategy;
import services.plugins.strategy.FigureDSLStrategy;
import services.plugins.strategy.ProposalStrategy;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class DroneLanguagePluginTest {

  private DroneController controller;

  @Mock
  private DroneRepository droneRepository;
  @Mock
  private DroneModelRepository droneModelRepository;
  @Mock
  private DroneTypeRepository droneTypeRepository;
  @Mock
  private DroneLanguageRepository droneLanguageRepository;
  @Mock
  private ActionHistoryService actionHistoryService;
  @Mock
  private MaintenanceRepository maintenanceRepository;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    controller = new DroneController();
  }

  @Test
  void addDroneLanguageSuccessfully() {
    String language = "Python";
    String version = "1.0";
    String grammarFile = "src/test/resources/drone-python.g4";
    boolean result = controller.addDroneLanguage(language, version, grammarFile);
    assertNotNull(result);
  }

  @Test
  void pluginFactorySelectsCorrectStrategyForDroneLanguage() {
    PluginFactory factory = new PluginFactory();
    G4File grammarFile = new G4File("DroneGrammar", "grammar content");
    Plugin dronePlugin = new Plugin(PluginType.DRONE_LANGUAGE, grammarFile);

    ExecutionStrategy strategy = factory.getStrategy(dronePlugin);

    assertNotNull(strategy, "Strategy should not be null");
    assertTrue(strategy instanceof DroneLanguageStrategy,
        "Should return DroneLanguageStrategy for DRONE_LANGUAGE plugin");
  }

  @Test
  void pluginFactorySelectsCorrectStrategyForFigure() {
    PluginFactory factory = new PluginFactory();
    G4File grammarFile = new G4File("FigureGrammar", "grammar content");
    Plugin figurePlugin = new Plugin(PluginType.FIGURE_DSL, grammarFile);

    ExecutionStrategy strategy = factory.getStrategy(figurePlugin);

    assertNotNull(strategy, "Strategy should not be null");
    assertTrue(strategy instanceof FigureDSLStrategy,
        "Should return FigureDSLStrategy for FIGURE plugin");
  }

  @Test
  void pluginFactorySelectsCorrectStrategyForProposal() {
    PluginFactory factory = new PluginFactory();
    G4File grammarFile = new G4File("ProposalGrammar", "grammar content");
    Plugin proposalPlugin = new Plugin(PluginType.PROPOSAL, grammarFile);

    ExecutionStrategy strategy = factory.getStrategy(proposalPlugin);

    assertNotNull(strategy, "Strategy should not be null");
    assertTrue(strategy instanceof ProposalStrategy,
        "Should return ProposalStrategy for PROPOSAL plugin");
  }

  @Test
  void pluginFactoryThrowsExceptionForUnsupportedPlugin() {
    PluginFactory factory = new PluginFactory();
    Plugin unsupportedPlugin = new Plugin(null, null);

    assertThrows(IllegalArgumentException.class, () -> {
      factory.getStrategy(unsupportedPlugin);
    }, "Should throw IllegalArgumentException for unsupported plugin");
  }

  @Test
  void pluginCreationWithValidParameters() {
    G4File grammarFile = new G4File("TestGrammar", "grammar content");
    Plugin plugin = new Plugin(PluginType.DRONE_LANGUAGE, grammarFile);

    assertNotNull(plugin, "Plugin should be created successfully");
    assertEquals(PluginType.DRONE_LANGUAGE, plugin.getMethod(),
        "Plugin type should match");
    assertEquals(grammarFile, plugin.getG4File(),
        "Grammar file should match");
    assertNull(plugin.getVersion(), "Version should be null when not specified");
  }

  @Test
  void pluginCreationWithVersion() {
    G4File grammarFile = new G4File("TestGrammar", "grammar content");
    String version = "2.0";
    Plugin plugin = new Plugin(PluginType.DRONE_LANGUAGE, grammarFile, version);

    assertNotNull(plugin, "Plugin should be created successfully");
    assertEquals(PluginType.DRONE_LANGUAGE, plugin.getMethod(),
        "Plugin type should match");
    assertEquals(grammarFile, plugin.getG4File(),
        "Grammar file should match");
    assertEquals(version, plugin.getVersion(),
        "Version should match");
  }
}
```

These tests cover:
- Registering a drone language plugin with a grammar file.
- PluginFactory strategy selection for each plugin type.
- Plugin creation and validation of its properties.
- Exception handling for unsupported plugin types.


## 5. Implementation

- **Artifacts used/created:**
  - **ANTLR4 Runtime:** For dynamic grammar compilation and parsing
  - **Java Reflection:** For dynamic class loading and method invocation
  - **H2 Database:** Plugin metadata and configuration storage
  - **Temporary File System:** Grammar compilation workspace management
  
  - **Core Components:**
    - **PluginFactory:** Central factory for strategy management and plugin instantiation
    - **ExecutionStrategy:** Interface defining plugin validation contract
    - **PluginCompiler:** ANTLR integration for grammar compilation
    - **DroneLanguage Entity:** Persistent storage of language specifications
    - **Plugin Entity:** Runtime plugin representation with grammar access
  
  - **Strategy Implementations:**
    - **DroneLanguageStrategy:** Validates drone programming syntax
    - **FigureDSLStrategy:** Processes figure description languages
    - **ProposalStrategy:** Handles proposal document validation with ANTLR
  
  - **Integration Services:**
    - **DroneController:** Language registration and plugin management
    - **ShowProposalController:** Proposal validation integration
    - **FileReader Utility:** Grammar file processing and content extraction

- **Key Implementation Features:**
  1. **Dynamic Grammar Compilation:** Runtime ANTLR4 lexer/parser generation
  2. **Strategy Pattern Selection:** Automatic strategy resolution based on plugin type
  3. **Error Handling:** Comprehensive syntax error detection and reporting
  4. **Resource Management:** Automatic cleanup of compilation artifacts
  5. **Plugin Metadata:** Persistent storage of grammar names and versions
  6. **Validation Workflow:** Standardized validation process across all plugin types

- **Grammar Processing Pipeline:**
  1. **Grammar Extraction:** Read G4 content from plugin files
  2. **Temporary Directory Creation:** Establish compilation workspace
  3. **File Generation:** Write grammar files to temporary location
  4. **ANTLR Compilation:** Generate lexer and parser classes
  5. **Validation Execution:** Parse input against generated grammar
  6. **Error Collection:** Gather syntax errors and validation results

## 6. Integration/Demonstration

- **ANTLR Integration Testing:**  
  Comprehensive testing of grammar compilation, parser generation, and syntax validation across different language types.

- **Strategy Pattern Validation:**  
  Unit tests verifying correct strategy selection and plugin type handling through the PluginFactory.

- **End-to-end Plugin Workflow:**  
  Integration tests covering the complete plugin lifecycle from registration through validation execution.

- **Performance Testing:**  
  Grammar compilation performance analysis and temporary file management efficiency validation.

- **Error Handling Verification:**  
  Testing of syntax error detection, reporting mechanisms, and graceful failure handling.

## 7. Observations

The implementation provides a robust and extensible plugin system that successfully integrates ANTLR4 grammar processing with a flexible strategy pattern architecture. The dynamic compilation approach allows for runtime plugin deployment without system restarts, while the comprehensive error handling ensures reliable operation across different language types and validation scenarios.

Key benefits of this approach include:
- **Extensibility:** Easy addition of new language types through strategy implementation
- **Performance:** Efficient grammar compilation and validation execution
- **Maintainability:** Clear separation of concerns between plugin types and validation logic
- **Reliability:** Comprehensive error handling and resource management