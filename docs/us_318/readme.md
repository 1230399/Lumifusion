## US 318 – Configure Template for Show Proposals (CRM Manager)

### 1. Context

As a **CRM Manager**, I want to be able to configure the template used for formatting the document sent to the customer. The plugin used to validate the proposal template must be registered in the system prior to configuration.

### 2. Requirements

- **Objective:**  
  Allow dynamic configuration and customization of the show proposal template, ensuring that the template validation plugin is registered in advance.

- **Acceptance Criteria:**
    - **CTP.1:** The system must allow dynamic configuration of the template.
    - **CTP.2:** The plugin that validates the template must be registered beforehand.
    - **CTP.3:** If the plugin is not registered, the template configuration is blocked.

- **Dependencies/References:**
    - Pre-registration of the plugin used for template validation.
    - Integration with the plugin management module.

### 3. Analysis
![use-318.svg](use-318.svg)
This phase involves analyzing the workflow for configuring the proposal template and the relationship between the template configuration and the plugin validation. It is important to identify the scenarios where the absence of the plugin prevents template changes and to ensure that the authorization process is clearly defined.

### 4. Design
![US318_ClassDiagram_ExactCode.svg](US318_ClassDiagram_ExactCode.svg)
![US318_ConfigureTemplates_ExactCode.svg](US318_ConfigureTemplates_ExactCode.svg)
#### 4.1. Realization

The design covers:
- Verifying that the template validation plugin is registered.
- Allowing template modification via a dedicated administrative interface.

#### 4.2. Applied Patterns

- **Aggregate Pattern:** The template and its associated plugin form an aggregate that maintains data consistency.
- **Service:** A dedicated service coordinates the check for plugin registration and the update of the template.

#### 4.3. Acceptance Tests

> **Test 1:** Verifies that the template configuration is blocked when the required plugin is not registered.

```java
@Test(expected = PluginNotRegisteredException.class)
public void shouldBlockTemplateConfigurationWhenPluginNotRegistered() {
    // Arrange: Ensure the template validation plugin is not registered.
    
    // Act: Attempt to configure the template.
    
    // Assert: Expect a PluginNotRegisteredException.
}
```
### 5. Implementation
Artifacts used/created:

Java classes for managing the proposal template.

Administrative user interface for template configuration.

Mechanism for plugin registration and verification.

Commit Codes: Refer to the relevant commit identifier in your version control system.

### 6. Integration/Demonstration
The configuration process is demonstrated through integration tests on the administrative layer.

Successful plugin registration is confirmed via logging and appropriate user interface feedback during the configuration process.

### 7. Observations
If the system supports multiple plugins, the configuration interface should allow selecting among them.

Keep documentation updated regarding the currently registered plugins.