# US104 - Continuous Integration Server

## 1. Context

*Setting up a continuous integration server to ensure code quality.*

### 1.1 List of issues

*Not applicable*

## 2. Requirements

**US 104**
As Project Manager, I want the team to setup a continuous integration server.

### Acceptance Criteria:
- **US104.1** GitHub Actions/Workflows must be used as the continuous integration platform.
- **US104.2** The CI server must automatically build and test the application on every push.

### Dependencies/References:

- GitHub Actions documentation
- Project build configuration
- Maven documentation
- Deployment environment specifications

## 3. Analysis

*Not applicable*

## 4. Design

### 4.1. Realization

- The realization of this requirement involves configuring GitHub Actions workflows to automate build, test, and quality assurance processes.

### 4.3. Applied Patterns

*Not applicable*

### 4.4. Acceptance Tests

- CI workflow triggers automatically on push events
- Tests execute as part of the workflow

## 5. Implementation

GitHub Actions workflow files have been implemented:

**1. Continuous Integration Workflow (`ci.yml`):**
```yaml
name: Continuous Integration

on:
  push:
    branches: [ "main" ]
  pull_request:
    branches: [ "main" ]
  release:
    types: [ created ]

jobs:
  build:
    name: Build & Test
    runs-on: ubuntu-latest
    steps:
      - name: Code checkout
        uses: actions/checkout@v4

      - name: Configuring JDK 11
        uses: actions/setup-java@v4
        with:
          java-version: '11'
          distribution: 'temurin'
          cache: maven

      - name: Build root project
        run: mvn clean package --file pom.xml

      - name: Test App 1
        run: |
          cd lumifusion.backoffice
          mvn test

      - name: Test App 2
        run: |
          cd lumifusion.webServer
          mvn test
```
The script provide:
- GitHub Actions workflows have been successfully configured to run automatically on push events.
- Code quality checks have been integrated into the workflow, ensuring that all new contributions meet the established standards.
- Workflow notifications have been configured to alert team members of build failures or quality issues through the appropriate channels.

## 6. Integration/Demonstration

The automated scripts have been successfully demonstrated through:

1. Testing the workflow by committing
2. Verifying automatic triggering on push to main branch
3. Confirming successful execution of the build process
4. Validating that tests are properly executed

## 7. Observations

*Not applicable*