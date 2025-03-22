### Integrative project 4th semester ISEP-LEI

![Cover](docs/other/cover.svg)

# LUMIFUSION

## 1. Description of the Project

LUMIFUSION is a software system developed for Shodrone, a company specializing in customized drone multimedia shows. The system provides a back-office platform to manage clients, process requests, handle a library of drone figures and sequences, and simulate large-scale drone shows for safety and feasibility verification. 
The software is designed to be scalable, supporting high-volume drone performances while ensuring synchronization and collision avoidance. It leverages a Domain-Specific Language (DSL) for figure descriptions to maintain vendor neutrality and generate drone execution code via plugins.

The key functionalities include:
- Client Management: Register and manage clients, their representatives, and request statuses.
- Show Requests: Submit and track show requests, including exclusivity options.
- Figure Library: Maintain and expand a library of figures and sequences, allowing new custom designs. 
- Simulation and Validation: Run simulations to detect collisions and ensure the feasibility of drone shows. 
- Scalability: Distribute large-scale simulations across multiple servers for high-performance execution.

The project is being developed as part of an integrated software engineering program at ISEP, following best practices in software development, including test-driven development, continuous integration, and agile methodologies.

## 2. Planning and Technical Documentation

All project-related documentation, including technical specifications, design decisions, and planning artifacts, will be maintained in the `docs` folder of the repository: [Planning and Technical Documentation](docs/readme.md).

## 3. How to Build

*To Do*

## 4. How to Execute Tests

*To Do*

## 5. How to Run

*To Do*

## 6. How to Install/Deploy into Another Machine (or Virtual Machine)

*To Do*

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

