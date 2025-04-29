# US 232 - Search Figure Catalogue

## 1. Context

Implementation of a **search function** that allows CRM Collaborators to search through the public figures in the catalogue using **category** and **keyword** filters. The search is designed to be user-friendly by being case insensitive and accent insensitive.

### 1.1 List of issues

**Analysis:**
- Define search behavior: Contains vs exact match
- Determine keyword field structure and searchability
- Establish normalization rules for comparing text

**Design:**
- Design normalized text comparison algorithm
- Create appropriate repository methods
- Design UI filter components

**Implementation:**
- Implement accent-stripping function
- Create search query methods in repository
- Implement combined filter logic (keyword AND/OR category)

**Testing:**
- Test search with various combinations of uppercase/lowercase
- Test search with accented characters
- Test combined category and keyword filters

---

## 2. Requirements

**US 232**  
**As CRM Collaborator, I want to search the figure catalogue by category and/or keyword.**

**Acceptance Criteria:**
- The search should ignore accents
- The search shouldn't be case sensitive
- Both filters (keyword and category) can be used simultaneously

**Dependencies:**
- US 231 (List public figures in catalogue)
- US 233 (Add Figure to catalogue)
- US 245/247 (Figure categories functionality)

---

## 3. Analysis

The search functionality needs to address several aspects:

1. **Text normalization**: To ensure case and accent insensitivity, we need to normalize both the search terms and the stored data when comparing. This involves:
    - Converting all text to lowercase
    - Removing or normalizing accented characters (é → e, ç → c, etc.)

2. **Search parameters**:
    - **Category** - An exact match against the figure's category
    - **Keyword** - A partial match looking for the search term within figure names and any associated keywords/tags

3. **Combined filtering**:
    - When both parameters are provided, results should satisfy both conditions (AND operator)
    - If only one parameter is provided, search on just that parameter

4. **Performance considerations**:
    - For small datasets, in-memory filtering may be sufficient
    - For larger catalogues, database query optimization will be necessary

---

## 4. Design

### 4.1 Class Diagram

![class-diagram-232.svg](class-diagram-232.svg)

### 4.2 Sequence Diagram

![sequence-diagram-232.svg](sequence-diagram-232.svg)

### 4.3 Applied Patterns

- **MVC Pattern**: Separation of concerns between controller (handling requests), service (business logic), and repository (data access)
- **DTO Pattern**: Using SearchCriteria as a container for search parameters
- **Repository Pattern**: Abstracting data access through repository interfaces

### 4.4 Tests

**Unit Tests:**

```java
@Test
void ensureAccentInsensitiveSearchWorks() {}
   

@Test
void ensureCaseInsensitiveSearchWorks() {}
  

@Test
void ensureCombinedFilterWorks() {
        }
```
---

## 5. Implementation

### 5.1 Text Normalization

```java
private String normalizeText(String text) {
    
}
```

### 5.2 Repository Implementation

```java
@Repository

```

### 5.3 Service Implementation

```java
@Service


```

---

## 6. Integration/Demonstration

The search functionality is integrated into the Figure Catalogue UI, providing a search box for keywords and a dropdown for category selection. Users can enter search terms with or without accents, in any case, and the system will return matches appropriately.

The search feature connects to the figure listing page, filtering the displayed figures according to the search criteria. This enhances usability by allowing CRM Collaborators to quickly find specific figures in the catalogue without scrolling through the entire list.

---

## 7. Observations

- For improved performance with larger datasets, consider:
    - Adding database indexes on frequently searched columns
    - Implementing caching for common searches
    - Using a dedicated search engine like Elasticsearch for more complex text searches
- The current implementation uses database functions for accent normalization, but this could be moved to application code if database support is limited
- Future enhancements might include:
    - Advanced filtering options (date range, number of drones, etc.)
    - Support for multiple categories in a single search
    - Tag-based search with autocompletion