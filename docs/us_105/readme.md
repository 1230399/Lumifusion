# US 105 - Automated Deployment

## 1. Context

Automated deployment is a critical practice in modern software development that streamlines the process of building, testing, and deploying applications. This approach minimizes manual intervention, reduces human error, and ensures consistent deployment processes. This user story focuses on creating the necessary scripts to automate various stages of the development lifecycle, from building to deployment, making these processes effortless for the team.

### 1.1 List of issues

*Not applicable*

## 2. Requirements

**US 105**
As Project Manager, I want the team to add to the project the necessary scripts, so that build/executions/deployments... can be executed effortlessly.

### Acceptance Criteria:
- **US105.1** Scripts must be created for all major tasks related to building, testing, and deploying the application.
- **US105.2** The scripts should be well-documented and easy to understand.
- **US105.3** The deployment process should be automated to minimize manual intervention.
- **US105.4** Both scheduled and on-demand deployment options should be available.

### Dependencies/References:

- GitHub Actions documentation
- Project build configuration
- Maven documentation
- Deployment environment specifications

## 3. Analysis

*Not applicable*


## 4. Design

### 4.1. Realization

The automated deployment implementation includes:

1. Creating two GitHub workflow YAML files:
   - Continuous Integration workflow for build and test on code changes
   - Continuous Deployment workflow for scheduled deployments

2. Configuring the workflows to:
   - Build the project with Maven
   - Run tests before deployment
   - Package artifacts
   - Upload artifacts for deployment

### 4.3. Applied Patterns

*Not applicable*

### 4.4. Acceptance Tests

- CI workflow triggers automatically on push events
- CD workflow executes according to the defined schedule
- Build process completes successfully in the GitHub Actions environment
- Tests execute as part of the workflow
- Artifacts are correctly packaged and uploaded

## 5. Implementation

Two GitHub Actions workflow files have been implemented:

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
          cd shodrone.app1
          mvn test

      - name: Test App 2
        run: |
          cd shodrone.app2
          mvn test
```

**2. Continuous Deployment Workflow (`cd.yml`):**
```yaml
name: Continuous Deployment

on:
  schedule:
    - cron: '0 5 * * *'  # Executa todos os dias às 5h da manhã UTC

jobs:
  build:
    name: Build the artifacts
    runs-on: ubuntu-latest

    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Set up JDK 11
        uses: actions/setup-java@v4
        with:
          java-version: '11'
          distribution: 'temurin'
          cache: maven

      - name: Build with Maven
        run: mvn clean package -Dmaven.test.skip=true

      - name: Run Tests
        run: mvn test

      - name: Upload JAR Artifacts
        uses: actions/upload-artifact@v4
        with:
          name: project-jars
          path: |
            shodrone.app1/target/*.jar
            shodrone.app2/target/*.jar
            !**/*sources.jar
            !**/*javadoc.jar
```

The scripts provide:
- Automatic building of the project using Maven
- Execution of tests for different application components
- Packaging of application JARs as artifacts
- Daily scheduled builds at 5:00 AM UTC
- Event-triggered builds on code pushes, pull requests, and releases
- Upload of built artifacts for later use

## 6. Integration/Demonstration

The automated deployment scripts have been successfully demonstrated through:

1. Testing the workflow by committing to Git with the message: "ci: Project's CI-CD created. Testing the script."
2. Verifying automatic triggering on push to main branch
3. Confirming successful execution of the build process
4. Validating that tests are properly executed
5. Checking that artifacts are correctly packaged and uploaded
6. Verifying the scheduled execution based on the defined cron pattern

The integration testing was performed iteratively, with adjustments made based on observed behavior in the GitHub Actions environment.

## 7. Observations

- Initial setup required trial and error to ensure proper workflow configuration
- The build process was tested with commit message "ci: Project's CI-CD created. Testing the script." to verify functionality
- The cron scheduling syntax required careful attention to ensure proper timing based on UTC