# US341 - Validate figure description

## 1. Context

*As a Show Designer, I want to validate the syntax of the figure description (DSL), so that I can register the figure in the system.*

### 1.1 List of issues

**GitHub codes:** #341

## 2. Requirements

**Related Requirement:**
- **US340**: DSL Plugin must be deployed before validation.

### Acceptance Criteria:
- DSL must be parsed and validated using the registered DSL plugin.
- Invalid DSL descriptions must produce a clear error message.
- Validated figures can be stored in the system.
- DSL version must be supported.

### Dependencies/References:
- DSL specification and plugin interface (ANTLR-based).
- DSL versions catalog.
- ShowDesigner role authentication.

## 3. Analysis

Validation logic uses ANTLR-generated parser to ensure DSL syntax correctness.

![use-341.svg](use-341.svg)
## 4. Design

### 4.1. Realization

![US341_ClassDiagram_ExactCode.svg](US341_ClassDiagram_ExactCode.svg)

![US341_ValidateFigure_ExactCode.svg](US341_ValidateFigure_ExactCode.svg)

### 4.2. Applied Patterns
- **Plugin Pattern:** DSL validation plugin.
- **Service Layer:** SyntaxValidationService.
- **Value Object:** DSLDescription.

### 4.3. Acceptance Tests

**Test 1:** *Validates that incorrect DSL fails parsing*  
Acceptance Criteria: US341

```java
@Test(expected = DSLValidationException.class)
public void invalidDslShouldFail() {
    validator.validate("INVALID SYNTAX");
}
