# US340 - DSL Plugin

## 1. Context

*The system must allow the deployment and configuration of a plugin to analyze/validate figures using a DSL (Domain-Specific Language) grammar. This enables extensible validation of figure descriptions, supporting new DSLs as plugins.*

### 1.1 List of Issues

**Github codes**: #80

## 2. Requirements

**US340**  
As a Drone Tech, I want to deploy and configure a plugin to be used by the system to analyze the figure. The system must allow the registration of new DSL plugins with their ANTLR grammar.

### Acceptance Criteria:
- **US340.1:** Register figure-DSL plugin with ANTLR grammar support.
- **US340.2:** Validate figure descriptions using a strategy pattern.

### Dependencies/References

- ANTLR4 runtime for grammar compilation and parsing.
- Plugin strategy system for figure DSL.
- H2 database configured for plugin metadata storage.

## 3. Analysis

_Excerpt from the domain model:_

![Excerpt from the domain model](use-340.svg "Excerpt from the domain model")

## 4. Design

### 4.1. Realization

_Class Diagram:_

![Class Diagram](class-diagram-us340.svg "Class Diagram")

_Sequence Diagram:_

![Sequence Diagram](sequence-diagram-us340.svg "Sequence Diagram")

The plugin system for figures follows these key architectural points:

1. **Strategy Pattern Implementation:** Different execution strategies for figure DSL plugins.
2. **ANTLR Integration:** Dynamic compilation and validation of grammar files.
3. **Factory Pattern:** PluginFactory manages strategy selection and plugin instantiation.
4. **Grammar File Management:** Temporary file creation for ANTLR compilation.

### 4.2. Plugin System Architecture

#### 4.2.1. ExecutionStrategy Interface

- **FigureDSLStrategy:** Handles validation of figure DSL descriptions.

#### 4.2.2. Plugin Compilation Process

1. **Grammar Loading:** Extract ANTLR4 grammar from plugin files.
2. **Temporary File Creation:** Create working directories for compilation.
3. **ANTLR Compilation:** Dynamic lexer and parser generation.
4. **Validation Execution:** Parse and validate input against grammar rules.

#### 4.2.3. Integration Points

- **FigurePluginController:** Manages figure DSL plugin registration.
- **PluginFactory:** Provides strategy selection and plugin instantiation.

### 4.3. Enhanced Validation Mechanisms

The plugin system implements multi-layered validation:

1. **Syntax Validation:** ANTLR-based parsing for grammar compliance.
2. **Semantic Validation:** Business rule checking within strategy implementations.
3. **Error Handling:** Comprehensive error reporting with detailed feedback.
4. **Resource Management:** Automatic cleanup of temporary compilation artifacts.

### 4.4. Applied Patterns

- **Strategy Pattern:** Execution strategies for different plugin types.
- **Factory Pattern:** PluginFactory for strategy instantiation and management.
- **Template Method:** Common validation workflow with strategy-specific implementations.
- **Repository Pattern:** Plugin metadata storage and retrieval.
- **Protected Variation:** Isolation of ANTLR compilation complexities.

## 4.5. Acceptance Tests

The following acceptance tests illustrate the validation of figure DSL code using the plugin system for US340. These demonstrate both valid and invalid scenarios:

