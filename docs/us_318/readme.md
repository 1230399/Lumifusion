# US318 - Templates for show proposals

## 1. Context

*As a CRM Manager, I want to configure the template that formats the document to be sent to the customer.*

### 1.1 List of issues

**GitHub codes:** #318

## 2. Requirements

**Related Requirement:**
- Template must be registered and validated via plugin.

### Acceptance Criteria:
- Admin can register new template plugins.
- A proposal document must be generated using the selected template.
- Template files must be compatible with system formats.

### Dependencies/References:
- Plugin management module.
- Document generation engine.
- File storage for templates.

## 3. Analysis

Templates allow customizable formatting of proposals; supports multiple document formats (e.g., PDF, HTML).
![use-318.svg](use-318.svg)
## 4. Design

### 4.1. Realization

![US318_ClassDiagram_ExactCode.svg](US318_ClassDiagram_ExactCode.svg)

![US318_ConfigureTemplates_ExactCode.svg](US318_ConfigureTemplates_ExactCode.svg)

### 4.2. Applied Patterns
- **Strategy Pattern:** For template plugins.
- **Service Layer:** TemplateGenerationService.
- **Entity:** TemplateConfig.

### 4.3. Acceptance Tests

**Test 1:** *Verifies that a template is rejected if not supported*  
Acceptance Criteria: US318

```java
@Test(expected = UnsupportedTemplateFormatException.class)
public void rejectUnsupportedTemplate() {
    templateService.upload("template.doc");
}
