# US 234 - Decommission Figure

## 1. Context

Implementation of functionality allowing **CRM Managers** to decommission (retire) figures from the catalogue, ensuring they are no longer available for use in new shows while preserving historical data for existing shows that may already use them.

### 1.1 List of issues

**Analysis:**

* Determine implications of decommissioning a figure
* Define handling of existing show references to decommissioned figures
* Identify business rules for when figures can be decommissioned

**Design:**

* Design state transition workflow for figures
* Create decommissioning audit trail
* Ensure UI clearly indicates decommissioned figures

**Implementation:**

* Implement decommissioning flag/status for figures
* Create decommissioning service with required validations
* Update search and list functions to handle decommissioned figures

**Testing:**

* Test decommissioning process
* Test that decommissioned figures don't appear in search results
* Test existing show references remain intact

---

## 2. Requirements

**US 234**
**As CRM Manager, I want to decommission a figure from the catalogue so that it will not be used anymore.**

**Acceptance Criteria:**

* Decommissioned figures should not be available for selection in new shows
* Existing shows that use the figure should continue to work properly
* Decommissioning should preserve figure history and data

**Dependencies:**

* US 231 (List public figures in catalogue)
* US 233 (Add Figure to catalogue)

---

## 3. Analysis

Decommissioning a figure involves more than just deletion—it's a state transition that affects the figure's availability for future use while maintaining system integrity. Key considerations include:

1. **State Management**:

   * Figures need a status field to track their lifecycle (ACTIVE, DECOMMISSIONED)
   * The decommissioning process changes this status rather than removing the figure

2. **Visibility Control**:

   * Decommissioned figures should not appear in searches for new show creation
   * They should be visible in historical reports and existing shows

3. **Data Consistency**:

   * Existing shows that reference decommissioned figures must continue to work
   * References to decommissioned figures must be maintained for data integrity

4. **Audit Trail**:

   * Record who decommissioned the figure and when
   * Capture reason for decommissioning (optional)

5. **Business Rules**:

   * Figures scheduled for upcoming shows cannot be decommissioned
   * Only CRM Managers should have permission to decommission figures

### 3.1 Use Case Diagram

## ![use-234.svg](use-234.svg)

## 4. Design

### 4.1 Class Diagram

![class-diagram-234.svg](class-diagram-234.svg)

### 4.2 Sequence Diagram

![sequence-diagram-234.svg](sequence-diagram-234.svg)

### 4.3 Realization

```
CRM Manager → Figure Management UI → /figures/{id}/decommission → Figure Controller → Figure Service 
→ Show Service → Figure Repository → Database
```

---

## 5. Implementation

### 5.1 Controller

```java
@RestController
@RequestMapping("/api/figures")
public class FigureController {
    
}
```

### 5.2 Service

```java
@Service
public class FigureService {
    
}
```

### 5.3 Repository

```java
@Repository
public interface FigureRepository extends JpaRepository<Figure, Long> {
    
}
```

### 5.4 Model/Entity

```java
@Entity
@Table(name = "figures")
public class Figure {
}

public enum FigureStatus {
  
}
```

### 5.5 Testing Examples

**Test 1:** Decommission a figure successfully.

```java
@Test
void shouldDecommissionFigure() {
    Figure figure = new Figure(validCatalogCode, validVersion, validStyle, exclusiveType, validDescription, validDuration, validDslCode, validDslVersion, categories);
    assertEquals(Status.ACTIVATED, figure.getStatus());

    figure.decommissionFigure();
    assertEquals(Status.DEACTIVATED, figure.getStatus());
}
```

**Test 2:** Prevent decommissioning of a figure scheduled for upcoming shows.

```java
@Test
void shouldNotDecommissionFigureScheduledForShows() {
    Show show = new Show(...);
    Figure figure = show.getFigure(); // Assumes the figure is part of a scheduled show

    IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
        figureService.decommissionFigure(figure.getId());
    });

    assertEquals("Figure cannot be decommissioned as it is scheduled for upcoming shows.", thrown.getMessage());
}
```

**Test 3:** Validate figure state transition.

```java
@Test
void shouldChangeFigureStatusToDecommissioned() {
    Figure figure = new Figure(validCatalogCode, validVersion, validStyle, exclusiveType, validDescription, validDuration, validDslCode, validDslVersion, categories);
    assertEquals(Status.ACTIVATED, figure.getStatus());

    figure.setStatus(Status.DEACTIVATED);
    assertEquals(Status.DEACTIVATED, figure.getStatus());
}
```

---

## 6. Integration/Demonstration

The decommission feature has been integrated with the figure management system. When a CRM Manager attempts to decommission a figure:

1. The system first checks if the figure exists
2. Validates whether the figure is already decommissioned
3. Verifies the figure is not scheduled for any upcoming shows
4. If all validations pass, updates the figure status and records audit information
5. The figure is immediately removed from search results for new shows

Validation rules ensure business integrity is maintained, particularly regarding the preservation of existing show references.

---

## 7. Observations

During implementation, the following observations were made:

1. **Performance Considerations**: For systems with large figure collections, decommissioning should be handled as an asynchronous process to avoid UI blocking.

2. **Audit Trail**: The current implementation stores basic audit information directly on the figure entity. For more complex requirements, a dedicated audit log could be implemented.

3. **Future Enhancements**:

   * Add option to set a future decommission date
   * Implement notification system to inform teams when a figure is decommissioned
   * Add bulk decommission functionality for related figures