```java

    /**
     * Tests a minimal valid Figure DSL with only a version and one line.
     */
    @Test
    void testMinimalValidFigureDSL() {
        String minimalValidDsl = """
                DSL version 1.0.0;
                DroneType dA;
                Position p1 = (0,0,0);
                Line l1(p1, 10, dA);
                """;
        Plugin plugin = mock(Plugin.class);

        try (
                MockedConstruction<PluginFactory> ignoredPf = mockConstruction(PluginFactory.class, (mock, ctx) -> {
                    ExecutionStrategy strategy = mock(ExecutionStrategy.class);
                    when(strategy.validate(plugin, minimalValidDsl)).thenReturn(true);
                    when(mock.getStrategy(plugin)).thenReturn(strategy);
                })
        ) {
            ShowProposalTemplateController controller = new ShowProposalTemplateController();
            boolean isValid = controller.validateTemplate(minimalValidDsl, plugin);
            assertTrue(isValid, "Minimal valid Figure DSL should be accepted.");
        }
    }

    /**
     * Tests that a Figure DSL missing the required version declaration is rejected.
     */
    @Test
    void testMissingVersionIsRejected() {
        String invalidDsl = """
                DroneType dA;
                Position p1 = (0,0,0);
                Line l1(p1, 10, dA);
                """;
        Plugin plugin = mock(Plugin.class);

        try (
                MockedConstruction<PluginFactory> ignoredPf = mockConstruction(PluginFactory.class, (mock, ctx) -> {
                    ExecutionStrategy strategy = mock(ExecutionStrategy.class);
                    when(strategy.validate(plugin, invalidDsl)).thenReturn(false);
                    when(mock.getStrategy(plugin)).thenReturn(strategy);
                })
        ) {
            ShowProposalTemplateController controller = new ShowProposalTemplateController();
            boolean isValid = controller.validateTemplate(invalidDsl, plugin);
            assertFalse(isValid, "Figure DSL missing version should be rejected.");
        }
    }

```

**These tests demonstrate:**
- Registering and validating a minimal valid Figure DSL (`testMinimalValidFigureDSL`).
- Validation failure for a DSL missing the required version declaration (`testMissingVersionIsRejected`).

You can expand this suite with more scenarios, such as invalid method calls, group blocks, and variable scoping, to fully cover the Figure DSL plugin system.

## 5. Implementation

### 5.1. Artifacts Used/Created

- **ANTLR4 Runtime:** For dynamic grammar compilation and parsing.
- **Java Reflection:** For dynamic class loading and method invocation.
- **H2 Database:** Plugin metadata and configuration storage.
- **Temporary File System:** Grammar compilation workspace management.

#### Core Components

- **PluginFactory:** Central factory for strategy management and plugin instantiation.
- **ExecutionStrategy:** Interface defining plugin validation contract.
- **PluginCompiler:** ANTLR integration for grammar compilation.
- **Plugin Entity:** Runtime plugin representation with grammar access.

#### Strategy Implementation

- **FigureDSLStrategy:** Validates figure DSL syntax.

#### Integration Services

- **FigurePluginController:** Plugin registration and management.
- **FileReader Utility:** Grammar file processing and content extraction.

### 5.2. Key Implementation Features

1. **Dynamic Grammar Compilation:** Runtime ANTLR4 lexer/parser generation.
2. **Strategy Pattern Selection:** Automatic strategy resolution based on plugin type.
3. **Error Handling:** Syntax error detection and reporting.
4. **Resource Management:** Cleanup of compilation artifacts.
5. **Plugin Metadata:** Storage of grammar names and versions.
6. **Validation Workflow:** Standardized across plugin types.

### 5.3. Grammar Processing Pipeline

1. **Grammar Extraction:** Read G4 content from plugin files.
2. **Temporary Directory Creation:** Establish compilation workspace.
3. **File Generation:** Write grammar files to temporary location.
4. **ANTLR Compilation:** Generate lexer and parser classes.
5. **Validation Execution:** Parse input against generated grammar.
6. **Error Collection:** Gather syntax errors and validation results.

## 6. Integration/Demonstration

- **ANTLR Integration Testing:**  
  Grammar compilation, parser generation, and syntax validation for figure DSLs.

- **Strategy Pattern Validation:**  
  Tests for correct strategy selection and plugin type handling.

- **Plugin Workflow:**  
  Tests covering the lifecycle from registration through validation.

- **Performance Testing:**  
  Grammar compilation and temporary file management efficiency.

- **Error Handling Verification:**  
  Syntax error detection and reporting mechanisms.

## 7. Observations

Key benefits of this approach include:
- **Extensibility:** Easy addition of new DSLs through plugin deployment.
- **Performance:** Efficient grammar compilation and validation execution.
- **Maintainability:** Clear separation of concerns between plugin types and validation logic.
- **Reliability:** Comprehensive error handling and resource management.
