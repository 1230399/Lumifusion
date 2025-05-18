# US 233 - Add Figure to the Catalogue

## 1. Context

Implementation of functionality allowing **Show Designers** to add new figures to the public catalogue. The figures are categorized and tagged with keywords to facilitate search and organization. Custom-made figures for specific customers are marked as non-public to ensure exclusivity.

### 1.1 List of issues

**Analysis:**
- Define which figure attributes are mandatory vs optional
- Determine keyword format and validation rules
- Establish category assignment process
- Define exclusivity rules for customer-specific figures

**Design:**
- Design figure creation workflow
- Design category and keyword selection interface
- Implement customer validation for exclusive figures

**Implementation:**
- Create figure entity and repository
- Implement validation for figure data
- Create service and controller methods

**Testing:**
- Test figure creation with various parameters
- Test public vs private figure creation
- Test validation of required fields

---

## 2. Requirements

**US 233**  
**As Show Designer I want to add a figure to the public catalogue.**

**Acceptance Criteria:**
- Figures must be classified with a category and a set of keywords
- If a figure is custom-made for a customer's request, it is not public and can only be used in shows for that customer
- Required fields must be validated (code, description, DSL code, etc.)

**Dependencies:**
- US245/US247 (Figure categories management)
- US251 (Specification of language for figure description)

---

## 3. Analysis

Adding a figure to the catalogue requires capturing several key pieces of information:

1. **Figure properties**:
    - **Code**: A unique identifier for the figure
    - **Name/Description**: Text describing the figure
    - **Version**: Current version of the figure
    - **Designer**: Reference to the Show Designer who created it
    - **DSL Code**: Code in the domain-specific language that describes the figure
    - **DSL Version**: Version of the DSL used

2. **Classification**:
    - **Category**: Exactly one category from the predefined set (US245)
    - **Keywords**: Multiple keywords that describe the figure's attributes

3. **Exclusivity**:
    - **Public Flag**: Indicates if the figure is available to all customers
    - **Customer**: If the figure is exclusive, a reference to the customer that commissioned it

4. **Business Rules**:
    - Custom-made figures for specific customers must be marked as non-public
    - Figure code must be unique within the system
    - DSL code must be valid according to the current DSL specification (although validation can be deferred to US341)

### 3.1 Use Case Diagram
![use-233.svg](use-233.svg)
---

## 4. Design

### 4.1 Class Diagram

![class-diagram-233.svg](class-diagram-233.svg)
### 4.2 Sequence Diagram
![sequence-diagram-233.svg](sequence-diagram-233.svg)

### 4.3 Applied Patterns

- **Domain-Driven Design**: Using rich domain models to encapsulate business rules around figures
- **MVC Pattern**: Separation of concerns between UI, application logic, and data
- **Repository Pattern**: For data access abstraction
- **DTO Pattern**: For transferring figure data between layers

### 4.4 Tests

Based on our test implementation, the following key tests validate the core functionality:

```java
@Test
void shouldCreateFigureWithExclusiveType() {
    Figure figure = new Figure(validCatalogCode, validVersion, validStyle, exclusiveType, 
                              validDescription, validDuration, validDslCode, validDslVersion, categories);
    
    assertEquals(exclusiveType, figure.getType());
    assertEquals(Status.ACTIVATED, figure.getStatus());
    assertEquals(validCatalogCode, figure.getCatalogCode());
    assertEquals(validVersion, figure.getVersion());
    assertEquals(validStyle, figure.getStyle());
}

@Test
void shouldCreateFigureWithPublicType() {
    Figure figure = new Figure(validCatalogCode, validVersion, validStyle, publicType, 
                              validDescription, validDuration, validDslCode, validDslVersion, categories);

    assertEquals(publicType, figure.getType());
    assertEquals(Status.ACTIVATED, figure.getStatus());
}

@Test
void shouldThrowExceptionForInvalidFigureType() {
    FigureType invalidType = null;

    IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
        new Figure(validCatalogCode, validVersion, validStyle, invalidType, 
                   validDescription, validDuration, validDslCode, validDslVersion, categories);
    });

    assertEquals("Figure requires customer or type EXCLUSIVE", thrown.getMessage());
}

@Test
void shouldValidateCatalogCode() {
    IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> {
        new CatalogCode("INVALID");
    });
    assertEquals("Catalog code must follow the pattern XXX-1234", e.getMessage());
}

@Test
void shouldValidateDSLCode() {
    IllegalArgumentException e1 = assertThrows(IllegalArgumentException.class, () -> new DSLCode(null));
    assertEquals("DSL code cannot be null or empty", e1.getMessage());

    IllegalArgumentException e2 = assertThrows(IllegalArgumentException.class, () -> new DSLCode("  "));
    assertEquals("DSL code cannot be null or empty", e2.getMessage());
}
```

---

## 5. Implementation

### 5.1 Figure Entity

```java
@Entity
public class Figure implements AggregateRoot<String> {
    
}
```

### 5.2 Figure Service

```java
@Service
@Transactional
public class FigureServiceImpl implements FigureService {
    
}
```

### 5.3 Figure Controller

```java
@RestController
@RequestMapping("/api/figures")
public class FigureController {
}
```

---

## 6. Integration/Demonstration

The "Add Figure to Catalogue" functionality integrates with:

1. The Category Management system (US245/247) to select valid categories
2. The Figure Search functionality (US232) by ensuring figures are properly tagged and categorized
3. The Customer Management system to associate exclusive figures with specific customers
4. The DSL system (US251) for figure description validation

In the UI, a form allows Show Designers to:
- Enter basic figure details (code, description)
- Select a category from a dropdown
- Add multiple keywords via a tag input
- Paste or upload DSL code
- Toggle public/private status
- If private, select a customer for exclusivity

---

## 7. Observations

- The validation of the DSL code is deferred to US341, but basic syntax checks could be implemented
- For large DSL code blocks, consider adding support for file uploads
- The system currently enforces a 1:1 relationship between private figures and customers, but this could be extended to support multiple customers having access to the same private figure if business requirements change
- Future enhancements might include:
    - Version control for figures
    - Figure cloning/duplication
    - Preview generation
    - Bulk import of figures