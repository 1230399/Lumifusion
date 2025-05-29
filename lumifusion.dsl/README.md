# LUMIFUSION - DSL Language for Drone Shows

## Overview
This DSL (Domain-Specific Language) is designed for defining and choreographing drone light shows. This language enables users to create and organize full performances by specifying individual figures, drone formations, movements, lighting effects, and the overall sequencing of show events.

## Key Features

- Simple and expressive syntax designed specifically for drone shows.
- Support for defining individual geometric figures as well as complete show sequences.
- Fine control over drone movements, rotations, and lighting.
- Group synchronization for coordinated drone performances.
- Sequential execution blocks for modular and readable choreography.
- Mathematical expressions for precise positioning and timing.

## Prerequisites

- ANTLR4 installed on your system.
- Java Development Kit (JDK) 8 or higher.
- Basic understanding of drone programming concepts.

## Build Instructions

Generate the lexer and parser from the grammar file for the figure language:

``` antlrv4
antlr4 DSL.g4
```

Compile the generated Java files:

``` java
javac DSL*.java
```

Generate the lexer and parser from the grammar file for the show language:

``` antlrv4
antlr4 DSLSHOW.g4
```

Compile the generated Java files:

``` java
javac DSLSHOW*.java
```

## Usage

You can validate and visualize your DSL scripts using the ANTLR parser:
``` antlrv4
antlr4-parse DSL.g4 program -graphical yourscript.txt
antlr4-parse DSLSHOW.g4 program -graphical yourscript.txt
```
This command will display a parse tree visualization of your DSL script, allowing you to verify its syntax.
