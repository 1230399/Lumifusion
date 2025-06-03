### Integrative project 4th semester ISEP-LEI

![Cover](docs/other/cover.svg)

# LUMIFUSION

## 1. Description of the Project

LUMIFUSION is a software system developed for Shodrone, a company specializing in customized drone multimedia shows. The
system provides a back-office platform to manage clients, process requests, handle a library of drone figures and
sequences, and simulate large-scale drone shows for safety and feasibility verification.
The software is designed to be scalable, supporting high-volume drone performances while ensuring synchronization and
collision avoidance. It leverages a Domain-Specific Language (DSL) for figure descriptions to maintain vendor neutrality
and generate drone execution code via plugins.

The key functionalities include:

- Client Management: Register and manage clients, their representatives, and request statuses.
- Show Requests: Submit and track show requests, including exclusivity options.
- Figure Library: Maintain and expand a library of figures and sequences, allowing new custom designs.
- Simulation and Validation: Run simulations to detect collisions and ensure the feasibility of drone shows.
- Scalability: Distribute large-scale simulations across multiple servers for high-performance execution.

The project is being developed as part of an integrated software engineering program at ISEP, following best practices
in software development, including test-driven development, continuous integration, and agile methodologies.

## 2. Planning and Technical Documentation

All project-related documentation, including technical specifications, design decisions, and planning artifacts, will be
maintained in the `docs` folder of the repository: [Planning and Technical Documentation](docs/readme.md).

## 3. How to Build

To build the project, a GitHub Actions is set up that automatically runs the process every day at 5:00 am. In addition,
there are various scripts available to make it easier to build the project locally:

- For Windows:

```bash
  ./build-all.bat
```

```bash
  ./quickbuild.bat
```

- For Linux/Unix:

```bash
  ./build-all.sh
```

```bash
  ./quickbuild.sh
```

Simply run the script corresponding to the operating system to generate the necessary artifacts.

## 4. How to Execute Tests

The tests are run automatically with each commit via GitHub Actions, which checks that Maven is configured correctly. To
run the tests locally, use the command:

```sh
  mvn test
```

Currently, the tests corresponding to each User Story are not yet available.

## 5. How to Run

The project can be executed using your preferred Java IDE by running the main class:
``` java
  lumifusion.backoffice/src/main/java/hello/HelloWorld.java
```
Alternatively, it can be run through one of the JARs provided as part of the continuous deployment process.

To run the server web application that provides the customer and representative view:

``` java
  lumifusion.webApp/src/main/java/hello2/HelloWorld.java
```

This will start the web server. By default, the application will be accessible at [http://localhost:8080](http://localhost:8080).

*The execution profiles for the other modules have not yet been defined. As development progresses, detailed instructions and configurations for running these modules will be established and documented accordingly.*

## 6. How to Install/Deploy into Another Machine (or Virtual Machine)

To install or deploy on another machine, follow the steps below:

1. Clone the project repository:
    ```sh
      git clone <URL_DO_REPOSITORIO>
    ```
2. Synchronize the project with Maven to download all the dependencies:
    ```sh
      mvn clean install
    ```
3. Use the build scripts to generate the artifacts needed to run the system.

Depending on the target environment, additional adjustments may be necessary to ensure that the system is correctly
configured and running.

## 7. How to Generate PlantUML Diagrams

To generate plantuml diagrams for documentation execute the script:

- For Windows:

```bash
    ./generate-plantuml-diagrams.bat
```

- For Linux/Unix/MacOS:

```bash
    ./generate-plantuml-diagrams.sh
```





---
<p align="center" style="margin:0; padding:0;">
  <img src="docs/other/despicable-me-gru.gif" alt="Almost Done ehehe" style="display:block; width:100vw; max-width:100%; margin:0; padding:0;"/>
</p>
