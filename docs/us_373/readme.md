# US373 - Get show information

## 1. Context

*The customer portal should have all the information relative to that customer's orders.*

### 1.1 List of issues

**Github codes**: #67

## 2. Requirements

**US373**  
As a Customer, I want to get the details of a show (scheduled or in the past), including the show ID, number of drones, duration, location, figures, drone models, and status.

### Acceptance Criteria:
- **US373.1:** Fetch show by ID or selection through web interface.
- **US373.2:** Returned info must include:
  - Show ID and proposal identifier
  - Number of drones
  - Duration
  - Location (latitude, longitude)
  - Figures (list, with code and description)
  - Drone models (list, with model name and type)
  - Status (e.g., scheduled, completed, cancelled)
- **US373.3:** Display read-only info to customer via web portal.
- **US373.4:** Secure access through session-based authentication.

### Dependencies/References:

- Customer must have authenticated session in the web portal.
- Show proposals must exist for the customer.
- Communication between web server and application modules.
- H2 database configured with show proposal data.
- H2 database in update status (persistence).

## 3. Analysis

The system implements a web-based customer portal that provides secure access to show information through HTTP handlers. The architecture separates the web server module from the application logic, ensuring proper layering and security through session management.

![Excerpt from the domain model](use-01.svg "Excerpt from the domain model")

## 4. Design

### 4.1. Realization

![Class Diagram](class-diagram-01.svg "Class Diagram")

![Sequence Diagram](sequence-diagram-01.svg "Sequence Diagram")

The implementation follows a layered architecture with clear separation between web server and application concerns:

#### 4.1.1. Web Server Layer Components
- **InformationController:** HTTP handler for customer portal requests
- **LoginController:** Session management and user authentication
- **ShowMapper/ProposalMapper:** Data transformation between layers
- **JsonGenerator:** Response formatting for web client

#### 4.1.2. Application Layer Integration
- **ShowProposalController:** Business logic for show proposal operations
- **Repository Layer:** Data persistence and retrieval
- **Domain Entities:** ShowProposal, Figure, DroneModel entities

#### 4.1.3. Security and Session Management
- **Session Validation:** Every request validates user session
- **Customer Scope:** Data filtered by authenticated customer ID
- **HTTP Method Handling:** GET for retrieval, POST for proposal actions

### 4.2. Web Server Architecture

The web server module implements a comprehensive HTTP handling system:

#### 4.2.1. Request Processing Flow
1. **Session Validation:** Verify user authentication via LoginController
2. **HTTP Method Routing:** Handle GET (data retrieval) and POST (proposal actions)
3. **Application Layer Communication:** Delegate business operations to ShowProposalController
4. **Data Transformation:** Convert DTOs to web-friendly objects via mappers
5. **Response Generation:** Format JSON responses with complete show information

#### 4.2.2. Data Mapping Strategy
- **ShowMapper:** Transforms ShowProposalDTO to Show objects for web client
- **ProposalMapper:** Converts proposal DTOs to customer-facing format
- **JsonGenerator:** Creates unified JSON responses with shows, proposals, and inbox

#### 4.2.3. HTTP API Design
- **GET /api/data:** Retrieve all customer information (shows, proposals, inbox)
- **POST /api/data:** Handle proposal acceptance/rejection actions
- **Response Format:** JSON with structured data for web client consumption

### 4.3. Enhanced Security Mechanisms

The system implements comprehensive security measures:

1. **Session-Based Authentication:** All requests require valid user session
2. **Customer Data Isolation:** Information filtered by authenticated customer ID
3. **HTTP Status Management:** Proper status codes for unauthorized access (401)
4. **Input Validation:** Request body parsing with error handling
5. **Method Restriction:** Only allowed HTTP methods processed (GET, POST)

### 4.4. Applied Patterns
- **Layered Architecture:** Clear separation between web server and application layers
- **Controller Pattern:** HTTP handlers manage request/response lifecycle
- **Data Transfer Object (DTO):** Structured data exchange between layers
- **Mapper Pattern:** Transform data between different layer representations
- **Session Management:** Stateful user authentication across requests
- **Repository Pattern:** Data access abstraction in application layer

### 4.5. Acceptance Tests

Acceptance tests were performed manually through the web portal's graphical user interface (GUI). The following scenarios were validated:

- The customer can log in and view the list of shows associated with their account.
- Selecting a show displays all required details, including show ID, number of drones, duration, location, figures, drone models, and status.
- The information is presented in a read-only format, as expected.
- Attempting to access show information without authentication redirects the user to the login page or displays an unauthorized access message.
- Actions such as accepting or rejecting proposals are available and function correctly through the interface.

These practical tests confirm that the implemented features meet the acceptance criteria and provide the intended user experience.

## 5. Implementation

- **Artifacts used/created:**
  - **Web Server Module:** HTTP request handling and session management
  - **HTTP Handlers:** InformationController for customer portal endpoints
  - **Application Integration:** ShowProposalController for business operations
  - **Data Mapping Layer:** ShowMapper, ProposalMapper for data transformation
  - **JSON Processing:** Gson for request/response serialization
  
  - **Core Web Components:**
    - **InformationController:** Central HTTP handler for customer information
    - **LoginController:** Session validation and user authentication
    - **JsonGenerator:** Unified JSON response formatting
    - **Show/Proposal Objects:** Web-layer data representations
  
  - **Application Layer Components:**
    - **ShowProposalController:** Business logic delegation point
    - **ShowProposalDTO:** Data transfer objects between layers
    - **Repository Integration:** Persistent data access through application layer
  
  - **Security Infrastructure:**
    - **Session Management:** User authentication state preservation
    - **Customer Scoping:** Data filtering by authenticated user
    - **HTTP Method Validation:** Request type verification

- **Key Implementation Features:**
  1. **Layered Communication:** Clear separation between web server and application modules
  2. **Session-Based Security:** Comprehensive authentication for all requests
  3. **Data Transformation:** Seamless conversion between application and web data formats
  4. **HTTP API Design:** RESTful endpoints for customer information retrieval
  5. **Error Handling:** Proper HTTP status codes and error responses
  6. **JSON Integration:** Structured data exchange with web clients

- **Web Server Request Pipeline:**
  1. **Request Reception:** HTTP exchange processing in InformationController
  2. **Session Validation:** User authentication via LoginController
  3. **Method Routing:** GET for data retrieval, POST for actions
  4. **Application Delegation:** Business operations via ShowProposalController
  5. **Data Mapping:** DTO to web object transformation
  6. **Response Generation:** JSON formatting and HTTP response

## 6. Integration/Demonstration

- **Web Server Integration:**  
  Complete HTTP handler implementation with session management, routing, and response generation for customer portal functionality.

- **Application Layer Communication:**  
  Seamless integration with ShowProposalController for business operations while maintaining proper layer separation.

- **End-to-end Customer Portal:**  
  Full customer experience from authentication through show information retrieval via web interface.

- **Security Testing:**  
  Comprehensive validation of session-based authentication and customer data isolation.

- **Performance Considerations:**  
  Efficient data mapping and JSON generation for responsive web client experience.

## 7. Observations

Key architectural benefits include:
- **Modularity:** Clear separation between web server and application logic
- **Security:** Robust session-based authentication with proper access control
- **Maintainability:** Clean mapper pattern for data transformation between layers
- **Extensibility:** HTTP handler design allows easy addition of new endpoints
- **Performance:** Efficient JSON generation and response formatting for web clients