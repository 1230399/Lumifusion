# US345 - Drone language plugin

## 1. Context

*The system must contain a plugin to analyse/validate a drone program. A plugin for each different drone language.*

### 1.1 List of issues

**Github codes**: #87

## 2. Requirements

**US345**
As a Drone Tech, I want to deploy and configure a plugin to be used by the system to analyse/validate a drone program. There must be a plugin for each different drone language.

### Acceptance Criteria:
- **US345.1:** Register language-specific plugin.
- **US345.2:** Validate format and compatibility.
- **US345.3:** Store configuration for late use.

### Dependencies/References:

- A drone language must exist.
- H2 database configured.

## 3. Analysis

![Excerpt from the domain model](use-01.svg "Excerpt from the domain model")

## 4. Design

### 4.1. Realization

![Class Diagram](class-diagram-01.svg "Class Diagram")

![Sequence Diagram](sequence-diagram-01.svg "Sequence Diagram")

### 4.2. Applied Patterns
- **Aggregate Pattern:** Organizes related entities to maintain consistency.
- **Entity:** Represents concepts with a distinct identity and lifecycle.
- **Value Object:** Represents immutable, descriptive concepts without identity.
- **Protected Variation:** Potential points of instability or change within a system.
- **Repository Pattern:** An abstraction layer between domain model and data storage that provides collection-like access to domain objects.

### 4.3. Acceptance Tests

**Test 1:** *A language-specific plugin can be registered successfully.*

```java
@Test
void registerLanguageSpecificPlugin() {
  PluginController controller = new PluginController();
  PluginConfig config = new PluginConfig("PythonDroneLang", "1.0", "/plugins/python-drone.jar");
  boolean result = controller.registerPlugin(config);
  assertTrue(result, "Plugin should be registered successfully");
}
```

**Test 2:** *A drone program is validated using the correct plugin.*

```java
@Test
void validateDroneProgramWithPlugin() {
  PluginController controller = new PluginController();
  PluginConfig config = new PluginConfig("PythonDroneLang", "1.0", "/plugins/python-drone.jar");
  controller.registerPlugin(config);

  DroneProgram program = new DroneProgram("PythonDroneLang", "takeoff(); land();");
  ValidationResult result = controller.validateProgram(program);
  assertTrue(result.isValid(), "Drone program should be validated successfully");
}
```

**Test 3:** *Plugin configuration is stored and retrieved for later use.*

```java
@Test
void storeAndRetrievePluginConfiguration() {
  PluginController controller = new PluginController();
  PluginConfig config = new PluginConfig("JavaDroneLang", "2.1", "/plugins/java-drone.jar");
  controller.registerPlugin(config);

  PluginConfig retrieved = controller.getPluginConfig("JavaDroneLang");
  assertNotNull(retrieved, "Plugin configuration should be retrievable");
  assertEquals("2.1", retrieved.getVersion());
}
```

## 5. Implementation

- **Artifacts used/created:**
  - **H2 Database:** For persistent storage of plugin configurations and metadata.
  - **Java:** Implementation language for plugin management, validation logic, and persistence.
  - **Entities and Value Objects:**
    - **PluginConfig:** Stores plugin name, version, and file path.
    - **DroneProgram:** Represents a drone program to be validated.
    - **ValidationResult:** Encapsulates the result of a validation operation.
  - **Supporting Value Objects:** `PluginName`, `PluginVersion`, `PluginPath`.

- **Plugin Loader:** Dynamically loads plugins based on configuration.
- **Repository:** Manages storage and retrieval of plugin configurations.
- **Validation Service:** Delegates validation requests to the appropriate plugin.

## 6. Integration/Demonstration

- **Java Testing:**  
  Automated unit and integration tests verify plugin registration, validation, and configuration persistence.

- **Practical Testing in the GUI:**  
  The system's user interface allows Drone Techs to upload, configure, and select plugins for different drone languages. Validation of drone programs can be triggered through the GUI, demonstrating correct plugin usage and feedback.

## 7. Observations

*none*